#!/usr/bin/env python3
"""
Clean-room procedural DSP synthesizer for Shinobi's 9 core gameplay sound effects.
Follows the pure-Python 44.1 kHz 16-bit PCM -> Ogg Vorbis (-q 4) architecture of
scripts/gen_boss_sounds.py with a crisp, punchy anime-shinobi sonic character.

Generates:
  - src/main/resources/assets/shinobi/sounds/abilities/leap.ogg
  - src/main/resources/assets/shinobi/sounds/abilities/leap2.ogg
  - src/main/resources/assets/shinobi/sounds/jutsu/seal_a.ogg
  - src/main/resources/assets/shinobi/sounds/jutsu/seal_b.ogg
  - src/main/resources/assets/shinobi/sounds/jutsu/seal_c.ogg
  - src/main/resources/assets/shinobi/sounds/jutsu/jutsu_cast.ogg
  - src/main/resources/assets/shinobi/sounds/weapons/kunai_thud.ogg
  - src/main/resources/assets/shinobi/sounds/weapons/needle_hit.ogg
  - src/main/resources/assets/shinobi/sounds/weapons/sizzle.ogg
"""

import io
import math
import random
import struct
import subprocess
import wave
from pathlib import Path

SAMPLE_RATE = 44100
OGGENC = "/usr/bin/oggenc"
REPO_ROOT = Path(__file__).resolve().parent.parent
SOUNDS_ROOT = REPO_ROOT / "src/main/resources/assets/shinobi/sounds"


def clamp(x: float, lo: float = -1.0, hi: float = 1.0) -> float:
    return lo if x < lo else (hi if x > hi else x)


def soft_clip(samples: list[float], drive: float = 1.25) -> list[float]:
    return [math.tanh(s * drive) for s in samples]


def normalize(samples: list[float], target_peak: float = 0.88) -> list[float]:
    peak = max((abs(s) for s in samples), default=0.0)
    if peak < 1e-6:
        return samples
    gain = target_peak / peak
    return [clamp(s * gain, -0.99, 0.99) for s in samples]


def apply_fades(samples: list[float], fade_in_s: float = 0.005, fade_out_s: float = 0.03) -> list[float]:
    n = len(samples)
    fi = min(n, max(1, int(fade_in_s * SAMPLE_RATE)))
    fo = min(n, max(1, int(fade_out_s * SAMPLE_RATE)))
    out = list(samples)
    for i in range(fi):
        out[i] *= i / fi
    for i in range(fo):
        out[n - 1 - i] *= i / fo
    return out


def biquad_bandpass(samples: list[float], center_hz: float, q: float = 2.0) -> list[float]:
    w0 = 2.0 * math.pi * max(40.0, min(center_hz, SAMPLE_RATE * 0.45)) / SAMPLE_RATE
    alpha = math.sin(w0) / (2.0 * max(0.25, q))
    b0 = alpha
    b1 = 0.0
    b2 = -alpha
    a0 = 1.0 + alpha
    a1 = -2.0 * math.cos(w0)
    a2 = 1.0 - alpha
    b0 /= a0
    b1 /= a0
    b2 /= a0
    a1 /= a0
    a2 /= a0
    x1 = x2 = y1 = y2 = 0.0
    out = []
    for x0 in samples:
        y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2, x1 = x1, x0
        y2, y1 = y1, y0
        out.append(y0)
    return out


def highpass_1pole(samples: list[float], cutoff_hz: float) -> list[float]:
    rc = 1.0 / (2.0 * math.pi * max(20.0, cutoff_hz))
    dt = 1.0 / SAMPLE_RATE
    a = rc / (rc + dt)
    out = []
    prev_x = 0.0
    prev_y = 0.0
    for x in samples:
        y = a * (prev_y + x - prev_x)
        prev_x = x
        prev_y = y
        out.append(y)
    return out


def encode_ogg(samples: list[float], out_path: Path, quality: str = "4") -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    pcm = bytearray()
    for s in samples:
        pcm.extend(struct.pack("<h", int(clamp(s, -1.0, 1.0) * 32767)))

    wav_buf = io.BytesIO()
    with wave.open(wav_buf, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(bytes(pcm))

    proc = subprocess.run(
        [OGGENC, "-Q", "-q", quality, "-o", str(out_path), "-"],
        input=wav_buf.getvalue(),
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        check=True,
    )
    _ = proc


# ---------------------------------------------------------------------------
# 1. LEAP / SHUNSHIN AIR-RIP WHOOSH (leap.ogg & leap2.ogg)
# ---------------------------------------------------------------------------
def synth_leap(seed: int, duration: float, peak_hz: float, base_pitch: float) -> list[float]:
    rng = random.Random(seed)
    n = int(SAMPLE_RATE * duration)
    raw_noise = [rng.uniform(-1.0, 1.0) for _ in range(n)]
    air_mid = biquad_bandpass(raw_noise, peak_hz, q=1.4)
    air_hi = biquad_bandpass(raw_noise, peak_hz * 2.2, q=2.2)

    out = []
    phase = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        u = t / duration
        # Crisp exponential air-rip envelope peaking rapidly at u~0.16
        env = math.pow(min(1.0, u / 0.14), 1.4) * math.exp(-3.4 * max(0.0, u - 0.12))
        # Subtle kinetic bass push at takeoff
        freq = base_pitch * math.exp(-4.5 * t) + 42.0
        phase += 2.0 * math.pi * freq / SAMPLE_RATE
        thump = math.sin(phase) * math.exp(-16.0 * t) * 0.55
        whoosh = (air_mid[i] * 1.4 + air_hi[i] * 0.75 * (1.0 - 0.5 * u)) * env
        out.append(whoosh + thump)
    return normalize(apply_fades(soft_clip(out, 1.3), 0.004, 0.045), 0.88)


# ---------------------------------------------------------------------------
# 2. HAND SEALS (seal_a.ogg, seal_b.ogg, seal_c.ogg)
#    Crisp wood/bone clack + subtle pentatonic chakra harmonic ring
# ---------------------------------------------------------------------------
def synth_hand_seal(seed: int, duration: float, wood_hz: float, chime_hz: float) -> list[float]:
    rng = random.Random(seed)
    n = int(SAMPLE_RATE * duration)
    burst = [rng.uniform(-1.0, 1.0) * math.exp(-75.0 * (i / SAMPLE_RATE)) for i in range(n)]
    clack = biquad_bandpass(burst, wood_hz, q=3.2)

    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        # Sharp percussive wood/palm slap transient
        body = (
            math.sin(2.0 * math.pi * wood_hz * t) * math.exp(-42.0 * t) * 0.65
            + math.sin(2.0 * math.pi * (wood_hz * 1.52) * t) * math.exp(-58.0 * t) * 0.35
        )
        # Subtle crystalline chakra resonance tail
        chakra = (
            math.sin(2.0 * math.pi * chime_hz * t) * math.exp(-15.0 * t) * 0.38
            + math.sin(2.0 * math.pi * (chime_hz * 2.0) * t) * math.exp(-22.0 * t) * 0.16
        )
        out.append(clack[i] * 1.6 + body + chakra)
    return normalize(apply_fades(soft_clip(out, 1.2), 0.002, 0.025), 0.86)


# ---------------------------------------------------------------------------
# 3. JUTSU CAST ACTIVATION (jutsu_cast.ogg)
#    Quick chakra gather -> punchy sub-bass surge + shimmering harmonic burst
# ---------------------------------------------------------------------------
def synth_jutsu_cast(seed: int = 404) -> list[float]:
    rng = random.Random(seed)
    duration = 0.95
    n = int(SAMPLE_RATE * duration)
    noise = [rng.uniform(-1.0, 1.0) for _ in range(n)]
    air = biquad_bandpass(noise, 1450.0, q=1.6)
    shimmer = biquad_bandpass(noise, 3800.0, q=2.8)

    out = []
    sub_phase = 0.0
    rise_phase = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        # 0.00..0.14s rapid chakra gather rise
        if t < 0.14:
            u = t / 0.14
            rise_f = 240.0 + 720.0 * (u * u)
            rise_phase += 2.0 * math.pi * rise_f / SAMPLE_RATE
            gather = (math.sin(rise_phase) * 0.35 + air[i] * 0.5) * u
            out.append(gather)
        else:
            tr = t - 0.14
            # Punchy chakra release sub-drop + harmonic fifth chord
            sub_f = 185.0 * math.exp(-5.2 * tr) + 46.0
            sub_phase += 2.0 * math.pi * sub_f / SAMPLE_RATE
            sub = math.sin(sub_phase) * math.exp(-4.2 * tr) * 0.85
            chord = (
                math.sin(2.0 * math.pi * 523.25 * tr) * 0.28
                + math.sin(2.0 * math.pi * 783.99 * tr) * 0.22
                + math.sin(2.0 * math.pi * 1046.5 * tr) * 0.14
            ) * math.exp(-4.8 * tr)
            whoosh = (air[i] * 0.85 + shimmer[i] * 0.55) * math.exp(-3.6 * tr)
            out.append(sub + chord + whoosh)
    return normalize(apply_fades(soft_clip(out, 1.35), 0.006, 0.07), 0.90)


# ---------------------------------------------------------------------------
# 4. KUNAI THUD (kunai_thud.ogg)
#    Solid wood/earth embed impact + crisp steel ring
# ---------------------------------------------------------------------------
def synth_kunai_thud(seed: int = 505) -> list[float]:
    rng = random.Random(seed)
    duration = 0.36
    n = int(SAMPLE_RATE * duration)
    burst = [rng.uniform(-1.0, 1.0) * math.exp(-55.0 * (i / SAMPLE_RATE)) for i in range(n)]
    wood_hit = biquad_bandpass(burst, 420.0, q=1.5)

    out = []
    phase = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        f_thud = 150.0 * math.exp(-24.0 * t) + 52.0
        phase += 2.0 * math.pi * f_thud / SAMPLE_RATE
        thud = math.sin(phase) * math.exp(-16.0 * t) * 0.90
        # Brief high steel blade vibration upon embedding
        ring = (
            math.sin(2.0 * math.pi * 2380.0 * t) * math.exp(-26.0 * t) * 0.26
            + math.sin(2.0 * math.pi * 3610.0 * t) * math.exp(-34.0 * t) * 0.15
        )
        out.append(thud + wood_hit[i] * 1.1 + ring)
    return normalize(apply_fades(soft_clip(out, 1.3), 0.002, 0.03), 0.88)


# ---------------------------------------------------------------------------
# 5. NEEDLE HIT (needle_hit.ogg)
#    Ultra-crisp metallic senbon dart impact tick
# ---------------------------------------------------------------------------
def synth_needle_hit(seed: int = 606) -> list[float]:
    rng = random.Random(seed)
    duration = 0.085
    n = int(SAMPLE_RATE * duration)
    burst = [rng.uniform(-1.0, 1.0) * math.exp(-130.0 * (i / SAMPLE_RATE)) for i in range(n)]
    snap = biquad_bandpass(burst, 4600.0, q=2.4)

    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        ping = (
            math.sin(2.0 * math.pi * 3850.0 * t) * math.exp(-48.0 * t) * 0.65
            + math.sin(2.0 * math.pi * 6120.0 * t) * math.exp(-62.0 * t) * 0.42
            + math.sin(2.0 * math.pi * 1450.0 * t) * math.exp(-85.0 * t) * 0.30
        )
        out.append(ping + snap[i] * 1.4)
    return normalize(apply_fades(soft_clip(out, 1.25), 0.001, 0.012), 0.86)


# ---------------------------------------------------------------------------
# 6. PAPER BOMB FUSE SIZZLE (sizzle.ogg)
#    Crackling burning paper-seal fuse with lively spark pops
# ---------------------------------------------------------------------------
def synth_sizzle(seed: int = 707) -> list[float]:
    rng = random.Random(seed)
    duration = 2.60
    n = int(SAMPLE_RATE * duration)
    white = [rng.uniform(-1.0, 1.0) for _ in range(n)]
    hiss = highpass_1pole(white, 3400.0)
    mid_burn = biquad_bandpass(white, 1950.0, q=1.2)

    # Generate random sharp fuse spark crackles
    sparks = [0.0] * n
    for _ in range(95):
        pos = rng.randint(200, n - 400)
        amp = rng.uniform(0.35, 1.0)
        decay = rng.uniform(220.0, 520.0)
        f_pop = rng.uniform(2600.0, 6800.0)
        for k in range(min(300, n - pos)):
            tk = k / SAMPLE_RATE
            sparks[pos + k] += amp * math.sin(2.0 * math.pi * f_pop * tk) * math.exp(-decay * tk)

    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        u = t / duration
        # Rising intensity toward detonation
        mod = 0.72 + 0.28 * math.sin(2.0 * math.pi * 9.5 * t + 0.7 * math.sin(2.0 * math.pi * 2.3 * t))
        crescendo = 0.65 + 0.45 * u
        sample = (hiss[i] * 0.58 + mid_burn[i] * 0.32) * mod * crescendo + sparks[i] * 0.65
        out.append(sample)
    return normalize(apply_fades(soft_clip(out, 1.2), 0.02, 0.06), 0.85)


def main() -> None:
    jobs = [
        ("abilities/leap.ogg",     synth_leap(101, 0.75, 1150.0, 195.0)),
        ("abilities/leap2.ogg",    synth_leap(102, 0.72, 1380.0, 225.0)),
        ("jutsu/seal_a.ogg",       synth_hand_seal(201, 0.20, 780.0,  1174.66)),  # D6
        ("jutsu/seal_b.ogg",       synth_hand_seal(202, 0.21, 880.0,  1318.51)),  # E6
        ("jutsu/seal_c.ogg",       synth_hand_seal(203, 0.22, 990.0,  1567.98)),  # G6
        ("jutsu/jutsu_cast.ogg",   synth_jutsu_cast(404)),
        ("weapons/kunai_thud.ogg", synth_kunai_thud(505)),
        ("weapons/needle_hit.ogg", synth_needle_hit(606)),
        ("weapons/sizzle.ogg",     synth_sizzle(707)),
    ]
    for rel_path, samples in jobs:
        out_path = SOUNDS_ROOT / rel_path
        encode_ogg(samples, out_path)
        size_kb = out_path.stat().st_size / 1024.0
        print(f"Synthesized OGG: {rel_path} ({len(samples)/SAMPLE_RATE:.2f}s, {size_kb:.1f} KB)")


if __name__ == "__main__":
    main()
