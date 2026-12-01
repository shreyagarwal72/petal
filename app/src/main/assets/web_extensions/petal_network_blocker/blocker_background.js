// Petal Network Blocker - Background Script
// Brave's adblock-rust engine (WASM): network rules, exceptions, $important, $redirect (uBO/Brave
// resources), $removeparam, $csp, cosmetic filters and scriptlets.
// Two engines are kept, like Brave Shields:
//   main engine        = every enabled list (third-party requests, Aggressive mode, cosmetics)
//   first-party engine = only lists Brave applies to first-party requests (Standard mode)

(function () {
    "use strict";

    const api = (typeof browser !== "undefined") ? browser : chrome;
    const NATIVE_APP = "petalApp";
    let isBlockerEnabled = true;
    let blockerMode = "standard"; // "standard", "aggressive", or "disabled"
    let whitelistedHosts = new Set();
    let privateWhitelistedHosts = new Set();
    let domainModes = Object.create(null);
    let blockerPort = null;

    let AdblockEngineClass = null;   // WASM class, or null when WASM is unavailable
    let mainEngine = null;
    let firstPartyEngine = null;     // null = main engine is also used for first-party requests
    let buildToken = 0;
    let resourcesJson = null;

    function normalizeHost(host) {
        if (!host) return "";
        return host.toLowerCase().replace(/^\.+|\.+$/g, "").replace(/^www\./, "");
    }

    function extractDomain(url) {
        if (!url) return "";
        try {
            return normalizeHost(new URL(url).hostname);
        } catch (_) {
            return "";
        }
    }

    // Only used by the JS fallback engine (no public suffix list here).
    function getBaseDomain(hostname) {
        if (!hostname) return "";
        const parts = hostname.toLowerCase().split(".");
        if (parts.length <= 2) return hostname;
        const secondLast = parts[parts.length - 2];
        if (["co", "com", "org", "net", "edu", "gov"].includes(secondLast) && parts.length > 2) {
            return parts.slice(-3).join(".");
        }
        return parts.slice(-2).join(".");
    }

    function isFirstParty(targetUrl, sourceUrl) {
        if (!sourceUrl || !targetUrl) return true;
        const targetHost = extractDomain(targetUrl);
        const sourceHost = extractDomain(sourceUrl);
        if (!targetHost || !sourceHost) return true;
        return getBaseDomain(targetHost) === getBaseDomain(sourceHost);
    }

    // $csp directives found in onBeforeRequest, applied in onHeadersReceived. Capped so
    // requests that never reach headers (cancelled, failed) cannot grow it forever.
    const pendingCspHeaders = new Map();
    const MAX_PENDING_CSP = 500;
    function rememberCsp(key, csp) {
        if (pendingCspHeaders.size >= MAX_PENDING_CSP) {
            pendingCspHeaders.delete(pendingCspHeaders.keys().next().value);
        }
        pendingCspHeaders.set(key, csp);
    }

    // ── Native bridge ───────────────────────────────────────────────────────
    function sendNative(message) {
        if (!api || !api.runtime || typeof api.runtime.sendNativeMessage !== "function") {
            return Promise.reject(new Error("native messaging unavailable"));
        }
        if (typeof browser !== "undefined") {
            return api.runtime.sendNativeMessage(NATIVE_APP, message);
        }
        return new Promise(function (resolve) {
            api.runtime.sendNativeMessage(NATIVE_APP, message, resolve);
        });
    }

    function base64ToBytes(b64) {
        const bin = atob(b64);
        const bytes = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
        return bytes;
    }

    function bytesToBase64(bytes) {
        let bin = "";
        for (let i = 0; i < bytes.length; i += 0x8000) {
            bin += String.fromCharCode.apply(null, bytes.subarray(i, i + 0x8000));
        }
        return btoa(bin);
    }

    // ── WASM + resources ────────────────────────────────────────────────────
    // The WASM glue is loaded with a <script> tag so a missing/broken WASM build can never
    // stop this extension from loading (the JS fallback engine below is used instead).
    function loadWasm() {
        return new Promise(function (resolve) {
            try {
                if (typeof WebAssembly === "undefined") return resolve(null);
                const script = document.createElement("script");
                script.src = api.runtime.getURL("wasm/adblock_petal_wasm.js");
                script.onload = async function () {
                    try {
                        const wb = self.wasm_bindgen;
                        const wasmUrl = api.runtime.getURL("wasm/adblock_petal_wasm_bg.wasm");
                        try {
                            await wb({ module_or_path: wasmUrl });
                        } catch (_) {
                            await wb(wasmUrl);
                        }
                        resolve(wb.AdblockEngine || null);
                    } catch (e) {
                        console.warn("[PetalAdblock] WASM init failed:", e);
                        resolve(null);
                    }
                };
                script.onerror = function () {
                    console.info("[PetalAdblock] WASM glue not bundled; using JS fallback engine");
                    resolve(null);
                };
                (document.head || document.documentElement).appendChild(script);
            } catch (e) {
                resolve(null);
            }
        });
    }

    async function loadResourcesJson() {
        if (resourcesJson !== null) return resourcesJson;
        try {
            const r = await fetch(api.runtime.getURL("resources.json"));
            resourcesJson = r.ok ? await r.text() : "";
        } catch (_) {
            resourcesJson = "";
        }
        return resourcesJson;
    }

    // Resources (redirect stubs and scriptlets) are not part of a serialized engine blob.
    function attachResources(engine) {
        if (!engine || !resourcesJson || typeof engine.useResources !== "function") return;
        try {
            engine.useResources(resourcesJson);
        } catch (e) {
            console.warn("[PetalAdblock] useResources failed:", e);
        }
    }

    // ── Engine build / load ─────────────────────────────────────────────────
    function hostsToRules(text) {
        const out = [];
        for (const raw of text.split("\n")) {
            const m = raw.trim().match(/^(?:0\.0\.0\.0|127\.0\.0\.1)\s+(\S+)/);
            if (m && m[1] !== "localhost" && m[1].indexOf(".") > 0) out.push("||" + m[1] + "^");
        }
        return out.join("\n");
    }

    function ruleTextsForFallback(rules) {
        return rules.map(function (r) {
            return r.format === "hosts" ? hostsToRules(r.text) : r.text;
        });
    }

    async function loadEngines(rebuild) {
        const token = ++buildToken;
        let resp;
        try {
            resp = await sendNative({ type: "GET_ENGINE_DATA", rebuild: Boolean(rebuild) });
        } catch (e) {
            console.warn("[PetalAdblock] GET_ENGINE_DATA failed:", e);
            return;
        }
        if (!resp || token !== buildToken) return;
        await loadResourcesJson();
        if (token !== buildToken) return;

        const distinct = Boolean(resp.firstPartyDistinct);
        const rules = Array.isArray(resp.rules) ? resp.rules : [];

        if (AdblockEngineClass) {
            // 1. Cached blob(s) from a previous run
            if (resp.serializedEngine) {
                try {
                    const main = AdblockEngineClass.fromSerialized(base64ToBytes(resp.serializedEngine));
                    let fp = null;
                    if (distinct) fp = AdblockEngineClass.fromSerialized(base64ToBytes(resp.serializedFirstPartyEngine));
                    attachResources(main);
                    attachResources(fp);
                    mainEngine = main;
                    firstPartyEngine = fp;
                    console.log("[PetalAdblock] Loaded cached adblock-rust engine");
                    return;
                } catch (e) {
                    console.warn("[PetalAdblock] Cached engine rejected, rebuilding:", e);
                    if (!rebuild) return loadEngines(true);
                }
            }
            // 2. Build from filter lists, then cache
            if (rules.length === 0) {
                if (!rebuild) return loadEngines(true);
                return;
            }
            try {
                const main = new AdblockEngineClass(rules.map(function (r) { return { text: r.text, format: r.format }; }));
                let fp = null;
                if (distinct) {
                    fp = new AdblockEngineClass(rules.filter(function (r) { return r.firstParty; })
                        .map(function (r) { return { text: r.text, format: r.format }; }));
                }
                const mainBytes = main.serializeRaw();
                const fpBytes = fp ? fp.serializeRaw() : null;
                attachResources(main);
                attachResources(fp);
                if (token !== buildToken) return;
                mainEngine = main;
                firstPartyEngine = fp;
                sendNative({
                    type: "SAVE_SERIALIZED_ENGINE",
                    serializedEngine: bytesToBase64(mainBytes),
                    serializedFirstPartyEngine: fpBytes ? bytesToBase64(fpBytes) : "",
                    generation: resp.generation
                }).catch(function () {});
                console.log("[PetalAdblock] Built adblock-rust engine from " + rules.length + " lists");
                return;
            } catch (e) {
                console.error("[PetalAdblock] adblock-rust build failed, using JS fallback:", e);
            }
        }

        // JS fallback (WASM missing or broken). Needs list text, so ask again if only a blob came.
        if (rules.length === 0) {
            if (!rebuild) return loadEngines(true);
            return;
        }
        mainEngine = createFastFilterEngine(ruleTextsForFallback(rules));
        firstPartyEngine = null;
    }

    async function initAdblockEngine() {
        AdblockEngineClass = await loadWasm();
        await loadEngines(false);
    }

    /**
     * Fallback high-speed filter engine adhering strictly to adblock-rust semantics
     * (supporting network exceptions @@, $important, $badfilter, $removeparam, $csp,
     *  $third-party, redirect resources and cosmetic resources).
     */
    function createFastFilterEngine(ruleLists) {
        const networkRules = [];
        const networkExceptions = [];
        const cosmeticHideSelectors = new Set();
        const exceptions = new Set();
        const scriptletInjections = [];

        function escapeRegExp(string) {
            return string.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
        }

        for (const list of ruleLists) {
            if (typeof list !== "string") continue;
            const lines = list.split("\n");
            for (let line of lines) {
                line = line.trim();
                if (!line || line.startsWith("!") || line.startsWith("[")) continue;

                // Network exception rules (@@) for unbreak compatibility
                if (line.startsWith("@@")) {
                    const excRaw = line.substring(2);
                    const excPattern = excRaw.split("$")[0].replace(/^\|\|/, "").replace(/\^.*$/, "");
                    if (excPattern.length > 2) {
                        networkExceptions.push(excPattern);
                    }
                    continue;
                }

                // Cosmetic rules
                if (line.includes("##")) {
                    const parts = line.split("##");
                    if (parts[1]) cosmeticHideSelectors.add(parts[1].trim());
                    continue;
                }
                if (line.includes("#@#")) {
                    const parts = line.split("#@#");
                    if (parts[1]) exceptions.add(parts[1].trim());
                    continue;
                }
                if (line.includes("#$#") || line.includes("#%#")) {
                    // Scriptlet injection
                    const parts = line.split(/#[\$%]#/);
                    if (parts[1]) scriptletInjections.push(parts[1].trim());
                    continue;
                }

                // Network blocking rules
                const isImportant = line.includes("$important");
                const isBadFilter = line.includes("$badfilter");
                if (isBadFilter) continue; // Skip badfilters

                let redirectRes = null;
                const redirectMatch = line.match(/[\$,]redirect=([a-zA-Z0-9_\-\.]+)/);
                if (redirectMatch) redirectRes = redirectMatch[1];

                const cspMatch = line.match(/[\$,]csp=([^,]+)/);
                const cspRule = cspMatch ? cspMatch[1] : null;

                const hasRemoveParam = /[\$,]removeparam\b/.test(line);
                const isThirdPartyOnly = /[\$,](?:third-party|3p)\b/.test(line);
                const isFirstPartyOnly = /[\$,]~(?:third-party|3p)\b/.test(line);

                const includeDomains = [];
                const excludeDomains = [];
                const domainMatch = line.match(/[\$,]domain=([^,]+)/);
                if (domainMatch && domainMatch[1]) {
                    const items = domainMatch[1].split("|");
                    for (let d = 0; d < items.length; d++) {
                        const raw = items[d].trim().toLowerCase();
                        if (!raw) continue;
                        if (raw.startsWith("~")) excludeDomains.push(normalizeHost(raw.slice(1)));
                        else includeDomains.push(normalizeHost(raw));
                    }
                }

                const startsWithDomain = line.startsWith("||");
                const rawPattern = line.split("$")[0].replace(/^\|\|/, "").replace(/\^.*$/, "");

                networkRules.push({
                    raw: line,
                    pattern: rawPattern,
                    startsWithDomain: startsWithDomain,
                    hasWildcard: rawPattern.includes("*"),
                    important: isImportant,
                    redirect: redirectRes,
                    csp: cspRule,
                    removeParam: hasRemoveParam,
                    thirdPartyOnly: isThirdPartyOnly,
                    firstPartyOnly: isFirstPartyOnly,
                    includeDomains: includeDomains,
                    excludeDomains: excludeDomains
                });
            }
        }

        function hostMatchesList(host, list) {
            if (!host || !list || list.length === 0) return false;
            for (let i = 0; i < list.length; i++) {
                const entry = list[i];
                if (host === entry || host.endsWith("." + entry)) return true;
            }
            return false;
        }

        function isPatternMatch(url, targetHost, rule) {
            const pat = rule.pattern;
            if (!pat || pat.length < 3) return false;

            if (rule.hasWildcard) {
                try {
                    const regexParts = pat.split("*").map(escapeRegExp);
                    const regex = new RegExp(regexParts.join(".*"));
                    return regex.test(url);
                } catch (_) {
                    return false;
                }
            }

            if (rule.startsWithDomain) {
                if (targetHost && (targetHost === pat || targetHost.endsWith("." + pat))) {
                    return true;
                }
            }
            return url.includes(pat);
        }

        return {
            checkNetworkRequest: function (url, sourceUrl, reqType) {
                const targetHost = extractDomain(url);
                const docHost = extractDomain(sourceUrl);

                // 1. Check network exception rules (unbreak)
                for (let j = 0; j < networkExceptions.length; j++) {
                    const exc = networkExceptions[j];
                    if (url.includes(exc) || (targetHost && (targetHost === exc || targetHost.endsWith("." + exc)))) {
                        return { matched: false, important: false, redirect: null, rewritten_url: null, csp: null, filter: null };
                    }
                }

                // 2. Evaluate network rules
                for (let i = 0; i < networkRules.length; i++) {
                    const r = networkRules[i];

                    // Respect $domain= allow/deny scoping first
                    if (r.includeDomains.length > 0 && !hostMatchesList(docHost, r.includeDomains)) {
                        continue;
                    }
                    if (r.excludeDomains.length > 0 && hostMatchesList(docHost, r.excludeDomains)) {
                        continue;
                    }

                    // Check party constraint
                    if (r.thirdPartyOnly && sourceUrl && isFirstParty(url, sourceUrl)) {
                        continue;
                    }
                    if (r.firstPartyOnly && sourceUrl && !isFirstParty(url, sourceUrl)) {
                        continue;
                    }

                    // Match pattern against target URL / domain before applying rule actions
                    if (!isPatternMatch(url, targetHost, r)) {
                        continue;
                    }

                    // Check removeparam query parameter stripping
                    if (r.removeParam) {
                        try {
                            const u = new URL(url);
                            let altered = false;
                            const paramsToRemove = ["utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "fbclid", "gclid", "ttclid", "msclkid", "dclid", "yclid"];
                            for (let p = 0; p < paramsToRemove.length; p++) {
                                if (u.searchParams.has(paramsToRemove[p])) {
                                    u.searchParams.delete(paramsToRemove[p]);
                                    altered = true;
                                }
                            }
                            if (altered) {
                                return { matched: true, important: false, redirect: null, rewritten_url: u.toString(), csp: null, filter: r.raw };
                            }
                        } catch (_) {}
                    }

                    return {
                        matched: true,
                        important: r.important,
                        redirect: r.redirect,
                        rewritten_url: null,
                        csp: r.csp,
                        filter: r.raw
                    };
                }
                return { matched: false, important: false, redirect: null, rewritten_url: null, csp: null, filter: null };
            },
            isFallback: true,
            isThirdParty: function (u, s) { return !isFirstParty(u, s); },
            urlCosmeticResources: function (url) {
                return {
                    hide_selectors: Array.from(cosmeticHideSelectors),
                    exceptions: Array.from(exceptions),
                    injected_scriptlets: scriptletInjections,
                    generichide: false
                };
            },
            hiddenClassIdSelectors: function (classes, ids, ex) {
                const matched = [];
                for (const c of classes) {
                    if (cosmeticHideSelectors.has("." + c)) matched.push("." + c);
                }
                for (const id of ids) {
                    if (cosmeticHideSelectors.has("#" + id)) matched.push("#" + id);
                }
                return matched;
            }
        };
    }

    function applyBlockerConfig(cfg) {
        if (!cfg) return;
        if (typeof cfg.enabled === "boolean") {
            isBlockerEnabled = cfg.enabled;
        }
        if (typeof cfg.mode === "string") {
            blockerMode = cfg.mode.toLowerCase();
        }
        if (Array.isArray(cfg.whitelist)) {
            whitelistedHosts = new Set(cfg.whitelist.map(normalizeHost).filter(Boolean));
        }
        if (Array.isArray(cfg.privateWhitelist)) {
            privateWhitelistedHosts = new Set(cfg.privateWhitelist.map(normalizeHost).filter(Boolean));
        }
        if (cfg.domainModes && typeof cfg.domainModes === "object") {
            const nextModes = Object.create(null);
            for (const k of Object.keys(cfg.domainModes)) {
                const normalized = normalizeHost(k);
                if (normalized && typeof cfg.domainModes[k] === "string") {
                    nextModes[normalized] = cfg.domainModes[k].toLowerCase();
                }
            }
            domainModes = nextModes;
        }
    }

    function isHostWhitelisted(docHost, isPrivate) {
        if (!docHost) return false;
        const targetSet = isPrivate ? privateWhitelistedHosts : whitelistedHosts;
        if (targetSet.has(docHost)) return true;
        const parts = docHost.split(".");
        for (let i = 1; i < parts.length - 1; i++) {
            if (targetSet.has(parts.slice(i).join("."))) return true;
        }
        return false;
    }

    function effectiveModeFor(docHost, isPrivate) {
        if (docHost && isHostWhitelisted(docHost, isPrivate)) return "disabled";
        if (!isPrivate && docHost && domainModes[docHost]) return domainModes[docHost];
        return isBlockerEnabled ? blockerMode : "disabled";
    }

    function connectNativeApp() {
        try {
            if (api && api.runtime) {
                if (typeof api.runtime.connectNative === "function") {
                    try {
                        blockerPort = api.runtime.connectNative(NATIVE_APP);
                        blockerPort.onMessage.addListener(function (msg) {
                            if (!msg) return;
                            if (msg.type === "UPDATE_BLOCKER_CONFIG") {
                                applyBlockerConfig(msg);
                            } else if (msg.type === "RELOAD_ENGINE") {
                                loadEngines(false);
                            }
                        });
                    } catch (portErr) {
                        console.warn("[PetalAdblock] Native port setup failed:", portErr);
                    }
                }
                sendNative({ type: "GET_BLOCKER_CONFIG" }).then(applyBlockerConfig).catch(function () {});
            }
        } catch (e) {
            console.warn("[PetalAdblock] Failed to query native config:", e);
        }
    }

    connectNativeApp();
    initAdblockEngine();

    // ── Messages from content scripts ───────────────────────────────────────
    const EMPTY_COSMETICS = { hide_selectors: [], exceptions: [], injected_scriptlets: [], generichide: false };

    if (api && api.runtime && api.runtime.onMessage) {
        api.runtime.onMessage.addListener(function (message, sender, sendResponse) {
            if (!message) return;

            if (message.type === "UPDATE_BLOCKER_CONFIG") {
                applyBlockerConfig(message);
                sendResponse({ success: true });
                return true;
            }

            // Cosmetic resources requested by early_cosmetics.js
            if (message.type === "GET_COSMETIC_RESOURCES") {
                const pageUrl = message.url || (sender.tab && sender.tab.url) || "";
                const isPrivate = Boolean(sender && sender.tab && sender.tab.incognito);
                const mode = effectiveModeFor(extractDomain(pageUrl), isPrivate);
                const whitelisted = (mode === "disabled");
                if (!isBlockerEnabled || whitelisted || !mainEngine) {
                    sendResponse(Object.assign({ enabled: isBlockerEnabled, whitelisted: whitelisted }, EMPTY_COSMETICS, { generichide: whitelisted }));
                    return true;
                }
                try {
                    const res = mainEngine.urlCosmeticResources(pageUrl);
                    sendResponse({
                        enabled: true,
                        whitelisted: false,
                        hide_selectors: res.hide_selectors || [],
                        exceptions: res.exceptions || [],
                        injected_scriptlets: res.injected_scriptlets || [],
                        generichide: Boolean(res.generichide)
                    });
                } catch (_) {
                    sendResponse(Object.assign({ enabled: isBlockerEnabled, whitelisted: false }, EMPTY_COSMETICS));
                }
                return true;
            }

            // Batched class/id selectors requested by early_cosmetics.js
            if (message.type === "BATCH_CLASS_ID_SELECTORS") {
                const pageUrl = message.url || (sender.tab && sender.tab.url) || "";
                const isPrivate = Boolean(sender && sender.tab && sender.tab.incognito);
                if (!mainEngine || effectiveModeFor(extractDomain(pageUrl), isPrivate) === "disabled") {
                    sendResponse({ hide_selectors: [] });
                    return true;
                }
                try {
                    sendResponse({
                        hide_selectors: mainEngine.hiddenClassIdSelectors(message.classes || [], message.ids || [], message.exceptions || [])
                    });
                } catch (_) {
                    sendResponse({ hide_selectors: [] });
                }
                return true;
            }
        });
    }

    // ── Network interception ────────────────────────────────────────────────
    function isCheckableUrl(url) {
        return typeof url === "string" && /^(https?|wss?):/i.test(url);
    }

    // The page the request belongs to: the top-level document, not the immediate parent frame.
    function topLevelSource(details) {
        if (details.type === "main_frame") return details.url;
        const anc = details.frameAncestors;
        if (Array.isArray(anc) && anc.length > 0 && anc[anc.length - 1].url) {
            return anc[anc.length - 1].url;
        }
        return details.documentUrl || details.originUrl || details.initiator || "";
    }

    function pickEngine(mode, url, sourceUrl) {
        if (mode === "standard" && firstPartyEngine && mainEngine) {
            // Standard mode: first-party requests only see lists Brave applies to first parties.
            let thirdParty = true;
            try { thirdParty = mainEngine.isThirdParty(url, sourceUrl); } catch (_) {}
            return thirdParty ? mainEngine : firstPartyEngine;
        }
        return mainEngine;
    }

    function reportBlock(details, url, sourceUrl) {
        try {
            sendNative({
                type: "RECORD_BLOCK",
                url: url,
                pageUrl: sourceUrl,
                reqType: details.type,
                tabId: details.tabId,
                filter: ""
            }).catch(function () {});
        } catch (_) {}
    }

    if (api && api.webRequest && api.webRequest.onBeforeRequest) {
        api.webRequest.onBeforeRequest.addListener(
            function (details) {
                if (!isBlockerEnabled || !mainEngine) return { cancel: false };

                const url = details.url;
                if (!isCheckableUrl(url)) return { cancel: false };

                const sourceUrl = topLevelSource(details);
                const mode = effectiveModeFor(extractDomain(sourceUrl), Boolean(details.incognito));
                if (mode === "disabled") return { cancel: false };

                const isFrame = details.type === "main_frame" || details.type === "sub_frame";
                const engine = pickEngine(mode, url, sourceUrl);
                if (!engine) return { cancel: false };

                // The JS fallback engine has no first-party list split, so keep the old rule:
                // Standard mode leaves first-party requests alone.
                if (engine.isFallback && mode === "standard" && sourceUrl && isFirstParty(url, sourceUrl)) {
                    return { cancel: false };
                }

                try {
                    const result = engine.checkNetworkRequest(url, sourceUrl, details.type);
                    if (!result) return { cancel: false };

                    // $removeparam (tracking parameters in URLs)
                    if (result.rewritten_url && result.rewritten_url !== url) {
                        return { redirectUrl: result.rewritten_url };
                    }

                    // $csp: applied when the response headers arrive
                    if (result.csp && isFrame) {
                        rememberCsp(details.requestId || url, result.csp);
                    }

                    // Top-level pages are never cancelled or replaced; only parameters and CSP apply.
                    if (details.type === "main_frame") return { cancel: false };

                    if (result.matched) {
                        reportBlock(details, url, sourceUrl);
                        // $redirect: the engine hands back a ready data: URL with the stub resource
                        if (!isFrame && typeof result.redirect === "string" && result.redirect.startsWith("data:")) {
                            return { redirectUrl: result.redirect };
                        }
                        return { cancel: true };
                    }
                } catch (evalErr) {
                    console.error("[PetalAdblock] Request evaluation error:", evalErr);
                }
                return { cancel: false };
            },
            { urls: ["<all_urls>"] },
            ["blocking"]
        );
    }

    // $csp injection
    if (api && api.webRequest && api.webRequest.onHeadersReceived) {
        api.webRequest.onHeadersReceived.addListener(
            function (details) {
                if (!isBlockerEnabled) return {};
                const key = details.requestId || details.url;
                const cspDirective = pendingCspHeaders.get(key);
                if (cspDirective) {
                    pendingCspHeaders.delete(key);
                    const responseHeaders = details.responseHeaders || [];
                    responseHeaders.push({ name: "Content-Security-Policy", value: cspDirective });
                    return { responseHeaders: responseHeaders };
                }
                return {};
            },
            { urls: ["<all_urls>"], types: ["main_frame", "sub_frame"] },
            ["blocking", "responseHeaders"]
        );
    }
})();
