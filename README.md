# EarTrainer

Android-тренажёр музыкального слуха. Работает полностью **офлайн**, без аккаунтов и бэкенда.
*An offline ear-training app for Android. No accounts, no backend.*

## Возможности / Features
- **Блок «Интервалы»**: 18 уровней, 520 вопросов, мелодическое и гармоническое звучание.
- Строгая бинарная оценка, звёзды по порогам точности, рекорд серии.
- Матрица ошибок и топ путаниц после упражнения.
- Живой звук фортепиано на **FluidSynth + SoundFont (SF3)** с авто‑откатом на встроенный синтезатор.
- Интерфейс: русский / английский.
- *Intervals training (18 levels), binary scoring with stars, mistake matrix, real piano sound via FluidSynth + SoundFont, ru/en UI, fully offline.*

## Стек / Tech stack
Kotlin · Jetpack Compose + Material 3 · Room (SQLite) · Navigation · FluidSynth (LGPL) + SoundFont SF3 (AAudio/Oboe).

## Скриншоты / Screenshots
<!-- Добавьте 2–3 снимка, например: levels / exercise / results -->

## Сборка и запуск / Build
Предпосылки:
- Android Studio (или Android SDK), **JDK 17+**
- **Android NDK 27.0.12077973** и **CMake 3.22.1** (ставятся через SDK Manager)

Команды:
```bash
./gradlew :app:assembleDebug   # отладочный APK
./gradlew :app:installDebug    # установить на подключённое устройство
```

> При первой сборке задача `fetchSoundfont` скачивает GM‑SoundFont
> (`FluidR3Mono_GM.sf3`, ~23 МБ) в `app/src/main/assets/` — бинарник **не хранится в git**.
> Дальше приложение работает офлайн. Звук проверяйте **на реальном устройстве**
> (в эмуляторе аудиовывод ненадёжен).

## Как устроен звук / How sound works
Основной бэкенд — FluidSynth (SoundFont GM) через тонкую JNI-обёртку, вывод AAudio/Oboe.
Если нативные библиотеки или SoundFont недоступны, плеер автоматически переключается на
собственный Kotlin-синтезатор. UI всегда обращается только к фасаду `NotePlayer`.

## Лицензии / Licenses
- **Код этого приложения** — MIT (см. [`LICENSE`](LICENSE)). © 2026 Igor Leonov.
- **Сторонние компоненты** остаются под своими лицензиями: FluidSynth — LGPL‑2.1, SoundFont —
  см. [`NOTICE.md`](NOTICE.md).

## Дорожная карта / Roadmap
- ✅ Интервалы
- ⬜ Аккорды
- ⬜ Мелодические фразы
