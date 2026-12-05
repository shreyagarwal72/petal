#!/usr/bin/env python3
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / "app" / "src"
ALLOWLIST_PATH = pathlib.Path(__file__).resolve().parent / "compose_pref_reads_allowlist.txt"
TARGET_RE = re.compile(r"\b(getDefaultSharedPreferences|registerOnSharedPreferenceChangeListener)\b")
COMPOSABLE_RE = re.compile(r"@Composable\b")
FUN_RE = re.compile(r"\bfun\b")

allowlist = set()
if ALLOWLIST_PATH.exists():
    for line in ALLOWLIST_PATH.read_text(encoding="utf-8").splitlines():
        s = line.strip()
        if s and not s.startswith("#"):
            allowlist.add(s)

violations = []
for path in sorted(ROOT.rglob("*.kt")):
    rel = str(path.relative_to(ROOT.parent.parent))
    lines = path.read_text(encoding="utf-8", errors="ignore").splitlines()
    saw_composable = False
    in_composable = False
    depth = 0
    for idx, line in enumerate(lines, start=1):
        stripped = line.strip()
        if stripped.startswith("//"):
            continue
        if COMPOSABLE_RE.search(line):
            saw_composable = True
        if saw_composable and not in_composable and FUN_RE.search(line):
            if "{" in line:
                in_composable = True
                depth = line.count("{") - line.count("}")
                saw_composable = False
                if depth <= 0:
                    in_composable = False
                continue
        elif in_composable:
            if TARGET_RE.search(line) and rel not in allowlist:
                violations.append(f"{rel}:{idx}: {stripped}")
            depth += line.count("{") - line.count("}")
            if depth <= 0:
                in_composable = False
                depth = 0

if violations:
    print("Found SharedPreferences access inside @Composable bodies:")
    for v in violations:
        print(f"  {v}")
    sys.exit(1)

print("0 unallowlisted SharedPreferences reads/listeners inside @Composable bodies")
