# Zaki — Talking Pet

An original virtual-pet game for Android. Zaki is a curious little fennec fox who grows
from a baby into an adult as you feed, play with and talk to him.

- **Platform:** Android 8.0+ (`minSdk 26`), `targetSdk 36`
- **Stack:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Coroutines
- **Languages:** English (LTR) and Arabic (RTL), light and dark themes
- **AI:** free-tier conversational AI through a Cloudflare Worker with a fully offline
  Classic Mode fallback. No provider keys ever ship in the app.
- **Mascot & companion:** expressive 3D-perspective fennec fox with real camera tilt,
  volumetric shading, a dynamic ground shadow, blinking eyes with touch/cursor gaze
  tracking, lip-sync during speech, and squash-and-stretch reactions. Multi-zone
  interactions include a head tap that spins dizzy stars, belly rubs and tickles that
  trigger giggles, a foot poke that makes Zaki jump, ear twitches, and a playful swing
  when you drag or swipe across him. A Tiny Pet Companion sits beside Zaki, reacts when
  tapped, and evolves with his growth stage.
- **Interactive 3D rooms:** four perspective rooms with day/night variants, parallax
  depth and matching feedback SFX and haptics. Living Room has a playable basketball hoop
  and drum kit; Kitchen launches food on a 3D parabolic arc into Zaki's mouth with
  chewing and gravity-fed crumbs; Bathroom has 3D soap bubbles, shower drops and splashes;
  Bedroom has a night-lamp toggle, moonlight, floating Zzz, snoring and energy recovery.
- **Mini-game:** “Zaki 3D Treat Dash” — a 3-lane, 3D-perspective runner/catcher. Swipe to
  change lanes, jump low obstacles and duck high bars while perspective-scaled, 3D-shaded
  treats and coins rush toward Zaki; build combos and earn capped virtual tokens.
- **Daily rewards & challenges:** a daily Spin-the-Wheel plus a 7-day login streak, and
  AI/offline Riddles & Trivia challenges that award virtual tokens.
- **Photo Booth & trophies:** take a framed photo with Zaki using the device camera, then
  share it through the native Android share sheet. Achievement Trophies celebrate care,
  growth, mini-game, riddle, spin, photo and room-toy milestones.
- **Market:** categorized Food, Outfits, Room Themes and Free-Preview Token Packs, with a
  daily special deal, live 3D try-on preview, and a math parental gate.
- **Audio:** on-device speech recognition and text-to-speech, playful SFX and haptics.
  No background music.
- **Stories, jokes & chat:** Interactive Stories Mode, clean bilingual jokes, Smart Chat,
  and a Funny/Serious personality toggle, all adapting to Zaki's growth stage with silent
  offline fallback. Worker guardrails include strict anti-bullying, self-harm, sexual,
  violence, substance, profanity, jailbreak and PII filters.
- **Privacy & families:** first-run Smart AI disclosure, in-app Privacy Policy screen,
  parent-gated AI/shop controls, local-only AI report flags, and camera photos that stay
  on the device unless the user chooses to share them.
- **App name:** Zaki · **Arabic name:** زكي · **Application ID:** `app.zaki.pet` · **Version:** `1.0.0` (versionCode `1`)
- **Release package:** signed APK/AAB (local `release/`), bilingual `store-listing/` copy, privacy policy, Data Safety/rating worksheet, asset guide, and [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md)

## Status

Phases 1–5 are complete. Phase 1 delivered the foundation, design system, and bilingual
shell. Phase 2 delivered the Room-backed pet simulation, needs, care actions, XP growth
(Baby → Kid → Teen → Adult), daily rewards, token economy, stage-gated shop catalog, math
parental gate for Shop and Settings, and the billing abstraction with Free Preview token
packs at $0. Phase 3 delivered “Zaki 3D Treat Dash” with stage-scaled difficulty and capped
token rewards, plus Interactive Stories Mode with a full-screen story player and an offline
bilingual library of stories and jokes behind a `StoryProvider` interface. Phase 4
delivered the Cloudflare Worker AI backend in `server/`: an OpenAI-compatible free-tier
router (Gemini, Groq, OpenRouter) with automatic provider fallback, remote registry
overrides, family-safe stage/personality prompts, English/Arabic input and output
guardrails, chat and story/joke endpoints, per-client rate limits, validation, and Vitest
coverage. Phase 5 wired the Android app to that backend and delivered Smart Chat: text and
on-device voice input/output, pure-Kotlin pitch and formant DSP voice effects with
direct-TTS fallback, first-run Smart AI disclosure, parent-gated AI settings, daily-capped
smart replies with silent Classic Mode fallback, inline response reporting, chat token
rewards, online AI stories/jokes with offline fallback, and backup-excluded Room
conversation history.

The latest 1.0.0 update expands the game into a full interactive companion:

- **3D mascot & rooms:** touch-tilted 3D mascot with multi-zone reactions, a Tiny Pet
  Companion, and four interactive rooms with basketball, drums, food tossing, soap
  bubbles, shower splashes, a night lamp, snoring Zzz and energy recovery.
- **More to do:** daily Spin-the-Wheel, 7-day login streak, AI/offline Riddles & Trivia,
  Photo Booth with native sharing, and Achievement Trophies.
- **Market upgrade:** daily special discounts, a live 3D try-on preview, and categorized
  Free-Preview Token Packs alongside foods, outfits and room themes.
- **Safety & privacy:** in-app Privacy Policy screen, camera/photos disclosure, and
  expanded Worker anti-bullying guardrails for chat, stories, jokes, riddles and trivia.
- **Persistence:** Room database v2 with a tested migration for daily-spin and achievement
  state; existing saves keep their unlocks and progress.

The **Release & Store Readiness** package is also in place: version `1.0.0` signed release
APK/AAB artifacts generated locally under `release/` (git-ignored), complete English and
Arabic store listings, hosted-ready privacy policy HTML/Markdown, Data Safety/content
rating worksheet, asset/screenshot guide, and the step-by-step
[DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md). Start with
[store-listing/README.md](store-listing/README.md). Manual on-device QA, live Worker
deployment, a developer-visible AI report channel, a hosted privacy-policy URL, and store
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
only, with no network calls. A parent can also save or clear a custom HTTPS Worker URL at
runtime in Settings → Custom AI Worker URL.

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
  core/designsystem/   colours, typography, shapes, mascot, companion, room art, reusable UI
  core/feedback/       settings-aware on-device SFX tone player and haptics
  core/i18n/           language model, per-app locale, greetings
  core/data/settings/  DataStore-backed user settings
  feature/ai/          Worker HTTP gateway, AI policy, disclosure/settings dialogs
  feature/app/         app shell, navigation, bottom bar, MainViewModel
  feature/game/        pet simulation, shop catalog, token economy, spin/achievements, billing
  feature/home/        live home screen, interactive rooms, care actions, story time
  feature/parental/    math parental gate
  feature/chat/        Smart Chat (Room history, voice STT/TTS, DSP effects, Classic Mode)
  feature/play/        Zaki 3D Treat Dash mini-game (3D lane-runner engine + Compose screen)
  feature/stories/     Interactive Stories & jokes (domain, offline/online providers, player)
  feature/riddles/     AI/offline Riddles & Trivia challenges
  feature/spin/        Daily Spin-the-Wheel and 7-day streak screen
  feature/shop/        Market with daily special, 3D try-on and token packs
  feature/photo/       Photo Booth camera capture and native share
  feature/trophies/    Achievement Trophies shelf
  feature/privacy/     In-app Privacy Policy screen
  feature/settings/    language, theme, sound, personality, AI Worker URL and about
server/                Cloudflare Worker AI backend (Hono, Zod, Vitest, Wrangler)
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
- Photo Booth uses the camera only when opened and permission is granted. Captures and
  temporary share copies live in the app's private cache; they are not uploaded to the
  developer or AI service, and leave the device only through the Android share sheet when
  the user chooses an app.
- The app manifest declares `INTERNET` (optional Smart AI) and `CAMERA` (optional Photo
  Booth). No location, contacts, microphone, SMS, external-storage or advertising-ID
  permissions are requested. Bundled libraries add `ACCESS_NETWORK_STATE` and the inactive
  Play Billing permission to the merged manifest.
- Privacy policy (EN/AR) is in `store-listing/privacy-policy-*.html` and
  `store-listing/privacy-policy-*.md`; host the HTML over HTTPS before store submission.
  The app also includes a parent-gated Privacy Policy screen.
- Billing is disabled in 1.0.0 (`ENABLE_PLAY_BILLING = false`, preview packs at $0). The
  bundled Play Billing library adds `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING`
  to the merged release manifest; see `store-listing/data-safety-and-rating.md` §3 for the
  permission and Data Safety details. `release/` is git-ignored and is regenerated by the
  release gate.

## Verification

Automated gates in this environment:

- `./gradlew ktlintCheck detekt testDebugUnitTest --offline` — 246 unit tests across 45
  classes, 0 failures.
- `./gradlew lintDebug` / `lintRelease` — 0 errors.
- `cd server && npm run check` — strict TypeScript check plus 57 Vitest tests across 8
  files.
- `bash scripts/policy-scan.sh` — 0 errors, including EN/AR string and plural key parity.

Manual on-device QA (touch feel, camera, TTS/DSP, TalkBack, RTL/LTR, 200% font scale) and a
live Worker deployment with real provider keys remain unverified in this environment.

## Fonts and licences

Baloo Bhaijaan 2 is bundled under the SIL Open Font License 1.1. The licence text is in
`licenses/OFL-BalooBhaijaan2.txt`.
