# Jutsu Balance Report

> **Disclaimer:** This is a **purely numerical throughput and cost-efficiency report** computed directly from static jutsu JSON definitions. It does **not** measure multi-hit or damage-over-time (tick) damage, range, area of effect (AoE), crowd control, clan/rank unlock requirements, or perceived player balance.

## Configuration Reference

- **Starting Chakra (`STARTING_CHAKRA`):** `100.0` (`NarutoConfig.java` default)
- **Max Chakra Config (`MAX_CHAKRA_CONFIG`):** `1000.0` (`NarutoConfig.java` default)
- **Tick Rate:** `20` ticks/second

## Summary Statistics

- **Total Jutsus:** 48
- **Damaging Jutsus (`base_damage > 0`):** 33
- **Utility, Mobility & Mode Jutsus (`base_damage == 0`):** 15
- **Highest DPS:** `chidori` (4.33 DPS, 26.0 dmg / 6.00s)
- **Highest Base Damage:** `kirin` (50.0 dmg, 130.0 chakra)
- **Highest Chakra Cost:** `shinra_tensei` (160.0 chakra)
- **Jutsus Exceeding Starting Chakra (`>100`):** `amaterasu` (150.0 chakra), `armored_susanoo` (140.0 chakra), `kirin` (130.0 chakra), `shinra_tensei` (160.0 chakra)

## Damaging Jutsus (33)

Sorted by DPS (descending).

| Jutsu | Chakra Cost | Stamina Cost | Cooldown (ticks / s) | Base Damage | DPS | Damage / Chakra | Casts @ 100 Chakra |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| `chidori` | 35.0 | 0.0 | 120t (6.00s) | 26.0 | 4.33 | 0.74 | 2 |
| `amaterasu` | 150.0 | 50.0 | 180t (9.00s) | 38.0 | 4.22 | 0.25 | 0 (requires >100 max chakra) |
| `fireball` | 30.0 | 0.0 | 100t (5.00s) | 20.0 | 4.00 | 0.67 | 3 |
| `rasengan` | 40.0 | 0.0 | 160t (8.00s) | 22.0 | 2.75 | 0.55 | 2 |
| `earth_dragon_bullet` | 28.0 | 0.0 | 110t (5.50s) | 14.0 | 2.55 | 0.50 | 3 |
| `water_bullet` | 25.0 | 0.0 | 100t (5.00s) | 12.0 | 2.40 | 0.48 | 4 |
| `ash_pile_burning` | 36.0 | 0.0 | 180t (9.00s) | 20.0 | 2.22 | 0.56 | 2 |
| `stone_spikes` | 70.0 | 0.0 | 200t (10.00s) | 22.0 | 2.20 | 0.31 | 1 |
| `water_dragon` | 75.0 | 0.0 | 220t (11.00s) | 24.0 | 2.18 | 0.32 | 1 |
| `kirin` | 130.0 | 0.0 | 500t (25.00s) | 50.0 | 2.00 | 0.38 | 0 (requires >100 max chakra) |
| `chidori_stream` | 65.0 | 0.0 | 180t (9.00s) | 18.0 | 2.00 | 0.28 | 1 |
| `wind_breaker` | 20.0 | 0.0 | 80t (4.00s) | 8.0 | 2.00 | 0.40 | 5 |
| `hakke_kusho` | 22.0 | 0.0 | 120t (6.00s) | 11.0 | 1.83 | 0.50 | 4 |
| `hiraishin_level_two` | 70.0 | 10.0 | 200t (10.00s) | 18.0 | 1.80 | 0.26 | 1 |
| `phoenix_flower` | 26.0 | 0.0 | 100t (5.00s) | 7.5 | 1.50 | 0.29 | 3 |
| `adamantine_chains` | 70.0 | 0.0 | 220t (11.00s) | 16.0 | 1.45 | 0.23 | 1 |
| `water_encampment_wall` | 28.0 | 0.0 | 160t (8.00s) | 10.0 | 1.25 | 0.36 | 3 |
| `hakke_kaiten` | 30.0 | 0.0 | 200t (10.00s) | 12.0 | 1.20 | 0.40 | 3 |
| `vacuum_spheres` | 26.0 | 0.0 | 110t (5.50s) | 6.5 | 1.18 | 0.25 | 3 |
| `tsukuyomi` | 80.0 | 0.0 | 360t (18.00s) | 18.0 | 1.00 | 0.23 | 1 |
| `chakra_scalpel` | 26.0 | 0.0 | 180t (9.00s) | 9.0 | 1.00 | 0.35 | 3 |
| `armored_susanoo` | 140.0 | 0.0 | 500t (25.00s) | 24.0 | 0.96 | 0.17 | 0 (requires >100 max chakra) |
| `deep_forest_emergence` | 85.0 | 0.0 | 320t (16.00s) | 14.0 | 0.88 | 0.16 | 1 |
| `shadow_strangle` | 32.0 | 0.0 | 240t (12.00s) | 10.0 | 0.83 | 0.31 | 3 |
| `mystical_palm` | 18.0 | 0.0 | 80t (4.00s) | 3.0 | 0.75 | 0.17 | 5 |
| `shinra_tensei` | 160.0 | 0.0 | 600t (30.00s) | 22.0 | 0.73 | 0.14 | 0 (requires >100 max chakra) |
| `bone_dance` | 60.0 | 0.0 | 240t (12.00s) | 7.5 | 0.62 | 0.12 | 1 |
| `chakra_transfer` | 35.0 | 0.0 | 200t (10.00s) | 6.0 | 0.60 | 0.17 | 2 |
| `digital_shrapnel` | 26.0 | 0.0 | 160t (8.00s) | 4.5 | 0.56 | 0.17 | 3 |
| `summoning` | 40.0 | 0.0 | 400t (20.00s) | 6.0 | 0.30 | 0.15 | 2 |
| `rasenshuriken` | 100.0 | 0.0 | 400t (20.00s) | 5.5 | 0.28 | 0.06 | 1 |
| `wood_prison` | 28.0 | 0.0 | 280t (14.00s) | 3.5 | 0.25 | 0.12 | 3 |
| `shadow_possession` | 32.0 | 0.0 | 240t (12.00s) | 2.0 | 0.17 | 0.06 | 3 |

## Utility, Mobility & Mode Jutsus (15)

Sorted alphabetically by name.

| Jutsu | Chakra Cost | Stamina Cost | Cooldown (ticks / s) | Base Damage | DPS | Damage / Chakra | Casts @ 100 Chakra |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| `byakugan` | 8.0 | 0.0 | 40t (2.00s) | 0.0 | - | 0.00 | 12 |
| `byakugo_seal` | 65.0 | 0.0 | 100t (5.00s) | 0.0 | - | 0.00 | 1 |
| `chakra_charge` | 0.0 | 0.0 | 0t (0.00s) | 0.0 | - | - | - |
| `eight_gates` | 0.0 | 15.0 | 60t (3.00s) | 0.0 | - | - | - |
| `eight_gates_death` | 0.0 | 35.0 | 200t (10.00s) | 0.0 | - | - | - |
| `hiraishin` | 30.0 | 5.0 | 50t (2.50s) | 0.0 | - | 0.00 | 3 |
| `kawarimi` | 15.0 | 5.0 | 100t (5.00s) | 0.0 | - | 0.00 | 6 |
| `leap` | 0.0 | 10.0 | 0t (0.00s) | 0.0 | - | - | - |
| `mud_wall` | 25.0 | 0.0 | 160t (8.00s) | 0.0 | - | 0.00 | 4 |
| `rinnegan` | 25.0 | 0.0 | 0t (0.00s) | 0.0 | - | 0.00 | 4 |
| `sage_mode` | 0.0 | 0.0 | 200t (10.00s) | 0.0 | - | - | - |
| `shadow_clone` | 30.0 | 0.0 | 240t (12.00s) | 0.0 | - | 0.00 | 3 |
| `sharingan` | 8.0 | 0.0 | 40t (2.00s) | 0.0 | - | 0.00 | 12 |
| `susanoo_ribcage` | 60.0 | 0.0 | 100t (5.00s) | 0.0 | - | 0.00 | 1 |
| `water_walk` | 2.0 | 0.0 | 0t (0.00s) | 0.0 | - | 0.00 | 50 |

## Projectile Speed & Mastery Range Scaling

All offensive projectiles and ranged control/spread jutsus scale **travel speed** from `1.0x → 2.0x` (0 mastery = previous max mastery speed; max mastery = 2× that speed) while keeping **maximum range/distance** centrally scaled via `NinjaMasteryHelper.JutsuScalingProfile` over mastery `0 → 700` (with safe 0-mastery base defaults for NPCs, bosses, and clones):

- **`AGILE_PROJECTILE`:** Max Speed **+100% (`2.0x`)**, Max Range **+30%**
- **`HEAVY_PROJECTILE`:** Max Speed **+100% (`2.0x`)**, Max Range **+35%**
- **`ULTIMATE_JUTSU`:** Max Speed **+100% (`2.0x`)**, Max Range **+30%**
- **`CONTROL_SPREAD`:** Max Wave Speed **+100% (`2.0x`)**, Max Range **+40%**

| Jutsu | Profile | Base Speed (M0 = Prev Max) | Max Mastery Speed (M700 = 2x) | Base Range → Max Mastery Range |
| --- | --- | ---: | ---: | --- |
| `fireball` | `HEAVY_PROJECTILE` | `1.031 b/t` (20.6 b/s) | `2.063 b/t` (41.3 b/s) | `44.0 → 59.4 blocks` |
| `water_bullet` | `HEAVY_PROJECTILE` | `1.406 b/t` (28.1 b/s) | `2.813 b/t` (56.3 b/s) | `36.0 → 48.6 blocks` |
| `earth_dragon_bullet` | `HEAVY_PROJECTILE` | `1.594 b/t` (31.9 b/s) | `3.188 b/t` (63.8 b/s) | `42.0 → 56.7 blocks` |
| `phoenix_flower` | `AGILE_PROJECTILE` | `1.466 b/t` (29.3 b/s) | `2.933 b/t` (58.7 b/s) | `38.0 → 49.4 blocks` |
| `vacuum_spheres` | `AGILE_PROJECTILE` | `2.070 b/t` (41.4 b/s) | `4.140 b/t` (82.8 b/s) | `44.0 → 57.2 blocks` |
| `digital_shrapnel` | `AGILE_PROJECTILE` | `2.156 b/t` (43.1 b/s) | `4.313 b/t` (86.3 b/s) | `24.0 → 31.2 blocks` |
| `water_dragon` *(homing)* | `ULTIMATE_JUTSU` | `1.530 b/t` (30.6 b/s) | `3.060 b/t` (61.2 b/s) | `48.0 → 62.4 blocks` |
| `rasenshuriken` | `ULTIMATE_JUTSU` | `1.620 b/t` (32.4 b/s) | `3.240 b/t` (64.8 b/s) | `64.0 → 83.2 blocks` |
| `amaterasu` | `ULTIMATE_JUTSU` | Instant focal | - | `32.0 → 41.6 blocks` |
| `kirin` | `ULTIMATE_JUTSU` | Sky strike | - | `36.0 → 46.8 blocks` |
| `tsukuyomi` | `ULTIMATE_JUTSU` | Instant gaze | - | `20.0 → 26.0 blocks` |
| `wind_breaker` *(funnel)* | `CONTROL_SPREAD` | `1.620 b/t` (32.4 b/s) | `3.240 b/t` (64.8 b/s) | `16 → 22 blocks` |
| `shadow_possession` | `CONTROL_SPREAD` | Ground line | - | `20.0 → 28.0 blocks` |
| `shadow_strangle` | `CONTROL_SPREAD` | AoE bind | - | `8.0 → 11.2 blocks` |
| `hakke_kusho` | `CONTROL_SPREAD` | Instant wave | - | `22 → 31` *(Byakugan: `26 → 36`)* |
| `stone_spikes` | `CONTROL_SPREAD` | Ground erupt | - | `22.0 → 30.8 blocks` |
| `wood_prison` | `CONTROL_SPREAD` | Ground erupt | - | `20.0 → 28.0 blocks` |
| `deep_forest_emergence` | `CONTROL_SPREAD` | Forward wave | - | `12 → 17 blocks` |
| `adamantine_chains` | `CONTROL_SPREAD` | Seal field | - | `22.0 → 30.8 blocks` |
| `ash_pile_burning` | `CONTROL_SPREAD` | Ash cloud | - | `18.0 → 25.2 blocks` |

