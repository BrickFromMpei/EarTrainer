# NOTICE — сторонние компоненты звука

## FluidSynth (нативные библиотеки)
- Что: `app/src/main/jniLibs/*/libfluidsynth.so` (+ зависимости `liboboe.so`, `libsndfile.so`,
  `libvorbis*.so`, `libogg.so`, `libopus.so`, `libFLAC.so`, `libfluidsynth-assetloader.so`) и заголовки `app/src/main/cpp/include_fluidsynth/`.
- Версия: FluidSynth 2.6.4 (официальные Android-артефакты релиза, `fluidsynth-v2.6.4-android24.zip`).
- Источник: https://github.com/FluidSynth/fluidsynth/releases/tag/v2.6.4
- Лицензия: GNU LGPL 2.1. Используется как разделяемая библиотека (.so), динамически линкуется с
  `libfluidwrapper.so`. Условия LGPL соблюдаются: библиотека остаётся заменяемой/перелинковуемой,
  текст лицензии прилагается. Полный текст: https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html

## SoundFont FluidR3Mono_GM.sf3 (GM-набор, SF3)
- Что: `app/src/main/assets/FluidR3Mono_GM.sf3` (General MIDI, ~22.6 МБ).
- Источник: репозиторий MuseScore, ветка v4.3.2, `share/sound/FluidR3Mono_GM.sf3`.
- Основа: Fluid R3 (Frank Wen) на базе public-domain/Copyright-Free soundfont; Mono-упаковка
  распространяется вместе с MuseScore. Перед публичной дистрибуцией перепроверьте условия лицензии
  конкретной поставки (проект распространяется под GPL v3 и предназначен для личного использования).

## Собственный код
- `SynthEngine.kt` / `SynthNotePlayer.kt` (резервный синтез) — собственный код проекта (MIT).
- `fluid_wrapper.cpp` — тонкая JNI-обёртка над публичным API FluidSynth (MIT).
- Код приложения лицензируется под MIT (см. `LICENSE`); FluidSynth и SoundFont сохраняют свои лицензии.

## Редистрибуция
- SoundFont в git не хранится: файл `app/src/main/assets/FluidR3Mono_GM.sf3` подтягивается задачей
  `fetchSoundfont` из MuseScore (см. ссылку выше) при первой сборке. Перед публичной дистрибуцией
  APK проверьте условия лицензии конкретной поставки SoundFont.
- FluidSynth поставляется как заменяемые `.so` (условие LGPL‑2.1 о динамической линковке соблюдено).
