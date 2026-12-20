# Zaki — Talking Pet

An original virtual-pet game for Android. Zaki is a curious little fennec fox who grows
from a baby into an adult as you feed, play with and talk to him.

- **Platform:** Android 8.0+ (`minSdk 26`), `targetSdk 36`
- **Stack:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Coroutines
- **Languages:** English (LTR) and Arabic (RTL), light and dark themes
- **AI:** free-tier conversational AI through a Cloudflare Worker (Phase 4) with a fully
  offline Classic Mode fallback. No provider keys ever ship in the app.
- **Companion & rooms:** expressive 3D-perspective fennec fox mascot with real camera tilt,
  volumetric shading, a dynamic ground shadow, blinking eyes with touch/cursor gaze
  tracking, lip-sync during speech, and squash-and-stretch reactions to taps, tickles and
  petting. Four interactive 3D-depth rooms — Living Room, Kitchen (3D parabolic flying food,
  perspective-scaled crumbs and chewing when fed), Bathroom (3D soap bubbles, shower drops
  and splashes), and Bedroom (night lighting, moonlight and floating Zzz) — with perspective
  floors, parallax depth and matching feedback SFX and haptics.
- **Mini-game:** “Zaki 3D Treat Dash” — a 3-lane, 3D-perspective runner/catcher. Swipe to
  change lanes, jump low obstacles and duck high bars while perspective-scaled, 3D-shaded
  treats and coins rush toward Zaki; build combos and earn capped virtual tokens.
- **Audio:** on-device speech recognition and text-to-speech, playful SFX and haptics.
  No background music.
- **Stories & jokes:** Interactive Stories Mode and clean bilingual jokes that adapt to
  Zaki's growth stage and personality (Phase 3), with offline library fallback.
- **Tokens & shop:** Zero-Budget Token Shop for foods, outfits, and room themes. Tokens
  come from daily rewards, playing, and chatting. Token packs run in **Free Preview Mode
  ($0)** now; Google Play Billing is implemented behind the `ENABLE_PLAY_BILLING` flag.
- **App name:** Zaki · **Arabic name:** زكي · **Application ID:** `app.zaki.pet` · **Version:** `1.0.0` (versionCode `1`)
- **Release package:** signed APK/AAB (local `release/`), bilingual `store-listing/` copy, privacy policy, Data Safety/rating worksheet, asset guide, and [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md)

## Status

Phases 1–5 are complete. Phase 1 delivered the foundation, design system, and bilingual
shell. Phase 2 delivered the Room-backed pet simulation, needs, care actions, XP growth
(Baby → Kid → Teen → Adult), daily rewards, token economy, stage-gated shop catalog, math
parental gate for Shop and Settings, and the billing abstraction with Free Preview token
packs at $0. Phase 3 delivered the original Falling Treats drag-and-catch mini-game with
stage-scaled difficulty and capped token rewards, plus Interactive Stories Mode: "Tell a
Story" and "Tell a Joke" actions, a full-screen story player, expressive mascot
performances, and an offline bilingual library of 8 stories and 16 jokes behind a
`StoryProvider` interface. Phase 4 delivered the Cloudflare Worker AI backend in
`server/`: an OpenAI-compatible free-tier router (Gemini, Groq, OpenRouter) with automatic
provider fallback, remote registry overrides, family-safe stage/personality prompts,
English/Arabic input and output guardrails, chat and story/joke endpoints, per-client
rate limits, validation, and Vitest coverage (53 tests). Phase 5 wired the Android app to
that backend and delivered Smart Chat: text and on-device voice input/output,
pure-Kotlin pitch and formant DSP voice effects with direct-TTS fallback, first-run Smart
AI disclosure, parent-gated AI settings, daily-capped smart replies with silent Classic
Mode fallback, inline response reporting, chat token rewards, online AI stories/jokes
with offline fallback, and backup-excluded Room conversation history. The 1.0.0 update
upgrades Zaki to a touch-tilted 3D-perspective mascot and adds interactive 3D-depth Living
Room, Kitchen, Bathroom and Bedroom scenes with matching SFX and haptics, plus “Zaki 3D
Treat Dash”: a three-lane 3D runner/catcher with jump, duck, obstacles, coins, combos and
capped token rewards. It also adds a parent-gated Settings field for saving, resetting and
live-testing a custom HTTPS AI Worker URL without rebuilding (stored in DataStore and
preferred over `BuildConfig` at runtime).

The **Release & Store Readiness** package is also in place: version `1.0.0` signed release
APK/AAB artifacts generated locally under `release/` (git-ignored), complete English and
Arabic store listings, hosted-ready privacy policy HTML/Markdown, Data Safety/content
rating worksheet, asset/screenshot guide, and the step-by-step
[DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md). Start with
[store-listing/README.md](store-listing/README.md). Manual on-device QA, live Worker
deployment, the in-app privacy policy link, developer-visible AI reporting, and store
console declarations remain pre-submission checklist items (see
`store-listing/data-safety-and-rating.md` §6 and `DEPLOYMENT_GUIDE.md` §8). See
[docs/PLAN.md](docs/PLAN.md) for the full roadmap and verification tables.

## Requirements

- JDK 17
- Android SDK Platform 36 and Build-Tools 36
- An Android device or emulator running API 26+

Point Gradle at the SDK with `ANDROID_HOME` or `local.properties`:

```properties
sdk.dir=/home/you/android-sdk
```

## Commands

Android gate (also runs the Worker checks when `server/` is present):

```bash
./gradlew ktlintCheck detekt lintDebug testDebugUnitTest assembleDebug
cd server && npm run check
bash scripts/policy-scan.sh
# or run everything at once:
bash scripts/verify.sh
```

Worker local development (Node 22+):

```bash
cd server
npm ci
cp .dev.vars.example .dev.vars   # optional: add free-tier provider keys for live calls
npm run check
npm run deploy:dry-run           # bundle check without deploying
npm run dev
```

Deploy docs, endpoints, registry overrides, and secret setup are in
[server/README.md](server/README.md).

To connect the Android app to a deployed Worker, add
`zaki.aiWorkerBaseUrl=https://<your-worker>.workers.dev` to the git-ignored
`local.properties` (or set the `ZAKI_AI_WORKER_BASE_URL` environment variable before
building); only HTTPS URLs are accepted. Leave it unset and the app runs in Classic Mode
only, with no network calls.

Release gate (signed release APK and AAB when `keystore.properties` exists):

```bash
./gradlew clean ktlintCheck detekt lintRelease testReleaseUnitTest assembleRelease bundleRelease
```

The release build is minified and resource-shrunk. Signing is read from a local,
git-ignored `keystore.properties` and `zaki-release.jks`; without them, release outputs
are unsigned. Copy artifacts into the git-ignored `release/` folder as described in
[DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) §1 and §4.

## Project layout

```
app/src/main/kotlin/app/zaki/pet/
  core/designsystem/   colours, typography, shapes, mascot, reusable UI
  core/feedback/       settings-aware on-device SFX tone player and haptics
  core/i18n/           language model, per-app locale, greetings
  core/data/settings/  DataStore-backed user settings
  feature/ai/          Worker HTTP gateway, AI policy, disclosure/settings dialogs
  feature/app/         app shell, navigation, bottom bar, MainViewModel
  feature/game/        pet simulation, shop catalog, token economy, billing gateway
  feature/home/        live home screen with Zaki's needs, care actions, story time
  feature/parental/    math parental gate
  feature/chat/        Smart Chat (Room history, voice STT/TTS, DSP effects, Classic Mode)
  feature/play/        Zaki 3D Treat Dash mini-game (3D lane-runner engine + Compose screen)
  feature/stories/     Interactive Stories & jokes (domain, offline/online providers, player)
  feature/shop/        Zero-Budget Token Shop
  feature/settings/    language, theme, sound, personality and about
server/                Cloudflare Worker AI backend (Hono, Zod, Vitest, Wrangler; Phase 4)
store-listing/         EN/AR store copy, privacy policy (MD + HTML), Data Safety & asset guide
scripts/               policy and verification scripts
DEPLOYMENT_GUIDE.md    signing, phone install, Worker deploy, policy hosting, store uploads
```

## Secrets and privacy

- Never commit `keystore.properties`, `zaki-release.jks`, `*.jks`, `.env`, `server/.dev.vars` or API keys. Release artifacts under `release/` and R8 mapping files are also git-ignored.
- The Android app must not contain AI provider keys. They live only as Worker secrets.
- Voice audio stays on the device. Only typed or recognised text is sent to the AI.
- Conversation history is excluded from cloud backup by `backup_rules.xml` and
  `data_extraction_rules.xml`.
- Privacy policy (EN/AR) is in `store-listing/privacy-policy-*.html` and
  `store-listing/privacy-policy-*.md`; host the HTML over HTTPS before store submission.
- Billing is disabled in 1.0.0 (`ENABLE_PLAY_BILLING = false`, preview packs at $0). The
  bundled Play Billing library adds `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING`
  to the merged release manifest; see `store-listing/data-safety-and-rating.md` §3 for the
  permission and Data Safety details. `release/` is git-ignored and is regenerated by the
  release gate.

## Fonts and licences

Baloo Bhaijaan 2 is bundled under the SIL Open Font License 1.1. The licence text is in
`licenses/OFL-BalooBhaijaan2.txt`.
