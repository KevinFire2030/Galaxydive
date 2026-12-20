"""Draw the genie artwork and export every image the app uses.

Run from any folder: python docs/genie/render.py
Needs Python Playwright and an installed Microsoft Edge.
"""
import pathlib
from playwright.sync_api import sync_playwright

HERE = pathlib.Path(__file__).parent
RES = HERE.parents[1] / "app/src/main/res/drawable-nodpi"

DEFS = """
<radialGradient id="skin" gradientUnits="userSpaceOnUse" cx="205" cy="150" r="250">
  <stop stop-color="#EFE6FF"/><stop offset=".35" stop-color="#C3A2FF"/>
  <stop offset=".7" stop-color="#8E5BF7"/><stop offset="1" stop-color="#5E2FD6"/></radialGradient>
<linearGradient id="tail" gradientUnits="userSpaceOnUse" x1="250" y1="300" x2="250" y2="505">
  <stop stop-color="#9A68FA"/><stop offset=".6" stop-color="#6E5BF5"/><stop offset="1" stop-color="#45C8F0"/></linearGradient>
<linearGradient id="gold" x1="0" y1="0" x2="0" y2="1">
  <stop stop-color="#FFF1B0"/><stop offset=".35" stop-color="#FFCF4A"/><stop offset=".75" stop-color="#F0A01E"/><stop offset="1" stop-color="#B96A0B"/></linearGradient>
<linearGradient id="cloth" x1="0" y1="0" x2="1" y2="1">
  <stop stop-color="#FFFFFF"/><stop offset=".5" stop-color="#FFE9B8"/><stop offset="1" stop-color="#F2B950"/></linearGradient>
<radialGradient id="gem" cx=".35" cy=".3" r=".8">
  <stop stop-color="#D8FFFB"/><stop offset=".45" stop-color="#2ED9CF"/><stop offset="1" stop-color="#08738C"/></radialGradient>
<radialGradient id="blush"><stop stop-color="#FF7DB8" stop-opacity=".75"/><stop offset="1" stop-color="#FF7DB8" stop-opacity="0"/></radialGradient>
"""

STAR = "M0,-1C.12,-.3 .3,-.12 1,0C.3,.12 .12,.3 0,1C-.12,.3 -.3,.12 -1,0C-.3,-.12 -.12,-.3 0,-1Z"

def star(x, y, r, color="#FFF6CF"):
    return f'<path transform="translate({x} {y}) scale({r})" d="{STAR}" fill="{color}"/>'

TAIL = """
<path fill="url(#tail)" d="M176,296C160,352 196,384 236,402C282,422 300,438 282,458C270,472 246,468 248,452
 C228,470 250,502 290,496C338,488 352,438 318,404C300,386 322,352 330,296Z"/>
<path fill="none" stroke="#D9CBFF" stroke-opacity=".55" stroke-width="7" stroke-linecap="round" d="M196,322C194,352 216,372 250,386"/>
"""
BODY = """
<path fill="url(#skin)" d="M158,270C150,330 196,352 253,352C312,352 356,330 348,270Z"/>
<path fill="url(#gold)" d="M172,322C200,346 306,346 334,322L338,340C306,368 198,368 168,340Z"/>
<circle cx="253" cy="351" r="12" fill="url(#gem)" stroke="#B96A0B" stroke-width="3"/>
"""
# The raised hand grants the wish. The other rests on the hip.
ARMS = """
<path fill="none" stroke="#6B3BE0" stroke-width="40" stroke-linecap="round" stroke-linejoin="round" d="M170,284C138,296 128,318 152,334"/>
<path fill="none" stroke="url(#gold)" stroke-width="43" d="M139,318L147,329"/>
<path fill="none" stroke="#A679FB" stroke-width="38" stroke-linecap="round" stroke-linejoin="round" d="M338,286C392,290 420,262 424,218"/>
<path fill="none" stroke="url(#gold)" stroke-width="44" d="M417,247L423,230"/>
<circle cx="426" cy="200" r="25" fill="#C3A2FF"/>
<path fill="none" stroke="#C3A2FF" stroke-width="17" stroke-linecap="round" d="M430,192L438,154"/>
"""
HEAD = """
<path fill="#4A1FB8" fill-opacity=".5" d="M160,270C190,318 316,318 346,270L347,296C306,330 200,330 159,296Z"/>
<path fill="#8E5BF7" d="M138,196C104,176 92,196 100,214C108,236 130,238 146,226Z"/>
<path fill="#7A45EC" d="M368,196C402,176 414,196 406,214C398,236 376,238 360,226Z"/>
<circle cx="113" cy="243" r="12" fill="none" stroke="url(#gold)" stroke-width="7"/>
<circle cx="393" cy="243" r="12" fill="none" stroke="url(#gold)" stroke-width="7"/>
<path fill="url(#skin)" d="M253,82C330,82 376,134 376,196C376,262 326,300 253,300C180,300 130,262 130,196C130,134 176,82 253,82Z"/>
<ellipse cx="170" cy="238" rx="30" ry="20" fill="url(#blush)"/>
<ellipse cx="336" cy="238" rx="30" ry="20" fill="url(#blush)"/>
<ellipse cx="209" cy="204" rx="17" ry="27" fill="#1B1036"/>
<ellipse cx="297" cy="204" rx="17" ry="27" fill="#1B1036"/>
<circle cx="215" cy="193" r="7" fill="#fff"/><circle cx="303" cy="193" r="7" fill="#fff"/>
<path fill="#4A1470" d="M224,240C240,250 266,250 282,240C280,268 268,276 253,276C238,276 226,268 224,240Z"/>
<path fill="#FF7FA9" d="M236,267C244,260 262,260 270,267C265,274 260,276 253,276C246,276 241,274 236,267Z"/>
"""
TURBAN = """
<path fill="url(#cloth)" d="M122,158C112,88 168,30 253,30C338,30 394,88 384,158C372,176 350,166 330,158C284,140 222,140 176,158C156,166 134,176 122,158Z"/>
<path fill="none" stroke="#E3A73C" stroke-opacity=".75" stroke-width="6" stroke-linecap="round"
 d="M140,150C160,104 204,78 252,74M366,150C346,104 302,78 254,74M170,64C196,52 224,52 250,66M336,64C310,52 282,52 256,66"/>
<path fill="url(#gold)" d="M120,150C164,116 342,116 386,150C388,166 382,176 372,174C326,142 180,142 134,174C124,176 118,166 120,150Z"/>
<path fill="url(#gold)" d="M253,84L282,116L253,148L224,116Z"/><circle cx="253" cy="116" r="15" fill="url(#gem)"/>
<path fill="#45D9D0" d="M253,86C232,62 236,24 268,2C284,32 280,64 253,86Z"/>
<path fill="none" stroke="#0E8C96" stroke-width="4" stroke-linecap="round" d="M254,82C256,56 260,34 267,16"/>
"""
SPARK = star(440, 122, 26) + star(474, 164, 11) + star(404, 112, 10)

LAMP = """
<defs>
<linearGradient id="brass" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#FFF4BF"/><stop offset=".28" stop-color="#FFD04F"/>
 <stop offset=".65" stop-color="#E8941A"/><stop offset="1" stop-color="#9A4F08"/></linearGradient>
<linearGradient id="brassDark" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#F5B238"/><stop offset="1" stop-color="#8A4206"/></linearGradient>
<radialGradient id="shine" cx=".35" cy=".25" r=".55"><stop stop-color="#fff" stop-opacity=".95"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>
</defs>
<path fill="none" stroke="url(#brassDark)" stroke-width="24" stroke-linecap="round" d="M448,178C520,96 600,140 572,206C552,254 496,262 446,246"/>
<path fill="none" stroke="#FFE08A" stroke-width="6" stroke-linecap="round" d="M470,166C520,118 572,140 566,180"/>
<path fill="url(#brassDark)" d="M262,318H378L402,362C408,376 398,384 384,384H256C242,384 232,376 238,362Z"/>
<path fill="url(#brass)" d="M226,366H414C430,366 436,392 416,392H224C204,392 210,366 226,366Z"/>
<path fill="url(#brass)" d="M206,196C150,196 132,132 62,112C42,106 30,124 46,138C96,180 98,262 190,300C260,340 396,340 448,290
 C486,252 482,206 452,190C400,164 260,164 206,196Z"/>
<path fill="#6B3305" d="M42,120C54,106 76,112 84,122C74,134 52,138 42,120Z"/>
<path fill="none" stroke="#A85A0A" stroke-opacity=".7" stroke-width="6" d="M176,236C262,270 390,268 466,232"/>
<g fill="#2ED9CF" stroke="#A85A0A" stroke-width="4"><circle cx="322" cy="262" r="13"/><circle cx="262" cy="257" r="8"/><circle cx="382" cy="257" r="8"/></g>
<path fill="url(#brassDark)" d="M222,192C232,166 408,166 418,192C396,206 244,206 222,192Z"/>
<path fill="url(#brass)" d="M240,180C250,128 290,112 320,112C350,112 390,128 400,180C362,194 278,194 240,180Z"/>
<path fill="url(#brass)" d="M304,112C306,98 334,98 336,112Z"/><circle cx="320" cy="86" r="17" fill="url(#brass)"/>
<ellipse cx="250" cy="222" rx="70" ry="26" fill="url(#shine)" opacity=".75"/>
<ellipse cx="292" cy="140" rx="24" ry="13" fill="url(#shine)"/>
"""

def svg(w, h, body, box=None):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="{box or f"0 0 {w} {h}"}">'
            f'<defs>{DEFS}</defs>{body}</svg>')

GENIE = TAIL + ARMS + BODY + HEAD + TURBAN + SPARK
BUST = BODY + HEAD + TURBAN

# Launcher: 108 units, with everything important inside the 66-unit safe circle.
ICON = f"""<g transform="translate(54 54.8) scale(.88) translate(-54 -54)">
<path fill="url(#wisp)" d="M42,55C41,62 36,61 32.5,66.5C35,71 41,69.5 46,67C53,63.5 65,65 66,55Z"/>
<defs><linearGradient id="wisp" gradientUnits="userSpaceOnUse" x1="60" y1="56" x2="34" y2="68"><stop stop-color="#8E5BF7"/><stop offset="1" stop-color="#45C8F0"/></linearGradient></defs>
<g transform="translate(29.5 59) scale(.075)">{LAMP}</g>
<g transform="translate(19.6 14.8) scale(.136)">{ARMS}{BODY}{HEAD}{TURBAN}{star(440,118,34)}{star(404,104,12)}</g></g>
"""
# Pointer: the tip stays at (4, 4) in the 44-unit box that the app uses for taps.
POINT = "M1.4 5.5C.7 2 2.5 .5 5.4 1.2C10 2.3 17.8 5.2 21.4 7.1C24 8.4 24.3 11.5 21.4 12.5L16.2 14C15 14.3 14.4 14.8 13.9 15.8L11.5 21.1C10.2 23.8 7.3 24.1 6 20.9C4.3 16.8 2.4 10.2 1.4 5.5Z"
POINTER = f"""
<defs><radialGradient id="p" cx=".28" cy=".25" r=".8"><stop stop-color="#EBDDFF"/><stop offset=".5" stop-color="#A97BFF"/><stop offset="1" stop-color="#5E2FD6"/></radialGradient></defs>
<path fill="url(#p)" stroke="#FFD66B" stroke-width="1" stroke-linejoin="round" transform="translate(.35 .3) scale(.965)" d="{POINT}"/>
<ellipse cx="7.3" cy="10" rx="1.2" ry="1.9" fill="#1B1036"/><ellipse cx="12.3" cy="10" rx="1.2" ry="1.9" fill="#1B1036"/>
<circle cx="7.7" cy="9.2" r=".45" fill="#fff"/><circle cx="12.7" cy="9.2" r=".45" fill="#fff"/>
<path d="M8.9 12.5Q9.8 13.4 10.7 12.5" fill="none" stroke="#1B1036" stroke-width=".6" stroke-linecap="round"/>
"""
# README icon: background and foreground together.
sky = [(27,30,1.1),(80,25,1.4),(86,66,1),(22,66,1.3),(74,88,1.1),(45,18,.8),(90,45,.8),(30,90,.8)]
PREVIEW = ('<defs><radialGradient id="night" cx=".36" cy=".26" r=".9"><stop stop-color="#5B3FD0"/><stop offset=".5" stop-color="#2B1A7A"/>'
    '<stop offset="1" stop-color="#0D0630"/></radialGradient><clipPath id="c"><rect x="18" y="18" width="72" height="72" rx="18"/></clipPath></defs>'
    '<g clip-path="url(#c)"><rect width="108" height="108" fill="url(#night)"/>'
    + "".join(f'<circle cx="{x}" cy="{y}" r="{r}" fill="#fff" fill-opacity=".85"/>' for x, y, r in sky) + ICON + '</g>')

OUT = {
    "genie": (svg(768, 768, GENIE, "0 0 512 512"), 768, 768),
    "genie_face": (svg(288, 288, BUST, "84 -14 338 338"), 288, 288),
    "lamp": (svg(960, 600, LAMP, "0 20 640 400"), 960, 600),
    "genie_icon": (svg(432, 432, ICON, "0 0 108 108"), 432, 432),
    "cursor": (svg(384, 384, POINTER, "0 0 24 24"), 384, 384),
}

def main():
    with sync_playwright() as p:
        browser = p.chromium.launch(channel="msedge")
        page = browser.new_page()
        def draw(markup, w, h, path):
            page.set_viewport_size({"width": w, "height": h})
            page.set_content(f'<style>body{{margin:0}}svg{{display:block}}</style>{markup}')
            page.screenshot(path=str(path), omit_background=True)
        for name, (markup, w, h) in OUT.items():
            draw(markup, w, h, RES / f"{name}.png")
        draw(svg(512, 512, PREVIEW, "18 18 72 72"), 512, 512, HERE / "icon.png")
        browser.close()

if __name__ == "__main__":
    main()
