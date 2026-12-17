use std::collections::HashSet;
use wasm_bindgen::prelude::*;
use adblock::engine::Engine;
use adblock::lists::{FilterFormat, FilterSet, ParseOptions};
use adblock::request::Request;
use adblock::resources::Resource;
use serde::{Deserialize, Serialize};

/// Header written in front of every serialized engine blob. A blob made by a different
/// build of this crate (or a different `adblock` crate release) is rejected so the
/// extension rebuilds from the filter lists instead of loading incompatible bytes.
/// Bump `BLOB_FORMAT` whenever the `adblock` dependency version changes.
const BLOB_MAGIC: &[u8] = b"PTLE";
const BLOB_FORMAT: u8 = 2;

fn blob_header() -> Vec<u8> {
    let ver = env!("CARGO_PKG_VERSION").as_bytes();
    let mut out = Vec::with_capacity(BLOB_MAGIC.len() + 2 + ver.len());
    out.extend_from_slice(BLOB_MAGIC);
    out.push(BLOB_FORMAT);
    out.push(ver.len() as u8);
    out.extend_from_slice(ver);
    out
}

/// Returns the payload after a valid header, or an error if the header does not match.
fn strip_blob_header(bytes: &[u8]) -> Result<&[u8], String> {
    let expected = blob_header();
    if bytes.len() <= expected.len() || bytes[..expected.len()] != expected[..] {
        return Err("engine blob header mismatch".to_string());
    }
    Ok(&bytes[expected.len()..])
}

/// A filter list handed over by the app. Plain strings are ABP/uBO-style lists;
/// objects can mark a list as hosts-file format.
#[derive(Deserialize)]
#[serde(untagged)]
enum ListInput {
    Text(String),
    Detailed {
        text: String,
        #[serde(default)]
        format: Option<String>,
    },
}

#[derive(Serialize, Deserialize, Debug, PartialEq)]
pub struct JsBlockerResult {
    /// True only when the request should really be blocked
    /// (an `@@` exception that matches cancels the block).
    pub matched: bool,
    pub important: bool,
    pub exception: bool,
    pub redirect: Option<String>,
    pub rewritten_url: Option<String>,
    pub csp: Option<String>,
    pub third_party: bool,
}

#[derive(Serialize, Deserialize)]
pub struct JsCosmeticResources {
    pub hide_selectors: Vec<String>,
    pub exceptions: Vec<String>,
    pub injected_scriptlets: Vec<String>,
    pub generichide: bool,
}

fn build_engine(lists: Vec<ListInput>) -> Engine {
    let mut filter_set = FilterSet::new(false);
    for list in lists {
        match list {
            ListInput::Text(text) => {
                filter_set.add_filter_list(text, ParseOptions::default());
            }
            ListInput::Detailed { text, format } => {
                let mut opts = ParseOptions::default();
                if format.as_deref().map(|f| f.eq_ignore_ascii_case("hosts")).unwrap_or(false) {
                    opts.format = FilterFormat::Hosts;
                }
                filter_set.add_filter_list(text, opts);
            }
        }
    }
    Engine::new_with_filter_set(filter_set)
}

fn evaluate(engine: &Engine, url: &str, source_url: &str, request_type: &str) -> Result<JsBlockerResult, String> {
    let req = Request::new(url, source_url, request_type, "GET")
        .map_err(|e| format!("Invalid request params: {:?}", e))?;
    let result = engine.check_network_request(&req);
    // `filter` stays set even when an exception cancels it, so it must never be used on
    // its own to decide blocking. `should_block` accounts for exceptions and `important`.
    let matched = result.should_block();
    let csp = if request_type == "main_frame" || request_type == "sub_frame" {
        engine.get_csp_directives(&req)
    } else {
        None
    };
    Ok(JsBlockerResult {
        matched,
        important: result.important,
        exception: result.exception.is_some(),
        redirect: if matched { result.redirect } else { None },
        rewritten_url: result.rewritten_url,
        csp,
        third_party: req.is_third_party,
    })
}

#[wasm_bindgen]
pub struct AdblockEngine {
    engine: Engine,
}

#[wasm_bindgen]
impl AdblockEngine {
    /// `rules`: array of list texts, or objects `{ text, format }` where format is
    /// "standard" (default) or "hosts".
    #[wasm_bindgen(constructor)]
    pub fn new(rules: JsValue) -> Result<AdblockEngine, JsValue> {
        let lists: Vec<ListInput> = serde_wasm_bindgen::from_value(rules)
            .map_err(|e| JsValue::from_str(&e.to_string()))?;
        Ok(AdblockEngine { engine: build_engine(lists) })
    }

    #[wasm_bindgen(js_name = fromSerialized)]
    pub fn from_serialized(bytes: &[u8]) -> Result<AdblockEngine, JsValue> {
        let payload = strip_blob_header(bytes).map_err(|e| JsValue::from_str(&e))?;
        let mut engine = Engine::default();
        engine.deserialize(payload)
            .map_err(|e| JsValue::from_str(&format!("Deserialization error: {:?}", e)))?;
        Ok(AdblockEngine { engine })
    }

    #[wasm_bindgen(js_name = serializeRaw)]
    pub fn serialize_raw(&self) -> Result<Vec<u8>, JsValue> {
        let mut out = blob_header();
        out.extend_from_slice(&self.engine.serialize());
        Ok(out)
    }

    #[wasm_bindgen(js_name = checkNetworkRequest)]
    pub fn check_network_request(&self, url: &str, source_url: &str, request_type: &str) -> Result<JsValue, JsValue> {
        let res = evaluate(&self.engine, url, source_url, request_type)
            .map_err(|e| JsValue::from_str(&e))?;
        serde_wasm_bindgen::to_value(&res)
            .map_err(|e| JsValue::from_str(&e.to_string()))
    }

    /// Public-suffix-aware third-party check (same logic the engine uses for `$third-party`).
    #[wasm_bindgen(js_name = isThirdParty)]
    pub fn is_third_party(&self, url: &str, source_url: &str) -> bool {
        Request::new(url, source_url, "other", "GET")
            .map(|r| r.is_third_party)
            .unwrap_or(false)
    }

    #[wasm_bindgen(js_name = urlCosmeticResources)]
    pub fn url_cosmetic_resources(&self, url: &str) -> Result<JsValue, JsValue> {
        let cosmetic_resources = self.engine.url_cosmetic_resources(url);
        let injected = if cosmetic_resources.injected_script.is_empty() {
            vec![]
        } else {
            vec![cosmetic_resources.injected_script]
        };
        let res = JsCosmeticResources {
            hide_selectors: cosmetic_resources.hide_selectors.into_iter().collect(),
            exceptions: cosmetic_resources.exceptions.into_iter().collect(),
            injected_scriptlets: injected,
            generichide: cosmetic_resources.generichide,
        };
        serde_wasm_bindgen::to_value(&res)
            .map_err(|e| JsValue::from_str(&e.to_string()))
    }

    #[wasm_bindgen(js_name = hiddenClassIdSelectors)]
    pub fn hidden_class_id_selectors(&self, classes: JsValue, ids: JsValue, exceptions: JsValue) -> Result<JsValue, JsValue> {
        let classes_vec: Vec<String> = serde_wasm_bindgen::from_value(classes)
            .unwrap_or_default();
        let ids_vec: Vec<String> = serde_wasm_bindgen::from_value(ids)
            .unwrap_or_default();
        let exceptions_vec: Vec<String> = serde_wasm_bindgen::from_value(exceptions)
            .unwrap_or_default();
        let exceptions_set: HashSet<String> = exceptions_vec.into_iter().collect();

        let selectors = self.engine.hidden_class_id_selectors(&classes_vec, &ids_vec, &exceptions_set);
        serde_wasm_bindgen::to_value(&selectors)
            .map_err(|e| JsValue::from_str(&e.to_string()))
    }

    #[wasm_bindgen(js_name = useResources)]
    pub fn use_resources(&mut self, resources: &str) -> Result<(), JsValue> {
        let parsed_resources: Vec<Resource> = serde_json::from_str(resources)
            .map_err(|e| JsValue::from_str(&format!("Resource parse error: {:?}", e)))?;
        self.engine.use_resources(parsed_resources);
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn engine_from(lists: &[&str]) -> Engine {
        build_engine(lists.iter().map(|l| ListInput::Text(l.to_string())).collect())
    }

    #[test]
    fn exception_cancels_block() {
        let e = engine_from(&["||ads.example.com^\n@@||ads.example.com^$domain=site.com\n"]);
        let allowed = evaluate(&e, "https://ads.example.com/a.js", "https://site.com/", "script").unwrap();
        assert!(!allowed.matched, "@@ exception must win over the block rule");
        assert!(allowed.exception);
        let blocked = evaluate(&e, "https://ads.example.com/a.js", "https://other.com/", "script").unwrap();
        assert!(blocked.matched);
    }

    #[test]
    fn third_party_option_respected_with_psl() {
        let e = engine_from(&["||tracker.test^$third-party\n"]);
        let third = evaluate(&e, "https://tracker.test/p.gif", "https://site.com/", "image").unwrap();
        assert!(third.matched && third.third_party);
        let first = evaluate(&e, "https://tracker.test/p.gif", "https://www.tracker.test/", "image").unwrap();
        assert!(!first.matched);
        // multi-label public suffix: these are different sites, so it IS third party
        let psl = evaluate(&e, "https://tracker.test/p.gif", "https://a.co.in/", "image").unwrap();
        assert!(psl.third_party);
    }

    #[test]
    fn hosts_format_list_is_parsed() {
        let e = build_engine(vec![ListInput::Detailed {
            text: "127.0.0.1 hostsad.example.net\n0.0.0.0 other.hosts.test\n".to_string(),
            format: Some("hosts".to_string()),
        }]);
        assert!(evaluate(&e, "https://hostsad.example.net/x", "https://site.com/", "script").unwrap().matched);
        assert!(evaluate(&e, "https://other.hosts.test/", "https://site.com/", "image").unwrap().matched);
        assert!(!evaluate(&e, "https://fine.example.org/", "https://site.com/", "image").unwrap().matched);
    }

    #[test]
    fn all_gecko_request_types_are_accepted() {
        let e = engine_from(&["||x.test^\n"]);
        for t in ["main_frame","sub_frame","stylesheet","script","image","imageset","object","xmlhttprequest",
                  "ping","beacon","xml_dtd","font","media","websocket","csp_report","xslt","web_manifest",
                  "speculative","other"] {
            assert!(evaluate(&e, "https://a.com/x", "https://b.com/", t).is_ok(), "type {t} rejected");
        }
    }

    #[test]
    fn removeparam_rewrites_url() {
        let e = engine_from(&["$removeparam=fbclid\n"]);
        let r = evaluate(&e, "https://example.com/?fbclid=1&keep=2", "https://site.com/", "main_frame").unwrap();
        assert!(!r.matched);
        assert_eq!(r.rewritten_url.as_deref(), Some("https://example.com/?keep=2"));
    }

    #[test]
    fn csp_directive_returned_for_documents() {
        let e = engine_from(&["||csp.test^$csp=script-src 'none'\n"]);
        let r = evaluate(&e, "https://csp.test/", "https://csp.test/", "main_frame").unwrap();
        assert_eq!(r.csp.as_deref(), Some("script-src 'none'"));
    }

    #[test]
    fn blob_roundtrip_and_header_check() {
        let e = engine_from(&["||ads.example.com^\n"]);
        let mut blob = blob_header();
        blob.extend_from_slice(&e.serialize());
        let payload = strip_blob_header(&blob).expect("valid header");
        let mut e2 = Engine::default();
        e2.deserialize(payload).expect("deserialize");
        assert!(evaluate(&e2, "https://ads.example.com/", "https://site.com/", "script").unwrap().matched);
        // blobs without our header (e.g. cached by the old build) are rejected
        assert!(strip_blob_header(&e.serialize()).is_err());
    }
}
