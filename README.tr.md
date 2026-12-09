# Shinobi

![Shinobi Banner](docs/banner.png)

[![Build](https://github.com/Hamza-Zengin/Shinobi/actions/workflows/gradle.yml/badge.svg)](https://github.com/Hamza-Zengin/Shinobi/actions/workflows/gradle.yml) [![License: MIT](https://img.shields.io/github/license/Hamza-Zengin/Shinobi)](LICENSE) [![Release](https://img.shields.io/github/v/release/Hamza-Zengin/Shinobi?include_prereleases)](https://github.com/Hamza-Zengin/Shinobi/releases) ![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-62b47a) ![NeoForge](https://img.shields.io/badge/NeoForge-26.3.0.83%2B-orange) ![Java 25](https://img.shields.io/badge/Java-25-blue)

[English README](README.md) | [Değişiklik Günlüğü](CHANGELOG.md) | [Oynanış Rehberi](docs/guide/README.md) | [Jutsu Dengesi](docs/JUTSU_BALANCE.md)

**Shinobi**, Minecraft **26.3 NeoForge** için sıfırdan temiz oda (clean-room) olarak geliştirilmiş; veri odaklı jutsular, ninja klan soy hatları, 3B shinobi silahları, taktik zırhlar, özel köyler/anıtlar, görevler ve çakra ilerlemesi sunan bağımsız bir moddur.

## Öne Çıkan Özellikler

- **47 Veri Odaklı Jutsu** — El mührü kombinasyonları, çakra ve dayanıklılık mekanikleri, element yatkınlıkları ve JSON tabanlı denge tanımları (`data/shinobi/jutsus/`).
- **7 Ninja Klanı** — Uchiha, Hyūga, Uzumaki, Senju, Nara, Kaguya ve Gezgin Shinobi.
- **3B Silahlar ve Taktik Ekipman** — Kunai, Shuriken, Fūma Shuriken, Hiraishin Kunai, Patlayıcı Kunai, Samehada, Kusanagi, Kubikiribōchō, Gunbai Uchiwa, ANBU Tantō, alın koruyucular ve taktik zırhlar.
- **Dünya Üretimi ve Görevler** — 5 gizli köy, 5 ikonik anıt, kaçak shinobi ve boss karşılaşmaları, rütbe tabanlı görev sistemi.
- **Harici Mod Bağımlılığı Yok** — Java 25 ve NeoForge 26.3 üzerinde doğrudan çalışır.

## Gereksinimler

- **Minecraft:** `26.3`
- **Mod Yükleyici:** NeoForge `26.3.0.83+`
- **Java:** Java `25`

## Kurulum

1. Minecraft 26.3 için [NeoForge](https://neoforged.net/) kurun.
2. [Releases](https://github.com/Hamza-Zengin/shinobi/releases) sayfasından `shinobi-1.0.0.jar` dosyasını indirin.
3. JAR dosyasını `.minecraft/mods/` klasörüne koyun ve oyunu başlatın.

## Kaynaktan Derleme

```bash
./gradlew clean build test runGameTestServer --no-daemon
```

Oynanabilir JAR dosyası `build/libs/shinobi-<sürüm>.jar` altında üretilir.

## Katkıda Bulunma

[CONTRIBUTING.md](CONTRIBUTING.md), [Davranış Kuralları](CODE_OF_CONDUCT.md) ve [Güvenlik Politikası](SECURITY.md) dosyalarına bakın. Hataları [Issues](https://github.com/Hamza-Zengin/Shinobi/issues/new/choose) üzerinden bildirin.

## Lisans

[MIT Lisansı](LICENSE) ile lisanslanmıştır — Copyright (c) 2026 Hamza Zengin.

> **Bağımsızlık ve Fikri Mülkiyet Bildirimi:** Naruto, tüm Naruto karakterleri, isimleri, jutsu terminolojisi, klanları ve ilgili fikri mülkiyet hakları Masashi Kishimoto, Shueisha ve Studio Pierrot'ya aittir. Bu hayran yapımı Minecraft modu, orijinal telif hakkı sahipleri, Mojang Studios veya Microsoft ile bağlantılı değildir ve onlar tarafından onaylanmamış veya desteklenmemiştir.
