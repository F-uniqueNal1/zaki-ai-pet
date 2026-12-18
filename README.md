# Zaki — Talking Pet

An original virtual-pet game for Android. Zaki is a curious little fennec fox who grows
from a baby into an adult as you feed, play with and talk to him.

- **Platform:** Android 8.0+ (`minSdk 26`), `targetSdk 36`
- **Stack:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Coroutines
- **Languages:** English (LTR) and Arabic (RTL), light and dark themes
- **AI:** free-tier conversational AI through a Cloudflare Worker (Phase 4) with a fully
  offline Classic Mode fallback. No provider keys ever ship in the app.
- **Audio:** on-device speech recognition and text-to-speech, playful SFX and haptics.
  No background music.
- **Working title:** Zaki · **Application ID:** `app.zaki.pet` (placeholder until release)

## Status

Phase 1 — foundation and release shell. The app currently contains the design system,
bilingual navigation shell, branded mascot, persisted language/theme/sound settings and
placeholder previews for the upcoming features. No AI, audio or gameplay is wired up yet.

## Requirements

- JDK 17
- Android SDK Platform 36 and Build-Tools 36
- An Android device or emulator running API 26+

Point Gradle at the SDK with `ANDROID_HOME` or `local.properties`:

```properties
sdk.dir=/home/you/android-sdk
```

## Commands

```bash
./gradlew ktlintCheck detekt lintDebug testDebugUnitTest assembleDebug
bash scripts/policy-scan.sh
```

Release gate:

```bash
./gradlew clean ktlintCheck detekt lintRelease testReleaseUnitTest bundleRelease
```

The release build is minified and resource-shrunk. Signing is read from a local,
git-ignored `keystore.properties`; without it, `bundleRelease` produces an unsigned bundle.

## Project layout

```
app/src/main/kotlin/app/zaki/pet/
  core/designsystem/   colours, typography, shapes, mascot, reusable UI
  core/i18n/           language model, per-app locale, greetings
  core/data/settings/  DataStore-backed user settings
  feature/app/         app shell, navigation, bottom bar, MainViewModel
  feature/home/        home screen
  feature/chat/        chat preview (AI arrives in Phase 4)
  feature/play/        mini-game preview
  feature/shop/        shop preview
  feature/settings/    language, theme, sound and about
server/                Cloudflare Worker (Phase 4)
store-listing/         Play Store copy and graphics (Phase 8)
scripts/               policy and verification scripts
```

## Secrets and privacy

- Never commit `keystore.properties`, `*.jks`, `.env`, `server/.dev.vars` or API keys.
- The Android app must not contain AI provider keys. They live only as Worker secrets.
- Voice audio stays on the device. Only typed or recognised text will be sent to the AI.
- Conversation history is excluded from cloud backup by `backup_rules.xml` and
  `data_extraction_rules.xml`.

## Fonts and licences

Baloo Bhaijaan 2 is bundled under the SIL Open Font License 1.1. The licence text is in
`licenses/OFL-BalooBhaijaan2.txt`.
