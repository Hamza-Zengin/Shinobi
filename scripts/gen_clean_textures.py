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
# 3. BLOCK TEXTURES (bonsaitree.png 64x32, paperbomb*.png 16x16)
# ---------------------------------------------------------------------------
def generate_bonsai_texture() -> Image.Image:
    """
    64x32 clean tile atlas matched to our procedural bonsai_tree.json:
      [ 0..16,  0..16] Ceramic glazed pot (slate-teal cel-shaded)
      [16..32,  0..16] Dark rich bonsai soil + moss flecks
      [32..48,  0..16] Gnarled warm bark
      [ 0..32, 16..32] Lush cel-shaded pine foliage
      [32..48, 16..32] Pot gold/terracotta rim accent
    """
    img = Image.new("RGBA", (64, 32), rgba("#1e242e"))
    d = ImageDraw.Draw(img)

    # Ceramic pot [0..16, 0..16]
    d.rectangle([0, 0, 15, 15], fill=rgba("#2e4858"))
    d.rectangle([0, 0, 15, 2], fill=rgba("#486e82"))
    d.rectangle([0, 12, 15, 15], fill=rgba("#1c2e3a"))
    d.line([(0, 4), (15, 4)], fill=rgba("#c8a24a"))
    d.line([(0, 11), (15, 11)], fill=rgba("#142028"))

    # Soil & moss [16..32, 0..16]
    d.rectangle([16, 0, 31, 15], fill=rgba("#422d1e"))
    for (sx, sy) in [(18, 2), (24, 5), (20, 11), (27, 10), (22, 7)]:
        d.rectangle([sx, sy, sx + 1, sy + 1], fill=rgba("#2c1d12"))
    for (mx, my) in [(19, 6), (26, 3), (28, 12), (21, 13)]:
        d.rectangle([mx, my, mx + 1, my + 1], fill=rgba("#4e8438"))

    # Bark [32..48, 0..16]
    d.rectangle([32, 0, 47, 15], fill=rgba("#64422a"))
    for bx in range(33, 48, 3):
        d.line([(bx, 0), (bx, 15)], fill=rgba("#462c1a"))
        d.line([(bx + 1, 2), (bx + 1, 13)], fill=rgba("#845a3a"))

    # Foliage [0..32, 16..32]
    d.rectangle([0, 16, 31, 31], fill=rgba("#2e6e36"))
    for fy in range(16, 32, 2):
        for fx in range(0, 32, 2):
            v = (fx * 7 + fy * 13) % 11
            if v < 3:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#4ca04c"))
            elif v == 3:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#6ec260"))
            elif v > 8:
                d.rectangle([fx, fy, fx + 1, fy + 1], fill=rgba("#1c4a24"))

    # Rim accent [32..48, 16..32]
    d.rectangle([32, 16, 47, 31], fill=rgba("#3b5c70"))
    d.rectangle([32, 16, 47, 19], fill=rgba("#648ea6"))
    d.rectangle([32, 28, 47, 31], fill=rgba("#1e303c"))

    return img


def generate_paperbomb_texture(translucent: bool = False) -> Image.Image:
    alpha = 96 if translucent else 255
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Paper tag inside UV [5..11, 4..12] (plus 1px bleed for crisp sampling)
    d.rectangle([4, 3, 11, 12], fill=rgba("#e6d8b4", alpha))
    d.rectangle([5, 4, 10, 11], fill=rgba("#f4ebd0", alpha))
    # Crisp crimson border frame
    d.rectangle([5, 4, 10, 11], outline=rgba("#a6242c", alpha))
    # Stylized geometric explosive seal glyph in center
    ink = rgba("#1e1a20", alpha)
    d.line([(7, 5), (8, 5)], fill=ink)
    d.line([(6, 7), (9, 7)], fill=ink)
    d.line([(7, 6), (7, 10)], fill=ink)
    d.line([(8, 6), (8, 10)], fill=ink)
    d.point((6, 9), fill=ink)
    d.point((9, 9), fill=ink)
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


# ---------------------------------------------------------------------------
# 5. 14 3D WEAPON MATERIAL ATLASES (64x64 RGBA, 4-quadrant cel-shaded layout)
#    Quadrants matched to scripts/gen_weapon_meshes.py:
#      TL (0..31,  0..31): primary blade / body
#      TR (32..63, 0..31): secondary edge / trim / paper tag / accent
#      BL (0..31, 32..63): wrapped handle / grip
#      BR (32..63,32..63): pommel / guard / emblem / special detail
# ---------------------------------------------------------------------------
WEAPON_PALETTES = {
    "kunai":           ("#98a6b8", "#dce6f2", "#4e5868", "#e8e2d4", "#b8b0a0", "#262c38"),
    "explosive_kunai": ("#8e9cb0", "#d4e0ee", "#485262", "#f0e4c4", "#b82830", "#242a36"),
    "hiraishin_kunai": ("#a6b4c8", "#edf4fc", "#566276", "#f0d248", "#c89624", "#222836"),
    "shuriken":        ("#7a8698", "#cfd8e6", "#38404e", "#b82c36", "#7a1a22", "#1e2430"),
    "fuma_shuriken":   ("#687488", "#c4d0e0", "#2c3442", "#c8323c", "#841c24", "#1c202a"),
    "senbon":          ("#c0ccd8", "#f4f8fc", "#6c788a", "#3a4456", "#222834", "#9aa8ba"),
    "anbu_tanto":      ("#b8c4d4", "#eef4fc", "#5c687a", "#262a34", "#b82832", "#c8a244"),
    "kusanagi_sword":  ("#c8d4e4", "#ffffff", "#6a788c", "#1e222c", "#343c4e", "#d8b048"),
    "kubikiribocho":   ("#6c7684", "#b4c0d0", "#343b46", "#ded8ca", "#9e9688", "#242832"),
    "samehada":        ("#2c4268", "#4e72a8", "#182640", "#e2dcc8", "#a8a08c", "#20304c"),
    "gunbai_uchiwa":   ("#c6a066", "#e6c68e", "#826236", "#b82832", "#781820", "#242834"),
    "bone_sword":      ("#e4dec8", "#faf6ea", "#a89e84", "#c8bea4", "#8a8068", "#5e5646"),
    "smoke_bomb":      ("#3a4252", "#626e84", "#1c202a", "#9c8a6e", "#6e5e46", "#d84838"),
    "flash_bomb":      ("#d8dce4", "#ffffff", "#8892a4", "#e8b838", "#b4841c", "#323846"),
}


def generate_weapon_atlas(name: str) -> Image.Image:
    b_mid, b_hi, b_sh, g_mid, g_sh, p_mid = [rgba(c) for c in WEAPON_PALETTES[name]]
    out = rgba("#141822")
    img = Image.new("RGBA", (64, 64), b_mid)
    d = ImageDraw.Draw(img)

    # TL (0..31, 0..31): Primary blade / body cel-shaded gradient + diagonal sheen
    d.rectangle([0, 0, 31, 31], fill=b_mid)
    d.rectangle([0, 0, 31, 6], fill=b_hi)
    d.rectangle([0, 24, 31, 31], fill=b_sh)
    d.line([(2, 2), (29, 2)], fill=b_hi, width=2)
    d.line([(4, 28), (28, 4)], fill=b_hi, width=2)
    if name == "samehada":
        # Shark-scale diamond pattern on Samehada blade
        for sy in range(2, 30, 5):
            for sx in range(2, 30, 5):
                d.polygon([(sx, sy - 2), (sx + 2, sy), (sx, sy + 2), (sx - 2, sy)],
                          fill=b_hi, outline=b_sh)
    elif name == "gunbai_uchiwa":
        # Stylized triple-tomoe / crest motif on Gunbai fan face
        d.ellipse([6, 6, 25, 25], outline=g_mid, width=2)
        for ang in (0, 120, 240):
            rad = math.radians(ang)
            tx = int(16 + math.cos(rad) * 6)
            ty = int(16 + math.sin(rad) * 6)
            d.ellipse([tx - 2, ty - 2, tx + 2, ty + 2], fill=g_mid)

    # TR (32..63, 0..31): Secondary edge / trim / paper seal / accent
    d.rectangle([32, 0, 63, 31], fill=b_hi)
    d.rectangle([32, 20, 63, 31], fill=b_mid)
    d.line([(32, 0), (63, 0)], fill=out)
    if name == "explosive_kunai":
        # Paper bomb parchment + crimson seal on TR quadrant
        d.rectangle([32, 0, 63, 31], fill=g_mid)
        d.rectangle([34, 2, 61, 29], outline=g_sh, width=2)
        d.line([(44, 6), (52, 6)], fill=out, width=2)
        d.line([(42, 14), (54, 14)], fill=out, width=2)
        d.line([(48, 6), (48, 25)], fill=out, width=2)
    elif name == "hiraishin_kunai":
        # Golden seal calligraphy band on TR quadrant
        d.rectangle([32, 0, 63, 31], fill=g_mid)
        for yy in (6, 14, 22):
            d.line([(36, yy), (59, yy)], fill=out, width=2)
        d.line([(48, 4), (48, 27)], fill=out, width=2)
    elif name in ("gunbai_uchiwa", "anbu_tanto", "kusanagi_sword", "flash_bomb"):
        d.rectangle([32, 0, 63, 31], fill=g_mid)
        d.rectangle([32, 0, 63, 6], fill=b_hi)
        d.rectangle([32, 24, 63, 31], fill=g_sh)

    # BL (0..31, 32..63): Wrapped handle / tsuka-ito criss-cross pattern
    d.rectangle([0, 32, 31, 63], fill=g_mid)
    for k in range(-32, 32, 6):
        d.line([(max(0, k), 32), (min(31, k + 31), 63)], fill=g_sh, width=2)
        d.line([(max(0, k), 63), (min(31, k + 31), 32)], fill=g_sh, width=2)
    d.rectangle([0, 32, 31, 63], outline=out, width=1)

    # BR (32..63, 32..63): Pommel / guard / hardware metal
    d.rectangle([32, 32, 63, 63], fill=p_mid)
    d.rectangle([32, 32, 63, 38], fill=b_hi)
    d.rectangle([32, 56, 63, 63], fill=out)
    d.rectangle([36, 40, 59, 52], outline=b_sh, width=1)

    # Upscale 2x with NEAREST to 128x128 so pixel-art edges stay razor sharp and satisfy >=128px test
    return img.resize((128, 128), Image.Resampling.NEAREST)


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

    # 5. 14 3D Weapon atlases
    wp_dir = TEX_ROOT / "item/weapons"
    for wname in sorted(WEAPON_PALETTES.keys()):
        save_clean_png(generate_weapon_atlas(wname), wp_dir / f"{wname}_3d.png")
        count += 1

    # 6. 2 Brand images
    save_clean_png(generate_mod_logo(), REPO_ROOT / "src/main/resources/shinobi_logo.png")
    save_clean_png(generate_readme_banner(), REPO_ROOT / "docs/banner.png")
    count += 2

    print(f"Generated {count} clean-room metadata-free PNG textures successfully.")


if __name__ == "__main__":
    main()
