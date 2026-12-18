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
- **Stories & jokes:** Interactive Stories Mode and clean bilingual jokes that adapt to
  Zaki's growth stage and personality (Phase 3), with offline library fallback.
- **Tokens & shop:** Zero-Budget Token Shop for foods, outfits, and room themes. Tokens
  come from daily rewards, playing, and chatting. Token packs run in **Free Preview Mode
  ($0)** now; Google Play Billing is implemented behind the `ENABLE_PLAY_BILLING` flag.
- **Working title:** Zaki · **Application ID:** `app.zaki.pet` (placeholder until release)

## Status

Phases 1, 2, and 3 are complete. Phase 1 delivered the foundation, design system, and
bilingual shell. Phase 2 delivered the Room-backed pet simulation, needs, care actions,
XP growth (Baby → Kid → Teen → Adult), daily rewards, token economy, stage-gated shop
catalog, math parental gate for Shop and Settings, and the billing abstraction with Free
Preview token packs at $0. Phase 3 delivered the Falling Treats drag-and-catch mini-game
with stage-scaled difficulty and capped token rewards, plus Interactive Stories Mode:
"Tell a Story" and "Tell a Joke" actions, a full-screen story player with page progress,
replay, next story/joke, stage badge, expressive mascot performances, and an offline
bilingual library of 8 stories and 16 jokes behind a `StoryProvider` interface. Phase 3
passes ktlint, detekt, lint (0 errors), 100 unit tests, assembleDebug, and the policy
scan; on-device manual QA is pending hardware. Next is Phase 4: the Cloudflare Worker AI
backend. See [docs/PLAN.md](docs/PLAN.md) for the full roadmap.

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
  core/feedback/       settings-aware on-device SFX tone player and haptics
  core/i18n/           language model, per-app locale, greetings
  core/data/settings/  DataStore-backed user settings
  feature/app/         app shell, navigation, bottom bar, MainViewModel
  feature/game/        pet simulation, shop catalog, token economy, billing gateway
  feature/home/        live home screen with Zaki's needs, care actions, story time
  feature/parental/    math parental gate
  feature/chat/        chat preview (AI arrives in Phase 4)
  feature/play/        Falling Treats mini-game (domain engine + Compose screen)
  feature/stories/     Interactive Stories & jokes (domain, offline provider, player)
  feature/shop/        Zero-Budget Token Shop
  feature/settings/    language, theme, sound, personality and about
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
