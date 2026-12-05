#!/usr/bin/env python3
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / "app" / "src"
PATTERN = re.compile(r"registerOnSharedPreferenceChangeListener\s*\{")

violations = []
for path in sorted(ROOT.rglob("*.kt")):
    text = path.read_text(encoding="utf-8", errors="ignore")
    for idx, line in enumerate(text.splitlines(), start=1):
        if PATTERN.search(line):
            violations.append(f"{path.relative_to(ROOT.parent.parent)}:{idx}: {line.strip()}")

if violations:
    print("Found inline-lambda registerOnSharedPreferenceChangeListener (weakly referenced by SharedPreferences):")
    for v in violations:
        print(f"  {v}")
    sys.exit(1)

print("0 inline-lambda registerOnSharedPreferenceChangeListener call(s)")
