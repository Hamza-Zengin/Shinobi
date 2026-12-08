#!/usr/bin/env python3
"""
Clean-room procedural 3D mesh & block model generator for Shinobi (Phase 4).
Style: Low-poly crisp/beveled geometry, Minecraft-scaled silhouettes, flat-shaded
faces with clean normals, and 4-quadrant UV mapping aligned with gen_clean_textures.py.

Generates:
  - 14 weapon .obj + .mtl pairs under models/item/weapons/
  -  3 block model JSONs under models/block/ (bonsai_tree, paper_bomb, paper_bomb_hidden)
"""

import json
import math
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
WEAPON_DIR = REPO_ROOT / "src/main/resources/assets/shinobi/models/item/weapons"
BLOCK_DIR = REPO_ROOT / "src/main/resources/assets/shinobi/models/block"

# UV quadrants for weapon atlas with flip_v: true in NeoForge OBJ loader.
# NeoForge maps v_png = 1 - v_obj (where v_png=0 is top of PNG, v_png=1 is bottom).
# Stay 2px inside each quadrant to avoid bleed.
UV_BLADE = (0.04, 0.54, 0.46, 0.96)   # TL in PNG: primary blade / body
UV_TRIM  = (0.54, 0.54, 0.96, 0.96)   # TR in PNG: secondary edge / seal / trim
UV_GRIP  = (0.04, 0.04, 0.46, 0.46)   # BL in PNG: wrapped handle / grip
UV_METAL = (0.54, 0.04, 0.96, 0.46)   # BR in PNG: guard / pommel / hardware


def vec_sub(a, b):
    return (a[0] - b[0], a[1] - b[1], a[2] - b[2])


def vec_cross(a, b):
    return (
        a[1] * b[2] - a[2] * b[1],
        a[2] * b[0] - a[0] * b[2],
        a[0] * b[1] - a[1] * b[0],
    )


def vec_norm(v):
    l = math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
    if l < 1e-9:
        return (0.0, 1.0, 0.0)
    return (v[0] / l, v[1] / l, v[2] / l)


class MeshBuilder:
    """Clean flat-shaded low-poly OBJ mesh builder."""

    def __init__(self, name: str):
        self.name = name
        self.verts: list[tuple[float, float, float]] = []
        self.uvs: list[tuple[float, float]] = []
        self.norms: list[tuple[float, float, float]] = []
        self.faces: list[list[tuple[int, int, int]]] = []

    def add_quad(self, p0, p1, p2, p3, uv_box=UV_BLADE):
        u0, v0, u1, v1 = uv_box
        n = vec_norm(vec_cross(vec_sub(p1, p0), vec_sub(p2, p0)))
        ni = len(self.norms) + 1
        self.norms.append(n)
        pts = [p0, p1, p2, p3]
        uvs = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
        face = []
        for p, uv in zip(pts, uvs):
            vi = len(self.verts) + 1
            ti = len(self.uvs) + 1
            self.verts.append(p)
            self.uvs.append(uv)
            face.append((vi, ti, ni))
        self.faces.append(face)

    def add_tri(self, p0, p1, p2, uv_box=UV_BLADE):
        u0, v0, u1, v1 = uv_box
        n = vec_norm(vec_cross(vec_sub(p1, p0), vec_sub(p2, p0)))
        ni = len(self.norms) + 1
        self.norms.append(n)
        pts = [p0, p1, p2]
        uvs = [(u0, v0), (u1, v0), (0.5 * (u0 + u1), v1)]
        face = []
        for p, uv in zip(pts, uvs):
            vi = len(self.verts) + 1
            ti = len(self.uvs) + 1
            self.verts.append(p)
            self.uvs.append(uv)
            face.append((vi, ti, ni))
        self.faces.append(face)

    def add_box(self, cx, cy, cz, sx, sy, sz, uv_box=UV_BLADE):
        hx, hy, hz = sx * 0.5, sy * 0.5, sz * 0.5
        x0, x1 = cx - hx, cx + hx
        y0, y1 = cy - hy, cy + hy
        z0, z1 = cz - hz, cz + hz
        # Front (+Z), Back (-Z), Right (+X), Left (-X), Top (+Y), Bottom (-Y)
        self.add_quad((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), uv_box)
        self.add_quad((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0), uv_box)
        self.add_quad((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1), uv_box)
        self.add_quad((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), uv_box)
        self.add_quad((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0), uv_box)
        self.add_quad((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), uv_box)

    def add_diamond_loft(self, rings: list[tuple[float, float, float]], uv_box=UV_BLADE,
                         cx=0.5, cz=0.5, cap_bottom=True, cap_top=True):
        """
        Lofts a crisp 4-sided beveled diamond cross-section along Y.
        Each ring is (y, half_x, half_z).
        """
        def ring_pts(y, rx, rz):
            return [
                (cx + rx, y, cz),
                (cx, y, cz + rz),
                (cx - rx, y, cz),
                (cx, y, cz - rz),
            ]

        for i in range(len(rings) - 1):
            r0 = ring_pts(*rings[i])
            r1 = ring_pts(*rings[i + 1])
            for k in range(4):
                kn = (k + 1) % 4
                self.add_quad(r0[k], r1[k], r1[kn], r0[kn], uv_box)

        if cap_bottom and len(rings) >= 1:
            r0 = ring_pts(*rings[0])
            self.add_quad(r0[0], r0[1], r0[2], r0[3], uv_box)
        if cap_top and len(rings) >= 1:
            rt = ring_pts(*rings[-1])
            self.add_quad(rt[0], rt[3], rt[2], rt[1], uv_box)

    def add_oct_prism(self, y0, y1, r0, r1, uv_box=UV_GRIP, cx=0.5, cz=0.5, sides=8):
        """Crisp low-poly faceted tapered prism along Y."""
        def pts(y, r):
            return [
                (cx + math.cos(2 * math.pi * i / sides) * r, y,
                 cz + math.sin(2 * math.pi * i / sides) * r)
                for i in range(sides)
            ]

        p0 = pts(y0, r0)
        p1 = pts(y1, r1)
        for i in range(sides):
            j = (i + 1) % sides
            self.add_quad(p0[i], p1[i], p1[j], p0[j], uv_box)
        # Caps (outward: bottom -Y, top +Y)
        c_bot = (cx, y0, cz)
        c_top = (cx, y1, cz)
        for i in range(sides):
            j = (i + 1) % sides
            self.add_tri(c_bot, p0[i], p0[j], uv_box)
            self.add_tri(c_top, p1[j], p1[i], uv_box)

    def add_ring(self, cx, cy, cz, r_major, r_minor, uv_box=UV_METAL, segs=8):
        """Low-poly faceted pommel ring lying in the XY plane."""
        for i in range(segs):
            a0 = 2 * math.pi * i / segs
            a1 = 2 * math.pi * ((i + 1) % segs) / segs
            for s0, s1 in [(0, 1), (1, 2), (2, 3), (3, 0)]:
                # 4-sided square tube around ring (CCW outward from tube centerline)
                offs = [
                    (r_minor, 0.0),
                    (0.0, r_minor),
                    (-r_minor, 0.0),
                    (0.0, -r_minor),
                ]
                dr0, dz0 = offs[s0]
                dr1, dz1 = offs[s1]
                p00 = (cx + math.cos(a0) * (r_major + dr0), cy + math.sin(a0) * (r_major + dr0), cz + dz0)
                p10 = (cx + math.cos(a1) * (r_major + dr0), cy + math.sin(a1) * (r_major + dr0), cz + dz0)
                p11 = (cx + math.cos(a1) * (r_major + dr1), cy + math.sin(a1) * (r_major + dr1), cz + dz1)
                p01 = (cx + math.cos(a0) * (r_major + dr1), cy + math.sin(a0) * (r_major + dr1), cz + dz1)
                self.add_quad(p00, p10, p11, p01, uv_box)

    def add_faceted_sphere(self, cx, cy, cz, radius, uv_box=UV_BLADE, stacks=5, slices=8):
        """Low-poly crisp faceted orb (for smoke/flash bombs)."""
        rings = []
        for s in range(1, stacks):
            phi = math.pi * s / stacks
            y = cy + math.cos(phi) * radius
            r = math.sin(phi) * radius
            ring = [
                (cx + math.cos(2 * math.pi * i / slices) * r, y,
                 cz + math.sin(2 * math.pi * i / slices) * r)
                for i in range(slices)
            ]
            rings.append(ring)
        top = (cx, cy + radius, cz)
        bot = (cx, cy - radius, cz)
        for i in range(slices):
            j = (i + 1) % slices
            self.add_tri(top, rings[0][j], rings[0][i], uv_box)
            self.add_tri(bot, rings[-1][i], rings[-1][j], uv_box)
        for r_idx in range(len(rings) - 1):
            for i in range(slices):
                j = (i + 1) % slices
                self.add_quad(rings[r_idx][i], rings[r_idx][j],
                              rings[r_idx + 1][j], rings[r_idx + 1][i], uv_box)

    def write(self, out_dir: Path) -> None:
        out_dir.mkdir(parents=True, exist_ok=True)
        mtl_name = f"{self.name}.mtl"
        mat_name = f"{self.name}_mat"

        mtl_content = (
            f"# Clean-room procedural material for {self.name}\n"
            f"newmtl {mat_name}\n"
            f"Ka 1.000 1.000 1.000\n"
            f"Kd 1.000 1.000 1.000\n"
            f"Ks 0.150 0.150 0.150\n"
            f"d 1.0\n"
            f"illum 2\n"
            f"map_Kd #texture\n"
        )
        (out_dir / mtl_name).write_text(mtl_content, encoding="utf-8")

        lines = [
            f"# Clean-room procedural low-poly weapon model: {self.name}",
            f"mtllib {mtl_name}",
            f"o {self.name}",
            f"usemtl {mat_name}",
            "",
        ]
        for vx, vy, vz in self.verts:
            lines.append(f"v {vx:.6f} {vy:.6f} {vz:.6f}")
        for u, v in self.uvs:
            lines.append(f"vt {u:.6f} {v:.6f}")
        for nx, ny, nz in self.norms:
            lines.append(f"vn {nx:.6f} {ny:.6f} {nz:.6f}")
        lines.append("")
        for face in self.faces:
            toks = " ".join(f"{vi}/{ti}/{ni}" for vi, ti, ni in face)
            lines.append(f"f {toks}")
        lines.append("")
        (out_dir / f"{self.name}.obj").write_text("\n".join(lines), encoding="utf-8")


# ---------------------------------------------------------------------------
# 14 PROCEDURAL WEAPON GEOMETRIES
# ---------------------------------------------------------------------------
def build_kunai(explosive: bool = False) -> MeshBuilder:
    m = MeshBuilder("explosive_kunai" if explosive else "kunai")
    # Crisp 4-faceted diamond kunai blade (normalized total length ~0.42)
    m.add_diamond_loft([
        (0.505, 0.038, 0.024),
        (0.565, 0.088, 0.034),
        (0.645, 0.056, 0.024),
        (0.710, 0.008, 0.008),
    ], UV_BLADE)
    # Bolster collar
    m.add_oct_prism(0.480, 0.505, 0.046, 0.044, UV_METAL, sides=6)
    # Wrapped grip (radius >= 0.04 for Minecraft pixel readability)
    m.add_oct_prism(0.370, 0.480, 0.040, 0.040, UV_GRIP, sides=6)
    # Pommel ring
    m.add_ring(0.50, 0.335, 0.50, 0.036, 0.012, UV_METAL, segs=8)
    if explosive:
        # Crisp folded paper bomb tag wrapped around grip + trailing slip
        m.add_box(0.50, 0.425, 0.50, 0.095, 0.095, 0.095, UV_TRIM)
        m.add_box(0.560, 0.405, 0.50, 0.024, 0.085, 0.062, UV_TRIM)
    return m


def build_hiraishin_kunai() -> MeshBuilder:
    m = MeshBuilder("hiraishin_kunai")
    # Central wide diamond blade (normalized total length ~0.44)
    m.add_diamond_loft([
        (0.490, 0.040, 0.024),
        (0.560, 0.078, 0.032),
        (0.645, 0.050, 0.022),
        (0.720, 0.008, 0.008),
    ], UV_BLADE)
    # Twin side prongs (distinctive 3-pronged Flying Raijin silhouette)
    for side in (-1.0, 1.0):
        m.add_diamond_loft([
            (0.500, 0.026, 0.018),
            (0.555, 0.042, 0.024),
            (0.620, 0.008, 0.008),
        ], UV_BLADE, cx=0.50 + side * 0.095, cz=0.50)
        # Bridge connecting side prong to central guard
        m.add_box(0.50 + side * 0.050, 0.505, 0.50, 0.085, 0.034, 0.032, UV_METAL)
    # Gold seal-wrapped grip
    m.add_oct_prism(0.365, 0.490, 0.042, 0.042, UV_TRIM, sides=6)
    m.add_ring(0.50, 0.330, 0.50, 0.038, 0.012, UV_METAL, segs=8)
    return m


def build_shuriken(fuma: bool = False) -> MeshBuilder:
    m = MeshBuilder("fuma_shuriken" if fuma else "shuriken")
    hub_r = 0.140 if fuma else 0.075
    tip_r = 0.420 if fuma else 0.210
    thick = 0.032 if fuma else 0.024
    w_base = 0.085 if fuma else 0.046
    w_mid = 0.112 if fuma else 0.062
    r_mid = 0.250 if fuma else 0.128
    cx, cy, cz = 0.50, 0.50, 0.50

    # Central octagonal ring hub
    m.add_ring(cx, cy, cz, hub_r * 0.72, thick * 0.90, UV_METAL, segs=8)

    # 4 crisp beveled throwing blades
    for k in range(4):
        ang = math.radians(k * 90)
        ca, sa = math.cos(ang), math.sin(ang)
        pa, qa = -sa, ca  # perpendicular

        def pt(r, w, dz):
            return (cx + ca * r + pa * w, cy + sa * r + qa * w, cz + dz)

        b_l = pt(hub_r * 0.8, -w_base, 0.0)
        b_r = pt(hub_r * 0.8,  w_base, 0.0)
        m_l = pt(r_mid, -w_mid, 0.0)
        m_r = pt(r_mid,  w_mid, 0.0)
        c_f = pt(r_mid * 0.92, 0.0,  thick)
        c_b = pt(r_mid * 0.92, 0.0, -thick)
        tip = pt(tip_r, 0.0, 0.0)

        # Front facets (+Z outward)
        m.add_tri(b_l, m_l, c_f, UV_BLADE)
        m.add_tri(b_r, c_f, m_r, UV_TRIM if fuma else UV_BLADE)
        m.add_tri(m_l, tip, c_f, UV_BLADE)
        m.add_tri(c_f, tip, m_r, UV_TRIM if fuma else UV_BLADE)
        # Back facets (-Z outward)
        m.add_tri(b_l, c_b, m_l, UV_BLADE)
        m.add_tri(b_r, m_r, c_b, UV_BLADE)
        m.add_tri(m_l, c_b, tip, UV_BLADE)
        m.add_tri(c_b, m_r, tip, UV_BLADE)
    return m


def build_senbon() -> MeshBuilder:
    m = MeshBuilder("senbon")
    # Double-pointed throwing needle (normalized total length 0.32, readable >= 0.02 radius)
    m.add_diamond_loft([
        (0.340, 0.006, 0.006),
        (0.400, 0.020, 0.020),
        (0.600, 0.020, 0.020),
        (0.660, 0.006, 0.006),
    ], UV_BLADE)
    # Center ribbed grip collar
    m.add_oct_prism(0.460, 0.540, 0.026, 0.026, UV_GRIP, sides=6)
    return m


def build_anbu_tanto() -> MeshBuilder:
    m = MeshBuilder("anbu_tanto")
    # Short straight shinobi tanto blade with beveled spine (total length ~0.76)
    m.add_diamond_loft([
        (0.340, 0.056, 0.024),
        (0.740, 0.050, 0.022),
        (0.830, 0.028, 0.015),
        (0.880, 0.006, 0.006),
    ], UV_BLADE)
    # Rectangular minimalist tsuba (handguard)
    m.add_box(0.50, 0.330, 0.50, 0.150, 0.030, 0.084, UV_METAL)
    # Wrapped hilt + pommel cap
    m.add_oct_prism(0.140, 0.320, 0.040, 0.042, UV_GRIP, sides=6)
    m.add_box(0.50, 0.130, 0.50, 0.072, 0.028, 0.054, UV_METAL)
    return m


def build_kusanagi_sword() -> MeshBuilder:
    m = MeshBuilder("kusanagi_sword")
    # Long slender straight chokuto blade (total length 0.96, within [0.0, 1.0])
    m.add_diamond_loft([
        (0.280, 0.048, 0.024),
        (0.780, 0.042, 0.020),
        (0.920, 0.024, 0.014),
        (0.980, 0.006, 0.006),
    ], UV_BLADE)
    # Sleek collar (habaki)
    m.add_box(0.50, 0.280, 0.50, 0.110, 0.036, 0.058, UV_METAL)
    # Lacquered straight hilt (tsuka)
    m.add_oct_prism(0.050, 0.270, 0.040, 0.042, UV_GRIP, sides=6)
    # Gold pommel accent
    m.add_oct_prism(0.020, 0.050, 0.044, 0.042, UV_METAL, sides=6)
    return m


def build_kubikiribocho() -> MeshBuilder:
    m = MeshBuilder("kubikiribocho")
    # Massive cleaver blade with beveled edge (total length 0.98, strictly within [0.0, 1.0])
    m.add_box(0.52, 0.580, 0.50, 0.220, 0.580, 0.038, UV_BLADE)
    # Tapered cleaver tip
    m.add_diamond_loft([
        (0.870, 0.110, 0.022),
        (0.950, 0.050, 0.014),
        (0.990, 0.010, 0.008),
    ], UV_BLADE, cx=0.52, cz=0.50)
    # Beveled bright cutting edge strip along -X side
    m.add_box(0.40, 0.580, 0.50, 0.032, 0.560, 0.022, UV_TRIM)
    # Iconic cutout ring visual frame (dark accent collar framing the notch)
    m.add_box(0.54, 0.730, 0.50, 0.085, 0.085, 0.044, UV_METAL)
    # Heavy reinforced collar & long two-handed wrapped handle
    m.add_box(0.50, 0.280, 0.50, 0.130, 0.040, 0.062, UV_METAL)
    m.add_oct_prism(0.050, 0.260, 0.042, 0.044, UV_GRIP, sides=6)
    m.add_oct_prism(0.010, 0.050, 0.050, 0.044, UV_METAL, sides=6)
    return m


def build_samehada() -> MeshBuilder:
    m = MeshBuilder("samehada")
    # Broad organic-faceted sharkskin greatsword body (total length 0.98, strictly within [0.0, 1.0])
    m.add_diamond_loft([
        (0.270, 0.075, 0.042),
        (0.480, 0.132, 0.058),
        (0.760, 0.150, 0.062),
        (0.910, 0.105, 0.048),
        (0.990, 0.030, 0.024),
    ], UV_BLADE)
    # Protruding low-poly serrated shark-scale ridges along both flanks
    for sy in (0.39, 0.52, 0.65, 0.78, 0.89):
        for side in (-1.0, 1.0):
            m.add_box(0.50 + side * 0.145, sy, 0.50, 0.048, 0.058, 0.036, UV_METAL)
    # Bandage-wrapped handle + skull-like pommel cap
    m.add_oct_prism(0.080, 0.270, 0.044, 0.046, UV_GRIP, sides=6)
    m.add_faceted_sphere(0.50, 0.050, 0.50, 0.040, UV_METAL, stacks=4, slices=6)
    return m


def build_gunbai_uchiwa() -> MeshBuilder:
    m = MeshBuilder("gunbai_uchiwa")
    # Broad iconic war-fan gourd silhouette (total length ~0.95, strictly within [0.0, 1.0])
    m.add_box(0.50, 0.580, 0.50, 0.320, 0.240, 0.036, UV_BLADE)
    m.add_box(0.50, 0.810, 0.50, 0.420, 0.260, 0.036, UV_BLADE)
    # Crimson lacquered outer rim bars
    m.add_box(0.50, 0.955, 0.50, 0.420, 0.034, 0.046, UV_TRIM)
    m.add_box(0.29, 0.810, 0.50, 0.034, 0.260, 0.046, UV_TRIM)
    m.add_box(0.71, 0.810, 0.50, 0.034, 0.260, 0.046, UV_TRIM)
    m.add_box(0.34, 0.580, 0.50, 0.032, 0.240, 0.044, UV_TRIM)
    m.add_box(0.66, 0.580, 0.50, 0.032, 0.240, 0.044, UV_TRIM)
    # Long wooden shaft + pommel chain ring
    m.add_oct_prism(0.110, 0.460, 0.040, 0.042, UV_GRIP, sides=6)
    m.add_ring(0.50, 0.070, 0.50, 0.038, 0.012, UV_METAL, segs=8)
    return m


def build_bone_sword() -> MeshBuilder:
    m = MeshBuilder("bone_sword")
    # Jagged tapered bone blade (total length 0.92, strictly within [0.0, 1.0])
    m.add_diamond_loft([
        (0.280, 0.056, 0.030),
        (0.490, 0.062, 0.028),
        (0.720, 0.046, 0.022),
        (0.880, 0.024, 0.014),
        (0.960, 0.006, 0.006),
    ], UV_BLADE)
    # Twin knuckle-bone guard spurs
    m.add_box(0.50, 0.280, 0.50, 0.170, 0.040, 0.058, UV_TRIM)
    # Vertebral grip segments
    for gy in (0.11, 0.16, 0.21, 0.25):
        m.add_oct_prism(gy, gy + 0.042, 0.038, 0.044, UV_GRIP, sides=6)
    m.add_faceted_sphere(0.50, 0.080, 0.50, 0.040, UV_TRIM, stacks=4, slices=6)
    return m


def build_bomb(flash: bool = False) -> MeshBuilder:
    m = MeshBuilder("flash_bomb" if flash else "smoke_bomb")
    # Crisp faceted tactical orb
    m.add_faceted_sphere(0.50, 0.480, 0.50, 0.150, UV_BLADE, stacks=5, slices=8)
    # Equatorial tactical band
    m.add_oct_prism(0.450, 0.510, 0.158, 0.158, UV_GRIP, sides=8)
    # Top fuse neck + glowing fuse cap
    m.add_oct_prism(0.610, 0.670, 0.052, 0.042, UV_METAL, sides=6)
    m.add_box(0.50, 0.695, 0.50, 0.034, 0.055, 0.034, UV_TRIM)
    return m


# ---------------------------------------------------------------------------
# 3 CLEAN-ROOM 3D BLOCK MODEL JSONS
# ---------------------------------------------------------------------------
def write_block_models() -> None:
    BLOCK_DIR.mkdir(parents=True, exist_ok=True)

    # 1. bonsai_tree.json mapped to our 64x32 bonsaitree.png atlas
    # UV coordinates in Minecraft JSON are in [0..16] normalized space:
    #   Pot ceramic: [0..4, 0..8]
    #   Soil:        [4..8, 0..8]
    #   Bark:        [8..12, 0..8]
    #   Foliage:     [0..8, 8..16]
    #   Rim accent:  [8..12, 8..16]
    def cube(name, f, t, uv, rot=None):
        u0, v0, u1, v1 = uv
        faces = {
            side: {"uv": [u0, v0, u1, v1], "texture": "#0"}
            for side in ("north", "east", "south", "west", "up", "down")
        }
        el = {"name": name, "from": f, "to": t, "faces": faces}
        if rot:
            el["rotation"] = rot
        return el

    bonsai = {
        "texture_size": [64, 32],
        "textures": {
            "0": "shinobi:block/deco/bonsaitree",
            "particle": "shinobi:block/deco/bonsaitree",
        },
        "elements": [
            # Glazed ceramic pot base & body
            cube("pot_foot", [5.0, 0.0, 5.0], [11.0, 1.5, 11.0], (0, 0, 4, 8)),
            cube("pot_body", [4.0, 1.5, 4.0], [12.0, 5.5, 12.0], (0, 0, 4, 8)),
            cube("pot_rim",  [3.5, 5.5, 3.5], [12.5, 6.5, 12.5], (8, 8, 12, 16)),
            # Rich dark bonsai soil
            cube("soil",     [4.2, 5.8, 4.2], [11.8, 6.6, 11.8], (4, 0, 8, 8)),
            # Gnarled sculpted trunk & branches
            cube("trunk_lower", [7.0, 6.5, 7.0], [9.2, 10.0, 9.2], (8, 0, 12, 8),
                 {"angle": -22.5, "axis": "z", "origin": [8.0, 6.5, 8.0]}),
            cube("trunk_upper", [6.2, 9.5, 6.8], [8.2, 13.0, 8.8], (8, 0, 12, 8),
                 {"angle": 22.5, "axis": "z", "origin": [7.2, 9.5, 7.8]}),
            cube("branch_right", [8.0, 9.8, 7.2], [11.2, 11.2, 8.8], (8, 0, 12, 8)),
            cube("branch_left",  [4.8, 10.8, 7.2], [7.2, 12.0, 8.8], (8, 0, 12, 8)),
            # Layered cel-shaded pine foliage pads
            cube("canopy_top",   [5.0, 12.5, 5.2], [11.0, 15.2, 10.8], (0, 8, 8, 16)),
            cube("canopy_right", [9.2, 10.6, 5.8], [13.6, 12.8, 10.2], (0, 8, 8, 16)),
            cube("canopy_left",  [2.6, 11.2, 6.0], [6.8,  13.2, 10.0], (0, 8, 8, 16)),
        ],
        "display": {
            "gui": {"rotation": [28, 45, 0], "translation": [0, -1, 0], "scale": [0.72, 0.72, 0.72]},
            "ground": {"translation": [0, 2, 0], "scale": [0.45, 0.45, 0.45]},
            "fixed": {"scale": [0.6, 0.6, 0.6]},
        },
    }
    (BLOCK_DIR / "bonsai_tree.json").write_text(json.dumps(bonsai, indent=2) + "\n", encoding="utf-8")

    # 2. paper_bomb.json (clean procedural thin parchment seal slab)
    paper_bomb = {
        "render_type": "minecraft:translucent",
        "textures": {
            "0": "shinobi:block/weapons/paperbomb",
            "particle": "shinobi:block/weapons/paperbomb",
        },
        "elements": [
            {
                "name": "seal_tag",
                "from": [5.0, 0.4, 4.0],
                "to": [11.0, 0.8, 12.0],
                "faces": {
                    "north": {"uv": [5, 4, 11, 5], "texture": "#0"},
                    "east":  {"uv": [10, 4, 11, 12], "rotation": 90, "texture": "#0"},
                    "south": {"uv": [5, 11, 11, 12], "texture": "#0"},
                    "west":  {"uv": [5, 4, 6, 12], "rotation": 270, "texture": "#0"},
                    "up":    {"uv": [5, 4, 11, 12], "texture": "#0"},
                    "down":  {"uv": [5, 12, 11, 4], "texture": "#0"},
                },
            }
        ],
    }
    (BLOCK_DIR / "paper_bomb.json").write_text(json.dumps(paper_bomb, indent=2) + "\n", encoding="utf-8")

    # 3. paper_bomb_hidden.json
    paper_bomb_hidden = {
        "parent": "shinobi:block/paper_bomb",
        "render_type": "minecraft:translucent",
        "textures": {
            "0": "shinobi:block/weapons/paperbomb_trans",
            "particle": "shinobi:block/weapons/paperbomb",
        },
    }
    (BLOCK_DIR / "paper_bomb_hidden.json").write_text(json.dumps(paper_bomb_hidden, indent=2) + "\n", encoding="utf-8")


def main() -> None:
    builders = [
        build_kunai(explosive=False),
        build_kunai(explosive=True),
        build_hiraishin_kunai(),
        build_shuriken(fuma=False),
        build_shuriken(fuma=True),
        build_senbon(),
        build_anbu_tanto(),
        build_kusanagi_sword(),
        build_kubikiribocho(),
        build_samehada(),
        build_gunbai_uchiwa(),
        build_bone_sword(),
        build_bomb(flash=False),
        build_bomb(flash=True),
    ]
    for b in builders:
        b.write(WEAPON_DIR)
        print(f"Generated 3D weapon: {b.name}.obj + {b.name}.mtl ({len(b.faces)} faces)")

    write_block_models()
    print("Generated 3 clean-room 3D block JSON models (bonsai_tree, paper_bomb, paper_bomb_hidden).")


if __name__ == "__main__":
    main()
