#!/usr/bin/env python3
"""
Clean-room procedural 2D texture generator for Shinobi (Phase 4).
Style: Crisp anime-shinobi pixel art (high-contrast 3-4 tone cel-shading,
tinted dark outlines, zero EXIF/XMP/iCCP/tEXt metadata).

Generates:
  - 24 headband armor textures (512x256 RGBA, mapped to HeadbandModel.java 64x32 x8)
  -  5 ANBU mask armor textures (64x32 RGBA, mapped to AnbuMaskModel.java 64x32)
  -  3 block textures (bonsaitree.png 64x32, paperbomb.png & paperbomb_trans.png 16x16)
  -  3 projectile textures (kunai, explosive_kunai, senbon 32x32 RGBA)
  - 14 3D weapon material atlases (textures/item/weapons/*_3d.png 64x64 RGBA)
  -  2 original branding graphics (src/main/resources/shinobi_logo.png, docs/banner.png)
"""

import math
from pathlib import Path
from PIL import Image, ImageDraw, PngImagePlugin

REPO_ROOT = Path(__file__).resolve().parent.parent
TEX_ROOT = REPO_ROOT / "src/main/resources/assets/shinobi/textures"


def rgba(hex_str: str, alpha: int = 255) -> tuple[int, int, int, int]:
    h = hex_str.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), alpha)


def save_clean_png(img: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    img.convert("RGBA").save(path, format="PNG", pnginfo=PngImagePlugin.PngInfo(), optimize=True)


# ---------------------------------------------------------------------------
# 1. HEADBAND ARMOR TEXTURES (24 files, 512x256 RGBA)
# ---------------------------------------------------------------------------
CLOTH_PALETTES = {
    "black": (rgba("#181b24"), rgba("#262b38"), rgba("#384052"), rgba("#101218")),
    "blue":  (rgba("#162848"), rgba("#223e72"), rgba("#355c9e"), rgba("#0e1930")),
    "red":   (rgba("#4c161e"), rgba("#7c222e"), rgba("#a63242"), rgba("#2c0c12")),
}

HEADBAND_SPECS = [
    ("headband_black_blank", "black", "blank", False),
    ("headband_blue_blank", "blue", "blank", False),
    ("headband_red_blank", "red", "blank", False),
    ("headband_cloudblack", "black", "cloud", False),
    ("headband_cloudblack_scratched", "black", "cloud", True),
    ("headband_grassblack", "black", "grass", False),
    ("headband_grassblack_scratched", "black", "grass", True),
    ("headband_lavavillage", "red", "lava", False),
    ("headband_leafvillage", "blue", "leaf", False),
    ("headband_leafvillage_scratched", "blue", "leaf", True),
    ("headband_leafvillage_black", "black", "leaf", False),
    ("headband_leafvillage_black_scratched", "black", "leaf", True),
    ("headband_mistblack", "black", "mist", False),
    ("headband_mistblack_scratched", "black", "mist", True),
    ("headband_rainblack", "black", "rain", False),
    ("headband_rainblack_scratched", "black", "rain", True),
    ("headband_rock", "black", "rock", False),
    ("headband_rock_scratched", "black", "rock", True),
    ("headband_sandblack", "black", "sand", False),
    ("headband_sandblack_scratched", "black", "sand", True),
    ("headband_soundvillage", "black", "sound", False),
    ("headband_soundvillage_scratched", "black", "sound", True),
    ("headband_waterfallblack", "black", "waterfall", False),
    ("headband_waterfallblack_scratched", "black", "waterfall", True),
]


def draw_village_emblem(d: ImageDraw.ImageDraw, cx: int, cy: int, emblem: str) -> None:
    ink = rgba("#1e2430")
    hi = rgba("#e4eaf4")

    if emblem == "blank":
        return
    elif emblem == "leaf":
        # Crisp stylized spiral + triangular tip
        d.arc([cx - 6, cy - 4, cx + 4, cy + 5], start=30, end=330, fill=ink, width=2)
        d.arc([cx - 4, cy - 2, cx + 2, cy + 3], start=180, end=360, fill=ink, width=1)
        d.line([(cx + 3, cy - 3), (cx + 8, cy - 4)], fill=ink, width=2)
        d.line([(cx - 6, cy + 2), (cx - 9, cy + 4)], fill=ink, width=2)
    elif emblem == "sand":
        # Stylized hourglass / desert glyph
        d.line([(cx - 6, cy - 4), (cx + 6, cy - 4)], fill=ink, width=2)
        d.line([(cx - 6, cy + 4), (cx + 6, cy + 4)], fill=ink, width=2)
        d.line([(cx - 5, cy - 4), (cx + 5, cy + 4)], fill=ink, width=2)
        d.line([(cx + 5, cy - 4), (cx - 5, cy + 4)], fill=ink, width=2)
    elif emblem == "mist":
        # 4 diagonal mist slashes
        for i in range(-1, 3):
            ox = cx - 7 + i * 4
            d.line([(ox, cy + 4), (ox + 3, cy - 4)], fill=ink, width=2)
    elif emblem == "cloud":
        # Twin coiled cloud peaks
        d.arc([cx - 8, cy - 4, cx, cy + 4], start=160, end=360, fill=ink, width=2)
        d.arc([cx - 2, cy - 4, cx + 8, cy + 4], start=180, end=380, fill=ink, width=2)
        d.line([(cx - 8, cy + 3), (cx + 8, cy + 3)], fill=ink, width=2)
    elif emblem == "rock":
        # Layered angular mountain/stone crest
        d.polygon([(cx - 7, cy + 4), (cx - 2, cy - 4), (cx + 3, cy + 4)], outline=ink)
        d.polygon([(cx - 1, cy + 4), (cx + 4, cy - 3), (cx + 8, cy + 4)], outline=ink)
        d.line([(cx - 7, cy + 4), (cx + 8, cy + 4)], fill=ink, width=2)
    elif emblem == "rain":
        # 4 vertical rain pillars
        for ox in (cx - 6, cx - 2, cx + 2, cx + 6):
            d.line([(ox, cy - 4), (ox, cy + 4)], fill=ink, width=2)
    elif emblem == "grass":
        # 3 curved grass blades
        d.line([(cx - 6, cy + 4), (cx - 8, cy - 3)], fill=ink, width=2)
        d.line([(cx, cy + 4), (cx, cy - 4)], fill=ink, width=2)
        d.line([(cx + 6, cy + 4), (cx + 8, cy - 3)], fill=ink, width=2)
    elif emblem == "waterfall":
        # Flowing cascade arcs
        for dy in (-3, 0, 3):
            d.line([(cx - 6, cy + dy), (cx + 2, cy + dy)], fill=ink, width=1)
        d.line([(cx + 2, cy - 3), (cx + 6, cy + 4)], fill=ink, width=2)
        d.line([(cx - 1, cy - 2), (cx + 3, cy + 4)], fill=ink, width=2)
    elif emblem == "sound":
        # Eighth-note / wave crest
        d.ellipse([cx - 6, cy, cx - 1, cy + 4], fill=ink)
        d.line([(cx - 1, cy + 2), (cx - 1, cy - 4)], fill=ink, width=2)
        d.line([(cx - 1, cy - 4), (cx + 6, cy - 2)], fill=ink, width=2)
        d.line([(cx + 6, cy - 2), (cx + 6, cy + 2)], fill=ink, width=1)
    elif emblem == "lava":
        # Jagged flame/volcano twin peaks
        d.line([(cx - 7, cy + 4), (cx - 3, cy - 4), (cx, cy + 1), (cx + 3, cy - 4), (cx + 7, cy + 4)],
               fill=ink, width=2)
    # Subtle bevel highlight below center
    d.point((cx, cy + 5), fill=hi)


def generate_headband(name: str, cloth_key: str, emblem: str, scratched: bool) -> Image.Image:
    W, H = 512, 256
    dark, mid, hi, out = CLOTH_PALETTES[cloth_key]
    img = Image.new("RGBA", (W, H), mid)
    d = ImageDraw.Draw(img)

    # Subtle anime cel-shaded cloth weave & horizontal seam bands across cloth UV area
    for y in range(0, H, 4):
        shade = dark if (y % 16 == 0) else (hi if (y % 16 == 4) else mid)
        d.line([(0, y), (W - 1, y)], fill=shade)
    # Crisp stitched hem borders on cloth regions (HeadbandModel 64x32 scaled x8)
    for band_y in (4, 24, 36, 56, 72, 92):
        d.line([(0, band_y), (W - 1, band_y)], fill=out, width=2)
        d.line([(0, band_y + 2), (W - 1, band_y + 2)], fill=hi, width=1)

    # Knot & trailing ties UV area (texOffs 34,0 & 34,4 & 40,4 -> x=[272..400], y=[0..96])
    d.rectangle([272, 0, 396, 96], fill=mid)
    for y in range(4, 96, 8):
        d.line([(272, y), (396, y)], fill=dark, width=2)
    d.rectangle([272, 0, 396, 96], outline=out, width=2)

    # Metal plate UV area: texOffs(20,0), size(5.2, 1.8, 0.5) -> x=[160..256], y=[0..24]
    plate_bg = rgba("#a8b4c4")
    plate_hi = rgba("#dbe4f0")
    plate_sh = rgba("#687488")
    plate_out = rgba("#1e2430")

    d.rectangle([160, 0, 255, 23], fill=plate_bg)
    # Brushed steel horizontal sheen
    d.rectangle([160, 0, 255, 5], fill=plate_hi)
    d.rectangle([160, 17, 255, 23], fill=plate_sh)

    # Front face of metal_plate: u=[20.5..25.7]*8=[164..206], v=[0.5..2.3]*8=[4..19]
    fx0, fy0, fx1, fy1 = 164, 4, 206, 19
    d.rectangle([fx0, fy0, fx1, fy1], fill=plate_bg, outline=plate_out, width=1)
    # Diagonal specular sheen stripe
    d.line([(fx0 + 4, fy0 + 1), (fx0 + 11, fy1 - 1)], fill=plate_hi, width=2)
    d.line([(fx0 + 14, fy0 + 1), (fx0 + 18, fy1 - 1)], fill=rgba("#edf2fa"), width=1)
    # 6 corner rivets (3 left, 3 right)
    for rx in (fx0 + 3, fx1 - 3):
        for ry in (fy0 + 3, (fy0 + fy1) // 2, fy1 - 3):
            d.rectangle([rx - 1, ry - 1, rx, ry], fill=plate_sh)
            d.point((rx - 1, ry - 1), fill=plate_hi)

    # Village emblem centered on front plate
    cx, cy = (fx0 + fx1) // 2, (fy0 + fy1) // 2
    draw_village_emblem(d, cx, cy, emblem)

    # Rogue-nin deep horizontal scratch across emblem
    if scratched:
        d.line([(fx0 + 6, cy + 1), (fx1 - 6, cy - 1)], fill=rgba("#0e1016"), width=2)
        d.line([(fx0 + 7, cy + 2), (fx1 - 5, cy)], fill=plate_hi, width=1)

    return img


# ---------------------------------------------------------------------------
# 2. ANBU MASK TEXTURES (5 files, 64x32 RGBA, mapped to AnbuMaskModel.java)
# ---------------------------------------------------------------------------
ANBU_SPECS = [
    ("red_anbu_mask",    rgba("#c82832"), rgba("#7c141c"), True,  "cat"),
    ("blue_anbu_mask",   rgba("#2858b8"), rgba("#16326e"), True,  "fox"),
    ("green_anbu_mask",  rgba("#288a4e"), rgba("#14522c"), False, "hound"),
    ("mist_anbu_mask",   rgba("#2e7e8c"), rgba("#164852"), False, "hunter"),
    ("yellow_anbu_mask", rgba("#d89c22"), rgba("#885c10"), False, "hawk"),
]


def generate_anbu_mask(accent, accent_dark, has_ears: bool, motif: str) -> Image.Image:
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    porcelain = rgba("#edf0f4")
    porcelain_hi = rgba("#ffffff")
    porcelain_sh = rgba("#c4ccd8")
    outline = rgba("#1c202a")
    eye_dark = rgba("#12141c")
    strap_mid = rgba("#262b38")
    strap_dark = rgba("#161a22")

    # Main mask cube texOffs(0,0), size(8,8,1) -> full box [0..18, 0..9]
    d.rectangle([0, 0, 17, 9], fill=porcelain_sh)
    # Front face [1..8, 1..8]
    d.rectangle([1, 1, 8, 8], fill=porcelain)
    d.line([(1, 1), (8, 1)], fill=porcelain_hi)
    d.line([(1, 8), (8, 8)], fill=porcelain_sh)
    # Crisp dark almond eye slits
    d.rectangle([2, 3, 3, 4], fill=eye_dark)
    d.rectangle([6, 3, 7, 4], fill=eye_dark)

    # Variant painted anime markings on front face
    if motif == "cat":
        d.line([(2, 2), (3, 2)], fill=accent)
        d.line([(6, 2), (7, 2)], fill=accent)
        d.line([(1, 5), (2, 6)], fill=accent)
        d.line([(8, 5), (7, 6)], fill=accent)
        d.point((4, 2), fill=accent_dark)
        d.point((5, 2), fill=accent_dark)
    elif motif == "fox":
        d.line([(2, 2), (4, 1)], fill=accent)
        d.line([(7, 2), (5, 1)], fill=accent)
        d.point((2, 5), fill=accent)
        d.point((7, 5), fill=accent)
        d.line([(4, 6), (5, 6)], fill=accent_dark)
    elif motif == "hound":
        d.line([(4, 1), (5, 1)], fill=accent)
        d.line([(4, 2), (5, 2)], fill=accent_dark)
        d.line([(2, 5), (2, 7)], fill=accent)
        d.line([(7, 5), (7, 7)], fill=accent)
    elif motif == "hunter":
        # Mist hunter-nin diagonal wave stripes
        d.line([(1, 2), (8, 2)], fill=accent)
        d.line([(2, 6), (7, 6)], fill=accent)
        d.point((4, 5), fill=accent_dark)
        d.point((5, 5), fill=accent_dark)
    elif motif == "hawk":
        d.line([(1, 2), (3, 2)], fill=accent)
        d.line([(6, 2), (8, 2)], fill=accent)
        d.line([(4, 4), (5, 4)], fill=accent)
        d.line([(4, 5), (5, 5)], fill=accent_dark)

    # Brow ridge texOffs(18,0), nose texOffs(18,3), mouth texOffs(18,7)
    d.rectangle([18, 0, 33, 2], fill=porcelain)
    d.line([(19, 1), (25, 1)], fill=accent)
    d.rectangle([18, 3, 24, 6], fill=porcelain_hi)
    d.rectangle([18, 7, 30, 9], fill=porcelain_sh)
    d.line([(20, 8), (23, 8)], fill=outline)

    # Headband straps: left(0,10), right(18,10), back(0,20)
    for rx0, ry0, rx1, ry1 in [(0, 10, 17, 19), (18, 10, 35, 19), (0, 20, 18, 23)]:
        d.rectangle([rx0, ry0, rx1, ry1], fill=strap_mid)
        d.line([(rx0, ry0), (rx1, ry0)], fill=strap_dark)
        d.line([(rx0, ry1), (rx1, ry1)], fill=strap_dark)

    # Animal ears: left_ear(36,0), right_ear(44,0)
    if has_ears:
        for ex in (36, 44):
            d.rectangle([ex, 0, ex + 7, 4], fill=porcelain)
            d.rectangle([ex + 1, 1, ex + 3, 3], fill=porcelain_hi)
            d.point((ex + 2, 2), fill=accent)
            d.point((ex + 2, 3), fill=accent_dark)

    return img


# ---------------------------------------------------------------------------
# 3. BLOCK TEXTURES (bonsaitree.png 64x64, paperbomb*.png 64x64)
# ---------------------------------------------------------------------------
def generate_bonsai_texture() -> Image.Image:
    """
    64x64 modern 4-quadrant tile atlas matched to models/block/bonsai_tree.json:
      TL [ 0..31,  0..31] (uv 0..8, 0..8):  Matte anthracite ceramic pot + subtle rim highlight
      TR [32..63,  0..31] (uv 8..16,0..8):  Textured dark bonsai soil + moss flecks
      BL [ 0..31, 32..63] (uv 0..8, 8..16): Warm gnarled wood bark
      BR [32..63, 32..63] (uv 8..16,8..16): Layered pine foliage (4 green tones)
    """
    img = Image.new("RGBA", (64, 64), rgba("#252830"))
    d = ImageDraw.Draw(img)

    # TL: Matte anthracite / dark ceramic pot [0..31, 0..31]
    d.rectangle([0, 0, 31, 31], fill=rgba("#2b2f38"))
    d.rectangle([0, 0, 31, 4], fill=rgba("#434956"))
    d.line([(0, 5), (31, 5)], fill=rgba("#363b46"))
    d.line([(0, 8), (31, 8)], fill=rgba("#525866"))
    d.rectangle([0, 26, 31, 31], fill=rgba("#1d2027"))
    d.line([(0, 25), (31, 25)], fill=rgba("#22252d"))
    for py in range(6, 25, 3):
        for px in range(1, 31, 4):
            v = (px * 5 + py * 11) % 7
            if v == 0:
                d.point((px, py), fill=rgba("#353a45"))
            elif v == 1:
                d.point((px + 1, py), fill=rgba("#22252d"))

    # TR: Textured dark soil + subtle moss [32..63, 0..31]
    d.rectangle([32, 0, 63, 31], fill=rgba("#3c281a"))
    for sy in range(0, 32, 2):
        for sx in range(32, 64, 2):
            v = (sx * 13 + sy * 7) % 13
            if v < 3:
                d.rectangle([sx, sy, sx + 1, sy + 1], fill=rgba("#2b1c12"))
            elif v == 3 or v == 4:
                d.rectangle([sx, sy, sx + 1, sy + 1], fill=rgba("#4f3624"))
            elif v == 5:
                d.point((sx, sy), fill=rgba("#62442e"))
            elif v == 11:
                d.rectangle([sx, sy, sx + 1, sy + 1], fill=rgba("#447434"))

    # BL: Warm gnarled wood bark [0..31, 32..63]
    d.rectangle([0, 32, 31, 63], fill=rgba("#6a442a"))
    for bx in range(0, 32, 4):
        d.line([(bx, 32), (bx, 63)], fill=rgba("#4a2d1a"))
        d.line([(bx + 1, 32), (bx + 1, 63)], fill=rgba("#7d5235"))
        d.line([(bx + 2, 34), (bx + 2, 61)], fill=rgba("#8c6040"))
        for by in range(34, 62, 6):
            off = (bx * 3 + by) % 3
            d.line([(bx + off, by), (bx + off, by + 2)], fill=rgba("#3b2213"))

    # BR: Layered 4-tone pine foliage [32..63, 32..63]
    d.rectangle([32, 32, 63, 63], fill=rgba("#2c6e35"))
    for fy in range(32, 64, 2):
        for fx in range(32, 64, 2):
            v = (fx * 11 + fy * 17 + (fx ^ fy) * 3) % 16
            if v < 4:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#1d4c25"))
            elif v < 9:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#2f7638"))
            elif v < 13:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#489c4a"))
            else:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#72c262"))
    # Crisp darker cluster underside accents
    for fy in range(35, 63, 6):
        for fx in range(34, 62, 6):
            d.point((fx, fy), fill=rgba("#153a1c"))
            d.point((fx + 1, fy), fill=rgba("#153a1c"))

    return img


def generate_paperbomb_texture(translucent: bool = False) -> Image.Image:
    """
    64x64 RGBA explosive tag texture:
      - Warm aged parchment background with subtle edge shading
      - Fine ink frame, corner ornaments, and seal bars
      - Crisp centered '爆' (Baku) calligraphy + crimson hanko stamp
      - Translucent hidden variant at ~20% opacity (alpha=51) with muted contrast
    """
    alpha = 51 if translucent else 255  # 51/255 = 20.0% opacity (within 18%-22%)

    def tone(hex_col: str) -> tuple[int, int, int, int]:
        r, g, b, _ = rgba(hex_col)
        if translucent:
            # Lower contrast by blending 35% toward muted parchment midtone
            mr, mg, mb = 206, 196, 172
            r = int(r * 0.65 + mr * 0.35)
            g = int(g * 0.65 + mg * 0.35)
            b = int(b * 0.65 + mb * 0.35)
        return (r, g, b, alpha)

    img = Image.new("RGBA", (64, 64), tone("#e8d9b2"))
    d = ImageDraw.Draw(img)

    # Warm parchment base with subtle aged edge vignette
    d.rectangle([0, 0, 63, 63], fill=tone("#dfd0a6"))
    d.rectangle([2, 2, 61, 61], fill=tone("#ecdfb9"))
    d.rectangle([5, 5, 58, 58], fill=tone("#f4ead0"))

    # Fine paper fiber speckles
    for py in range(4, 60, 4):
        for px in range(4, 60, 5):
            if (px * 7 + py * 13) % 5 == 0:
                d.point((px, py), fill=tone("#e3d3a8"))
            elif (px * 11 + py * 3) % 7 == 0:
                d.point((px, py), fill=tone("#faf3e0"))

    ink = tone("#1c181b")
    ink_soft = tone("#383136")
    seal_red = tone("#b5262e")

    # Outer & inner ink frame
    d.rectangle([3, 3, 60, 60], outline=ink, width=2)
    d.rectangle([7, 7, 56, 56], outline=ink_soft, width=1)

    # Corner ornaments (clean geometric L-accents)
    for cx, cy, dx, dy in [(7, 7, 1, 1), (56, 7, -1, 1), (7, 56, 1, -1), (56, 56, -1, -1)]:
        d.line([(cx, cy), (cx + dx * 5, cy)], fill=ink, width=2)
        d.line([(cx, cy), (cx, cy + dy * 5)], fill=ink, width=2)
        rx0, rx1 = sorted((cx + dx * 2, cx + dx * 3))
        ry0, ry1 = sorted((cy + dy * 2, cy + dy * 3))
        d.rectangle([rx0, ry0, rx1, ry1], fill=ink)

    # Decorative top & bottom seal marks
    d.line([(20, 11), (43, 11)], fill=ink, width=2)
    d.line([(20, 52), (43, 52)], fill=ink, width=2)
    d.rectangle([13, 11, 16, 12], fill=ink_soft)
    d.rectangle([47, 11, 50, 12], fill=ink_soft)
    d.rectangle([13, 51, 16, 52], fill=ink_soft)
    d.rectangle([47, 51, 50, 52], fill=ink_soft)

    # Crisp centered '爆' (Baku) calligraphy inside [14..49, 16..48]
    # Left radical: 火 (Fire) [14..25, 18..46]
    d.line([(20, 18), (20, 36)], fill=ink, width=2)       # central stem
    d.line([(20, 35), (15, 45)], fill=ink, width=2)       # left sweep
    d.line([(20, 36), (25, 44)], fill=ink, width=2)       # right kick
    d.line([(15, 25), (17, 30)], fill=ink, width=2)       # left spark
    d.line([(24, 24), (22, 29)], fill=ink, width=2)       # right spark

    # Right component: 暴 [28..49, 17..46]
    # Top 日 (Sun) [30..47, 17..26]
    d.rectangle([30, 17, 47, 26], outline=ink, width=2)
    d.line([(31, 21), (46, 21)], fill=ink, width=2)

    # Middle 共 [28..49, 29..36]
    d.line([(30, 31), (47, 31)], fill=ink, width=2)       # upper bar
    d.line([(34, 28), (34, 35)], fill=ink, width=2)       # left vertical
    d.line([(43, 28), (43, 35)], fill=ink, width=2)       # right vertical
    d.line([(28, 35), (49, 35)], fill=ink, width=2)       # wide lower bar

    # Bottom 氺 (Water/burst) [29..49, 36..46]
    d.line([(38, 36), (38, 46)], fill=ink, width=2)       # vertical hook stem
    d.line([(36, 45), (38, 46)], fill=ink, width=2)       # hook tip
    d.line([(35, 36), (29, 41)], fill=ink, width=2)       # left flare
    d.line([(42, 36), (48, 41)], fill=ink, width=2)       # right flare
    d.line([(32, 43), (35, 41)], fill=ink, width=2)       # lower-left dot
    d.line([(42, 41), (46, 44)], fill=ink, width=2)       # lower-right stroke

    # Small crimson hanko stamp in lower-right corner
    d.rectangle([48, 44, 54, 50], outline=seal_red, width=1)
    d.line([(50, 46), (52, 46)], fill=seal_red)
    d.line([(51, 46), (51, 49)], fill=seal_red)

    return img


# ---------------------------------------------------------------------------
# 4. PROJECTILE FALLBACK TEXTURES (3 files, 32x32 RGBA)
# ---------------------------------------------------------------------------
def generate_projectile_texture(kind: str) -> Image.Image:
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    out = rgba("#12151e")
    steel = rgba("#b8c4d4")
    steel_hi = rgba("#e6eef8")
    steel_sh = rgba("#687488")
    wrap = rgba("#e4e0d4")

    if kind in ("kunai", "explosive_kunai"):
        # Horizontal dart sprite centered at y=16
        d.polygon([(3, 16), (11, 11), (18, 14), (18, 18), (11, 21)], fill=steel, outline=out)
        d.line([(5, 15), (17, 15)], fill=steel_hi)
        d.line([(5, 17), (17, 17)], fill=steel_sh)
        # Wrapped grip
        d.rectangle([18, 14, 25, 18], fill=wrap, outline=out)
        for wx in (20, 22, 24):
            d.line([(wx, 15), (wx, 17)], fill=rgba("#9e988a"))
        # Pommel ring
        d.ellipse([25, 13, 30, 19], outline=out, fill=steel_sh)
        d.ellipse([27, 15, 28, 17], fill=(0, 0, 0, 0))
        if kind == "explosive_kunai":
            # Crimson paper bomb tag wrapped around grip
            d.rectangle([19, 12, 24, 21], fill=rgba("#f0e4c4"), outline=rgba("#a6242c"))
            d.line([(21, 14), (22, 19)], fill=rgba("#1e1a20"))
    elif kind == "senbon":
        # Sleek metallic throwing needle
        d.line([(2, 16), (29, 16)], fill=out, width=3)
        d.line([(3, 16), (28, 16)], fill=steel, width=1)
        d.line([(5, 15), (24, 15)], fill=steel_hi, width=1)
        # Center grip band
        d.rectangle([13, 15, 18, 17], fill=rgba("#384254"), outline=out)

    return img


# 5. 3D weapon *_3d.png textures are author-created assets preserved under
#    textures/item/weapons/ and are intentionally not generated here.


# ---------------------------------------------------------------------------
# 6. ORIGINAL BRANDING GRAPHICS (shinobi_logo.png & docs/banner.png)
# ---------------------------------------------------------------------------
def draw_shuriken_emblem(d: ImageDraw.ImageDraw, cx: int, cy: int, r_outer: int, r_inner: int,
                         fill, hi, outline) -> None:
    pts = []
    for i in range(8):
        ang = math.radians(i * 45 - 22.5)
        r = r_outer if i % 2 == 0 else r_inner
        pts.append((cx + math.cos(ang) * r, cy + math.sin(ang) * r))
    d.polygon(pts, fill=fill, outline=outline)
    # Inner specular cross
    d.line([(cx - r_outer * 0.65, cy), (cx + r_outer * 0.65, cy)], fill=hi, width=2)
    d.line([(cx, cy - r_outer * 0.65), (cx, cy + r_outer * 0.65)], fill=hi, width=2)
    # Center ring
    cr = max(4, r_inner // 2)
    d.ellipse([cx - cr, cy - cr, cx + cr, cy + cr], fill=outline, outline=hi, width=2)


# Minimalist 5x7 geometric pixel font for crisp procedural branding titles
PIXEL_FONT = {
    "S": ["01111", "10000", "10000", "01110", "00001", "00001", "11110"],
    "H": ["10001", "10001", "10001", "11111", "10001", "10001", "10001"],
    "I": ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    "N": ["10001", "11001", "10101", "10011", "10001", "10001", "10001"],
    "O": ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    "B": ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    "A": ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
    "R": ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    "U": ["10001", "10001", "10001", "10001", "10001", "10001", "01110"],
    "T": ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    "M": ["10001", "11011", "10101", "10001", "10001", "10001", "10001"],
    "D": ["11110", "10001", "10001", "10001", "10001", "10001", "11110"],
    "E": ["11111", "10000", "10000", "11110", "10000", "10000", "11111"],
    "V": ["10001", "10001", "10001", "10001", "10001", "01010", "00100"],
    "2": ["01110", "10001", "00001", "00110", "01000", "10000", "11111"],
    "6": ["01110", "10000", "11110", "10001", "10001", "10001", "01110"],
    "3": ["11110", "00001", "00001", "01110", "00001", "00001", "11110"],
    ".": ["00000", "00000", "00000", "00000", "00000", "00100", "00100"],
    "-": ["00000", "00000", "00000", "11111", "00000", "00000", "00000"],
    " ": ["00000", "00000", "00000", "00000", "00000", "00000", "00000"],
}


def draw_pixel_text(d: ImageDraw.ImageDraw, x: int, y: int, text: str, scale: int,
                    fill, shadow=None) -> None:
    cursor_x = x
    for ch in text.upper():
        glyph = PIXEL_FONT.get(ch, PIXEL_FONT[" "])
        for row_idx, row in enumerate(glyph):
            for col_idx, bit in enumerate(row):
                if bit == "1":
                    px = cursor_x + col_idx * scale
                    py = y + row_idx * scale
                    if shadow:
                        d.rectangle([px + scale // 2, py + scale // 2,
                                     px + scale + scale // 2 - 1, py + scale + scale // 2 - 1],
                                    fill=shadow)
                    d.rectangle([px, py, px + scale - 1, py + scale - 1], fill=fill)
        cursor_x += 6 * scale


def generate_mod_logo() -> Image.Image:
    W, H = 400, 125
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Sleek dark shinobi plaque with crimson & gold trim
    d.rounded_rectangle([6, 10, W - 7, H - 11], radius=12, fill=rgba("#141824", 242),
                        outline=rgba("#c82c38"), width=3)
    d.rounded_rectangle([12, 16, W - 13, H - 17], radius=8, outline=rgba("#e4b448", 180), width=1)

    # Left minimalist 4-point shuriken crest
    draw_shuriken_emblem(d, 64, H // 2, 30, 12,
                         fill=rgba("#b8c4d4"), hi=rgba("#edf4fc"), outline=rgba("#10121a"))

    # Crisp geometric pixel typography
    draw_pixel_text(d, 114, 34, "SHINOBI", scale=6, fill=rgba("#f4f6fa"), shadow=rgba("#0a0c12"))
    draw_pixel_text(d, 116, 86, "NARUTO-MOD 26.3", scale=2, fill=rgba("#e8b848"))
    return img


def generate_readme_banner() -> Image.Image:
    W, H = 1200, 320
    img = Image.new("RGBA", (W, H), rgba("#101420"))
    d = ImageDraw.Draw(img)

    # Subtle horizontal slate-indigo gradient bands
    for y in range(H):
        t = y / (H - 1)
        r = int(16 + 14 * (1.0 - abs(t - 0.5) * 2))
        g = int(20 + 18 * (1.0 - abs(t - 0.5) * 2))
        b = int(32 + 28 * (1.0 - abs(t - 0.5) * 2))
        d.line([(0, y), (W - 1, y)], fill=(r, g, b, 255))

    # Diagonal crimson shinobi slash accents
    d.polygon([(0, 0), (260, 0), (140, H), (0, H)], fill=rgba("#7c1c26", 120))
    d.polygon([(W - 220, 0), (W, 0), (W, H), (W - 340, H)], fill=rgba("#1a263e", 160))
    d.line([(260, 0), (140, H)], fill=rgba("#d8323e"), width=4)
    d.line([(272, 0), (152, H)], fill=rgba("#e8b848"), width=2)

    # Crisp border frame
    d.rectangle([12, 12, W - 13, H - 13], outline=rgba("#38445c"), width=2)
    d.rectangle([18, 18, W - 19, H - 19], outline=rgba("#c82c38", 160), width=1)

    # Left shuriken crest
    draw_shuriken_emblem(d, 175, H // 2, 68, 26,
                         fill=rgba("#b8c6d8"), hi=rgba("#f0f6fc"), outline=rgba("#0e1018"))

    # Right subtle concentric chakra rings
    for rad, col in [(88, rgba("#c82c38", 110)), (62, rgba("#e8b848", 140)), (36, rgba("#48a8e8", 150))]:
        d.ellipse([W - 180 - rad, H // 2 - rad, W - 180 + rad, H // 2 + rad], outline=col, width=3)

    # Title & subtitle
    draw_pixel_text(d, 310, 86, "NARUTO-MOD", scale=10, fill=rgba("#f4f6fa"), shadow=rgba("#080a10"))
    draw_pixel_text(d, 314, 184, "SHINOBI UNIVERSE", scale=4, fill=rgba("#e8b848"), shadow=rgba("#0a0c12"))
    draw_pixel_text(d, 314, 232, "MINECRAFT 26.3", scale=3, fill=rgba("#a8b8d0"))

    return img


def main() -> None:
    count = 0
    # 1. 24 Headbands
    hb_dir = TEX_ROOT / "models/armor/headband"
    for fname, cloth_key, emblem, scratched in HEADBAND_SPECS:
        save_clean_png(generate_headband(fname, cloth_key, emblem, scratched), hb_dir / f"{fname}.png")
        count += 1

    # 2. 5 ANBU Masks
    armor_dir = TEX_ROOT / "models/armor"
    for fname, accent, accent_dark, has_ears, motif in ANBU_SPECS:
        save_clean_png(generate_anbu_mask(accent, accent_dark, has_ears, motif), armor_dir / f"{fname}.png")
        count += 1

    # 3. 3 Block textures
    save_clean_png(generate_bonsai_texture(), TEX_ROOT / "block/deco/bonsaitree.png")
    save_clean_png(generate_paperbomb_texture(False), TEX_ROOT / "block/weapons/paperbomb.png")
    save_clean_png(generate_paperbomb_texture(True), TEX_ROOT / "block/weapons/paperbomb_trans.png")
    count += 3

    # 4. 3 Projectile textures
    proj_dir = TEX_ROOT / "entity/projectiles"
    for kind in ("kunai", "explosive_kunai", "senbon"):
        save_clean_png(generate_projectile_texture(kind), proj_dir / f"{kind}.png")
        count += 1

    # 6. 2 Brand images
    save_clean_png(generate_mod_logo(), REPO_ROOT / "src/main/resources/shinobi_logo.png")
    save_clean_png(generate_readme_banner(), REPO_ROOT / "docs/banner.png")
    count += 2

    print(f"Generated {count} clean-room metadata-free PNG textures successfully.")


if __name__ == "__main__":
    main()
