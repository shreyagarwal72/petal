"""Generate the "More downloads" README button (light and dark), matching the existing btn-*.svg pills.
Text is converted to vector paths with Petal's Google Sans Flex, so the SVGs need no fonts.
Usage: pip install fonttools && python docs/readme/src/make-more-button.py
"""
import re
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen

root = Path(__file__).resolve().parents[3]
rd = root / "docs/readme"
font = instantiateVariableFont(
    TTFont(root / "app/src/main/res/font/google_sans_flex_variable.ttf"),
    {"wght": 700, "wdth": 100, "opsz": 18, "GRAD": 0, "ROND": 0, "slnt": 0})
gs, cmap, upm = font.getGlyphSet(), font.getBestCmap(), font["head"].unitsPerEm

def text_path(s, x, baseline, size):
    sc, cx, d = size / upm, x, []
    for ch in s:
        g = cmap[ord(ch)]
        pen = SVGPathPen(gs)
        gs[g].draw(TransformPen(pen, (sc, 0, 0, -sc, cx, baseline)))
        d.append(pen.getCommands())
        cx += gs[g].width * sc
    return " ".join(d)

# Reuse the Download button's pill and blob outlines so every button in the row shares geometry.
src = (rd / "light/btn-download.svg").read_text()
pill, blob = re.findall(r'<path d="([^"]+)" fill="#', src)[:2]
# 2x2 rounded-square "apps" glyph, centred on the blob at (38, 34)
GRID = "".join(f'<rect x="{x}" y="{y}" width="7" height="7" rx="2.2"/>' for x in (28.5, 38.5) for y in (24.5, 34.5))

THEMES = {  # pill, blob, glyph, small text, big text
    "light": ("#f4dbf2", "#78527c", "#f5c5f7", "#5e4c5e", "#2d162e"),
    "dark":  ("#463647", "#e0bbe1", "#523656", "#cfb8ce", "#ffffff"),
}
for theme, (bg, blob_c, glyph, small, big) in THEMES.items():
    svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="203" height="68" viewBox="0 0 203 68">'
           f'<path d="{pill}" fill="{bg}"/><path d="{blob}" fill="{blob_c}"/>'
           f'<g fill="{glyph}">{GRID}</g>'
           f'<path d="{text_path("MORE", 80, 29, 11.5)}" fill="{small}"/>'
           f'<path d="{text_path("Downloads", 80, 52, 19.5)}" fill="{big}"/></svg>\n')
    (rd / theme / "btn-more-downloads.svg").write_text(svg)
    print(theme, "ok")
