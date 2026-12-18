"""Generate Material 3 pill badges matching ziadOUA/m3-Markdown-Badges (GPL-3.0).
Text is converted to vector paths with Petal's Google Sans Flex, so the SVGs need no fonts.
Usage: pip install fonttools && python docs/readme/src/make-badges.py
"""
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen

root = Path(__file__).resolve().parents[3]
font = instantiateVariableFont(
    TTFont(root / "app/src/main/res/font/google_sans_flex_variable.ttf"),
    {"wght": 700, "wdth": 100, "opsz": 18, "GRAD": 0, "ROND": 0, "slnt": 0})
gs, cmap, upm = font.getGlyphSet(), font.getBestCmap(), font["head"].unitsPerEm
SIZE = 19.5

def text_path(s, x, baseline):
    sc, cx, d = SIZE / upm, x, []
    for ch in s:
        g = cmap[ord(ch)]
        pen = SVGPathPen(gs)
        gs[g].draw(TransformPen(pen, (sc, 0, 0, -sc, cx, baseline)))
        d.append(pen.getCommands())
        cx += gs[g].width * sc
    return " ".join(d), cx - x

ICONS = {  # 24x24 viewBox, drawn with currentColor-style fill/stroke injected below
 "globe": '<circle cx="12" cy="12" r="9" fill="none" stroke="C" stroke-width="2.4"/><ellipse cx="12" cy="12" rx="4" ry="9" fill="none" stroke="C" stroke-width="2.4"/><path d="M3 12h18" stroke="C" stroke-width="2.4"/>',
 "sparkle": '<path fill="C" d="M12 2c.6 5.4 4.6 9.4 10 10-5.4.6-9.4 4.6-10 10-.6-5.4-4.6-9.4-10-10 5.400-.6 9.400-4.600 10-10z"/>',
 "shield": '<path fill="C" d="M12 1 3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4z"/><path d="M8.5 12l2.5 2.5 4.5-5" fill="none" stroke="P" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>',
 "puzzle": '<path fill="C" d="M20.5 11H19V7c0-1.1-.9-2-2-2h-4V3.5C13 2.12 11.88 1 10.5 1S8 2.12 8 3.5V5H4c-1.1 0-1.99.9-1.99 2v3.8H3.5c1.49 0 2.7 1.21 2.7 2.7s-1.21 2.7-2.7 2.7H2V20c0 1.1.9 2 2 2h3.8v-1.5c0-1.49 1.21-2.7 2.7-2.7 1.49 0 2.7 1.21 2.7 2.7V22H17c1.1 0 2-.9 2-2v-4h1.5c1.38 0 2.5-1.12 2.5-2.5S21.88 11 20.5 11z"/>',
 "play": '<path fill="C" d="M5 2.5v19c0 .8.9 1.3 1.6.9l16-9.5c.7-.4.7-1.4 0-1.8l-16-9.5C5.9 1.200 5 1.700 5 2.500z"/>',
 "pr": '<g fill="none" stroke="C" stroke-width="2.2" stroke-linecap="round"><circle cx="6" cy="5.500" r="2.500"/><circle cx="6" cy="18.500" r="2.500"/><circle cx="18" cy="18.500" r="2.500"/><path d="M6 8v8M18 16V9.500a3 3 0 0 0-3-3h-3M14.500 3.500 11.500 6.500l3 3"/></g>',
}
# name: (label, icon, background, foreground)
BADGES = {
 "geckoview": ("GeckoView 161", "globe", "#FFB3CC", "#5C0A2D"),
 "m3e": ("Material 3 Expressive", "sparkle", "#D7CCFF", "#2A1A78"),
 "addons": ("Add-ons ready", "puzzle", "#FFD9A3", "#4A2800"),
 "playstore": ("Google Play", "play", "#A9E2FF", "#00334D"),
 "website": ("Petal Web", "globe", "#BDC7DA", "#27313F"),
 "prs": ("PRs welcome", "pr", "#FFB3CC", "#5C0A2D"),
}
out = root / "docs/readme/m3-badges"
for name, (label, icon, bg, fg) in BADGES.items():
    pad, ico, gap = 14, 18, 8
    d, w = text_path(label, pad + ico + gap, 21.6)
    total = round(pad + ico + gap + w + pad + 2, 1)
    ic = ICONS[icon].replace('"C"', f'"{fg}"').replace('"P"', f'"{bg}"')
    svg = (f'<svg width="{total}" height="30" viewBox="0 0 {total} 30" fill="none" xmlns="http://www.w3.org/2000/svg">\n'
           f'<rect width="{total}" height="30" rx="15" fill="{bg}"/>\n'
           f'<g transform="translate({pad} 6) scale({ico/24})">{ic}</g>\n'
           f'<path d="{d}" fill="{fg}"/>\n</svg>\n')
    (out / f"{name}.svg").write_text(svg)
    print(name, total)
