#!/usr/bin/env python3
"""Lint: dynamic text in big/wide styles, and raw URLs/filenames, must be line-capped.

Rule (see AGENTS.md "Text & Font Rules"): a Compose Text() whose text is dynamic
(not a literal / stringResource) and whose style is a headline/display/title tier
must set maxLines + overflow. Any Text showing a url/filename/host must too.
Exit code 1 when violations are found. Use --list to print them.
"""
import re, sys, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/java"
BIG = re.compile(r"PetalText\.(dialogTitle|sheetTitle|cardTitle|screenTitle|headline\w*|display\w*|rowTitle|listItemTitle)\b|typography\.(headline|display|title)\w+")
RISKY = re.compile(r"(?i)(file_?name|\burl\b|\w+url\b|\.host\b|domain|\.title\b|\.name\b|displayTitle|displaySubtitle|subtitle)")
STATIC = re.compile(r'^\s*text\s*=\s*(stringResource\(|"[^"$]*"\s*[,)\n]|context\.getString)')
ALLOW = "text-overflow-ok"

def calls(src):
    for m in re.finditer(r"(?<![\w.])Text\(", src):
        i, depth = m.end(), 1
        while i < len(src) and depth:
            c = src[i]
            depth += (c == "(") - (c == ")")
            i += 1
        yield m.start(), src[m.start():i]

bad = []
for f in ROOT.rglob("*.kt"):
    s = f.read_text(errors="ignore")
    for pos, call in calls(s):
        if "maxLines" in call or ALLOW in call:
            continue
        tm = re.search(r"text\s*=\s*(.+?)(?:,\s*\n|\n\s*\w+\s*=)", call, re.S) or re.search(r"Text\(\s*([^,\n]+)", call)
        txt = tm.group(1) if tm else ""
        if re.match(r'\s*(stringResource\(|"[^"$]*"\s*$|context\.getString)', txt):
            continue
        urlish = re.search(r"(?i)(file_?name|url\b|\w+Url\b|\.host\b|domain)", txt)
        big = BIG.search(call)
        if urlish or (big and RISKY.search(txt)):
            line = s.count("\n", 0, pos) + 1
            bad.append(f"{f.relative_to(ROOT.parent.parent.parent)}:{line}: {txt.strip()[:70]}")
if "--list" in sys.argv or bad:
    print("\n".join(bad))
print(f"{len(bad)} uncapped dynamic Text() call(s)")
sys.exit(1 if bad else 0)
