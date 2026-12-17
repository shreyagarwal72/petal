#!/usr/bin/env node
// Builds resources.json for the Petal adblock-rust engine, the same way Brave's own
// brave-core-crx-packager does (lib/adBlockRustUtils.js, generateResources):
//
//   1. uBlock Origin redirect resources (src/web_accessible_resources + src/js/redirect-resources.js),
//      i.e. noopjs, 1x1.gif, google-analytics_*.js, googletagservices_gpt.js, ...
//   2. Brave's own resources (brave/adblock-resources dist/resources.json)
//   3. uBlock Origin builtin scriptlets (src/js/resources/scriptlets.js), used by `+js(...)` rules
//
// Without this file the engine blocks `$redirect=` rules outright instead of substituting a
// neutral stub (which breaks pages) and cannot run any `+js(...)` scriptlet rule at all.
//
// Usage:
//   node scripts/build_adblock_resources.mjs --ubo <uBlock checkout> --brave <brave resources.json> --out <file>
//
// Official sources:
//   git clone --depth 1 https://github.com/gorhill/uBlock.git <uBlock checkout>
//   https://raw.githubusercontent.com/brave/adblock-resources/master/dist/resources.json

import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const MIME_BY_EXTENSION = {
  css: 'text/css',
  gif: 'image/gif',
  html: 'text/html',
  js: 'application/javascript',
  json: 'application/json',
  mp3: 'audio/mp3',
  mp4: 'video/mp4',
  png: 'image/png',
  txt: 'text/plain',
  xml: 'text/xml'
}
const TEXT_MIMES = new Set(['application/javascript', 'text/html', 'text/plain'])

function parseArgs(argv) {
  const args = {}
  for (let i = 2; i < argv.length; i += 2) {
    if (!argv[i].startsWith('--')) throw new Error(`Unexpected argument ${argv[i]}`)
    args[argv[i].slice(2)] = argv[i + 1]
  }
  for (const key of ['ubo', 'brave', 'out']) {
    if (!args[key]) throw new Error(`Missing --${key}`)
  }
  return args
}

// uBO's redirect-resources.js is an ES module whose default export is a Map. It is copied to a
// temporary .mjs file so Node treats it as a module no matter what package.json says.
async function loadRedirectMap(uboDir) {
  const src = path.join(uboDir, 'src/js/redirect-resources.js')
  const tmp = path.join(fs.mkdtempSync(path.join(os.tmpdir(), 'ubo-redirects-')), 'redirect-resources.mjs')
  fs.copyFileSync(src, tmp)
  const mod = await import(pathToFileURL(tmp).href)
  return mod.default
}

function uboRedirectResources(uboDir, redirectMap) {
  const dir = path.join(uboDir, 'src/web_accessible_resources')
  const out = []
  for (const [name, props] of redirectMap) {
    // Entries with `params` are templated scriptlets, not redirect resources.
    if (props && props.params) continue
    const file = path.join(dir, name)
    if (!fs.existsSync(file) || !fs.statSync(file).isFile()) {
      throw new Error(`Expected ${file} to be a file`)
    }
    const ext = name.includes('.') ? name.slice(name.lastIndexOf('.') + 1) : ''
    const mime = MIME_BY_EXTENSION[ext] ?? 'application/octet-stream'
    let buf = fs.readFileSync(file)
    if (TEXT_MIMES.has(mime)) buf = Buffer.from(buf.toString('utf8').replace(/\r/g, ''), 'utf8')
    const alias = props?.alias
    out.push({
      name,
      aliases: alias === undefined ? [] : Array.isArray(alias) ? alias : [alias],
      kind: { mime },
      content: buf.toString('base64')
    })
  }
  return out
}

async function uboBuiltinScriptlets(uboDir) {
  const file = path.join(uboDir, 'src/js/resources/scriptlets.js')
  const { builtinScriptlets } = await import(pathToFileURL(file).href)
  const byName = new Map(builtinScriptlets.map((s) => [s.name, s]))
  for (const s of builtinScriptlets) {
    for (const dep of s.dependencies ?? []) {
      if (!byName.has(dep)) throw new Error(`uBO scriptlet ${s.name} is missing dependency ${dep}`)
    }
  }
  return builtinScriptlets.map((s) => ({
    name: s.name,
    aliases: s.aliases ?? [],
    kind: { mime: 'application/javascript' },
    content: Buffer.from(s.fn.toString()).toString('base64'),
    dependencies: s.dependencies ?? []
  }))
}

async function main() {
  const args = parseArgs(process.argv)
  const redirectMap = await loadRedirectMap(args.ubo)
  // google-ima-dai.js is dropped by Brave as well.
  const resources = uboRedirectResources(args.ubo, redirectMap).filter((r) => r.name !== 'google-ima-dai.js')
  const redirectCount = resources.length
  const brave = JSON.parse(fs.readFileSync(args.brave, 'utf8'))
  resources.push(...brave)
  const scriptlets = await uboBuiltinScriptlets(args.ubo)
  resources.push(...scriptlets)

  const names = new Set()
  for (const r of resources) {
    for (const n of [r.name, ...(r.aliases ?? [])]) {
      // Brave ships a few of the same names as uBO (e.g. fundingchoices-reject.js); the Brave
      // copy comes later and wins, exactly as in brave-core-crx-packager.
      names.add(n)
    }
  }
  for (const required of ['noop.js', 'noopjs', 'google-analytics_analytics.js', 'abort-on-property-read.js', 'set-constant.js', 'json-prune.js']) {
    if (!names.has(required)) throw new Error(`Required resource ${required} is missing from the output`)
  }

  fs.mkdirSync(path.dirname(args.out), { recursive: true })
  fs.writeFileSync(args.out, JSON.stringify(resources))
  console.log(
    `Wrote ${resources.length} resources to ${args.out} ` +
      `(${redirectCount} uBO redirects, ${brave.length} Brave, ${scriptlets.length} uBO scriptlets, ` +
      `${(fs.statSync(args.out).size / 1048576).toFixed(2)} MiB)`
  )
}

main().catch((e) => {
  console.error(e)
  process.exit(1)
})
