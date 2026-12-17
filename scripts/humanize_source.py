#!/usr/bin/env python3
"""
Strip AI-fingerprint patterns from Petal Kotlin/Java sources without touching
string literals or active code lines.
"""
import pathlib
import re

ROOT = pathlib.Path(__file__).parent.parent
SRC_ROOT = ROOT / "app" / "src" / "main" / "java" / "com" / "petal"
SOURCES = sorted(list(SRC_ROOT.rglob("*.kt")) + list(SRC_ROOT.rglob("*.java")))

# Use [ \t]* (never \s*) so we never consume newlines and merge into the next code line.
DIVIDER_RE = re.compile(
    r'^([ \t]*)//[ \t]*(?://[ \t]*)?[─═—]{2,}[ \t]*([^\n]*?)[ \t]*$',
    re.MULTILINE,
)

KDOC_RE = re.compile(r'/\*\*((?:(?!\*/).)*)\*/', re.DOTALL)

LINE_COMMENT_RE = re.compile(r'^([ \t]*)//(.*)$', re.MULTILINE)

COMMENT_PHRASES = [
    (re.compile(r'\bseamlessly\b', re.IGNORECASE), 'smoothly'),
    (re.compile(r'\bseamless\b', re.IGNORECASE), 'smooth'),
    (re.compile(r'\brobust\b', re.IGNORECASE), 'solid'),
    (re.compile(r'\bcomprehensive\b', re.IGNORECASE), 'full'),
    (re.compile(r'\butilized\b', re.IGNORECASE), 'used'),
    (re.compile(r'\butilizes\b', re.IGNORECASE), 'uses'),
    (re.compile(r'\butilize\b', re.IGNORECASE), 'use'),
    (re.compile(r'\bleveraging\b', re.IGNORECASE), 'using'),
    (re.compile(r'\bleverages\b', re.IGNORECASE), 'uses'),
    (re.compile(r'\bleverage\b', re.IGNORECASE), 'use'),
    (re.compile(r'\bstreamlined\b', re.IGNORECASE), 'simplified'),
    (re.compile(r'\bstreamline\b', re.IGNORECASE), 'simplify'),
    (re.compile(r'\bfacilitates\b', re.IGNORECASE), 'handles'),
    (re.compile(r'\bfacilitate\b', re.IGNORECASE), 'handle'),
    (re.compile(r'\bsingle source-of-truth\b', re.IGNORECASE), 'central state'),
    (re.compile(r'\bsource-of-truth\b', re.IGNORECASE), 'single state holder'),
    (re.compile(r'\bbelt-and-suspenders\b', re.IGNORECASE), 'extra safety'),
    (re.compile(r'\bstate-of-the-art\b', re.IGNORECASE), 'modern'),
    (re.compile(r'\bcutting-edge\b', re.IGNORECASE), 'modern'),
]


def clean_phrases(text: str) -> str:
    for pat, repl in COMMENT_PHRASES:
        text = pat.sub(repl, text)
    return text


def replace_divider(m: re.Match) -> str:
    indent = m.group(1)
    label = m.group(2)
    label = re.sub(r'[─═—]+', '', label).strip()
    if not label:
        return ''
    return f'{indent}// {clean_phrases(label)}'


def simplify_kdoc(m: re.Match) -> str:
    body = m.group(1)
    # Keep structured API docs with KDoc tags or long multi-paragraph explanations
    if '@' in body:
        return clean_phrases(m.group(0))
    lines = [ln.strip().lstrip('*').strip() for ln in body.split('\n')]
    lines = [ln for ln in lines if ln]
    if not lines:
        return ''
    # Collapse short KDoc blocks (up to 2 lines, <= 160 chars) into // comments
    joined = ' '.join(lines)
    if len(lines) <= 2 and len(joined) <= 160:
        return f'// {clean_phrases(joined)}'
    return clean_phrases(m.group(0))


def clean_line_comment(m: re.Match) -> str:
    indent = m.group(1)
    text = m.group(2)
    # Also catch inline trailing box chars like `// foo ──`
    if re.search(r'[─═]{2,}', text):
        text = re.sub(r'[─═]+', '', text).strip()
        if not text:
            return ''
        return f'{indent}// {clean_phrases(text)}'
    return f'{indent}//{clean_phrases(text)}'


changed = []
for path in SOURCES:
    orig = path.read_text(encoding='utf-8')
    src = orig
    src = DIVIDER_RE.sub(replace_divider, src)
    src = KDOC_RE.sub(simplify_kdoc, src)
    src = LINE_COMMENT_RE.sub(clean_line_comment, src)
    src = re.sub(r'\n{4,}', '\n\n\n', src)
    if src != orig:
        path.write_text(src, encoding='utf-8')
        changed.append(path.relative_to(ROOT))

print(f"Modified {len(changed)} files")
for p in changed[:40]:
    print(f"  {p}")
if len(changed) > 40:
    print(f"  ... and {len(changed) - 40} more")
