# Zaki — Product & Delivery Plan

Zaki is an original virtual-pet game for Android (Kotlin + Jetpack Compose) starring a
fennec fox who grows from a Baby into an Adult as kids feed, play with, and talk to him.

This plan is the source of truth for scope. Two final features are now part of the
roadmap and are treated as release-blocking:

1. **Zero-Budget Token Economy & Shop** — a full Token Shop for foods, outfits, and room
   themes unlocked across the four growth stages, with tokens earned from the mini-game,
   daily login rewards, and chatting. Token packs ship in a **Free Preview / Debug Mode**
   at $0 today; Google Play Billing is implemented behind the `ENABLE_PLAY_BILLING`
   feature flag for when a Play developer account is opened.
2. **Interactive Stories Mode** — a "Tell a Story" button alongside jokes. Zaki narrates
   short, family-friendly stories in English and Arabic with expressive animations,
   adapting complexity to his growth stage and personality (Funny / Serious), backed by a
   built-in offline library and online AI-generated stories when available.

## Non-negotiables

- **Family-safe by default:** no ads, no third-party analytics SDKs, no background music,
  no provider API keys in the app, curated family-friendly copy in English and Arabic.
- **Parental math gate:** required before entering the Token Shop, before purchasing token
  packs, and before opening Settings (Google Play Families Policy).
- **Offline-first:** every core screen works with no network. AI is an enhancement with a
  silent Classic Mode fallback; no error pop-ups.
- **Zero budget now:** `ENABLE_PLAY_BILLING = false` in `BuildConfig`; `PreviewBillingGateway`
  simulates the full token-pack purchase flow at $0. Switching the flag to `true` binds
  `PlayBillingGateway` (Google Play `BillingClient`) with no UI changes.
- **Strict quality gates:** ktlint, detekt, Android lint (0 errors), unit tests, debug and
  release builds, policy scan, and manual EN LTR / AR RTL + light/dark QA when a device
  or emulator is available.

## Growth stages

| Stage | XP threshold | Shop unlocks | Zaki's stories & chat |
| --- | --- | --- | --- |
| Baby | 0 XP | Starter food, scarf, cozy room | Very short, simple words, gentle sounds |
| Kid | 120 XP | Crunchy cricket treat, explorer vest, oasis room | Short playful tales, simple questions |
| Teen | 350 XP | Fig feast, star cape, starlight den | Longer stories with a small twist |
| Adult | 800 XP | Golden pomegranate, royal robe, moon palace | Richer vocabulary and story arcs |

## Phases

### Phase 1 — Foundation, design system & bilingual shell ✅ Done

- Kotlin 2.2.20, AGP 8.13.2, Compose BOM 2025.12.01, Hilt 2.58, Room 2.7.2, DataStore.
- Warm sunny design system, original "Zaki" fennec mascot in Compose Canvas, adaptive
  icon, splash screen, light/dark themes, EN/AR resources with RTL support.
- Persisted language, theme, sound effects, and haptics settings; navigation shell.
- Verification scripts: `scripts/verify.sh`, `scripts/policy-scan.sh`.

### Phase 2 — Pet core, growth & Zero-Budget Token Shop ✅ Done

**Pet simulation**
- Room-backed single source of truth for Zaki's XP, needs (hunger, happiness, energy),
  token balance, owned items, equipped outfit/room, and daily-streak metadata.
- Time-based need decay projected on read, capped so offline time never punishes kids.
- Care actions (Feed, Play, Rest) with per-action rules, XP awards, and growth stage
  transitions. Stage- and outfit-aware mascot visuals plus a cozy room-themed hero card.
- Funny / Serious personality preference persisted in DataStore and editable in Settings.

**Zero-Budget Token Economy & Shop**
- Virtual tokens earned from daily login rewards (7-day cycle with streak reset) and
  daily-capped reward hooks for the mini-game and chatting (consumed by Phases 3 and 5).
- Token Shop catalog: foods, outfits, and room themes with stage unlock requirements and
  permanent unlock purchases. Owned foods can be chosen as Zaki's treat; owned outfits and
  rooms can be equipped.
- Token packs (40 / 120 / 300 tokens) with a full purchase flow:
  math parental gate → localized confirmation → billing gateway → token credit → feedback.
- `BillingGateway` abstraction with two implementations:
  - `PreviewBillingGateway` (active now): every pack costs **$0.00** and is clearly labelled
    "Free Preview Mode" in the shop.
  - `PlayBillingGateway`: real Google Play `BillingClient` flow (query product details,
    launch billing flow, consume purchase) compiled behind `ENABLE_PLAY_BILLING = false`.
- Math parental gate in front of Token Shop entry, each token-pack purchase, and Settings.
- Play Families Policy considerations: no real charges in preview mode, no dark patterns,
  no countdowns or loot boxes, plain-language copy in both languages.

**Verification gate**
- Unit tests for growth thresholds, need decay, care rules, daily rewards, token caps,
  shop catalog, parental-gate math, preview billing, and the game view model.
- `./gradlew ktlintCheck detekt lintDebug testDebugUnitTest assembleDebug` + policy scan.
- Manual UI QA on emulator/device (EN LTR, AR RTL, light/dark) recorded when available.

### Phase 3 — Play & Stories (Interactive Stories Mode + Zaki 3D Treat Dash) ✅ Done

**Zaki 3D Treat Dash mini-game (upgraded from Falling Treats)**
- 45-second, 3D-perspective lane-runner round rendered on Compose Canvas (no tilt or
  permissions). Zaki runs in one of three perspective lanes on a vanishing-point track
  with parallax sky and dunes; swipe left/right to change lanes, swipe up to jump low
  obstacles, swipe down to duck under high bars, or tap a lane to move there.
- Perspective-scaled, 3D-shaded treats, coins, low barriers and high bars rush from the
  horizon toward Zaki with depth sorting, ground shadows and near/far rendering layers.
  The player Zaki is assembled from the stage/outfit-aware mascot primitives with run,
  jump, duck, lane-lean and combo-aura animation; a pure `TreatDashEngine` drives the
  simulation independently of the legacy `FallingTreatsEngine`.
- Stage-scaled difficulty and unlocked treats: berries (+1 token, Baby), crunchy crickets
  (+2, Kid), figs (+2, Teen), and pomegranates (+3, Adult), with increasing approach
  speed, spawn rate, speed ramp, obstacle chance and stage-specific lives.
- Chained treat and coin catches build a combo whose multiplier rises every 5 catches;
  missed treats and obstacle hits reset the combo, and hitting an obstacle also costs a
  life. The round ends at time-up or when lives run out.
- Live HUD (score, combo, hearts/lives, round time bar), READY overlay with mascot,
  instructions and treat legend, and FINISHED overlay showing caught treats, best combo,
  the token reward and time-up/out-of-lives messaging.
- Round score is submitted through the existing daily-capped
  `GameRepository.earnTokens(TokenSource.MINI_GAME, amount)` hook; the result overlay
  reports granted, partially capped (daily cap), daily-cap reached, balance-limit, and
  zero-catch outcomes.
- Settings-aware SFX and haptics through `ZakiFeedback` (catch, miss, reward, obstacle
  hit, jump/duck/lane feedback); a round pauses while the story player is open.

**Interactive Stories Mode alongside Jokes**
- "Tell a Story" and "Tell a Joke" actions on Home and Play. The full-screen story player
  uses the room-stage mascot, a stage badge, narrator bubble, page dots and
  "Page X of Y" indicator, Replay, Next page / Next story, and Next joke controls.
- Expressive mascot performance animations (`CALM`, `BOUNCE`, `GIGGLE`, `CHEER`, `THINK`)
  mapped from each story page's cue, with outfit- and room-aware visuals and stage-based
  mascot appearance.
- Built-in offline library: 8 original family-friendly stories (3 pages for Baby/Kid,
  4 pages for Teen/Adult) and 16 jokes in English and Arabic, tagged by growth stage and
  Funny/Serious personality with tiered selection and unseen-content cycling.
- `StoryProvider` domain interface (`OfflineStoryProvider` bound through Hilt) with
  `BuiltIn` / `Generated` content models, so Phase 4/5 AI stories and jokes can plug in
  with silent offline fallback.
- Unit tests cover story/joke library coverage, selection rules and cycle reset, the
  stories view model, Zaki 3D Treat Dash config/engine/scoring/finishes, feedback gating,
  and mini-game reward mapping. The original Falling Treats engine and tests remain for
  compatibility.

### Phase 4 — AI backend (Cloudflare Worker) ✅ Done

- Strict TypeScript Cloudflare Worker under `server/` (Hono, Zod, Vitest, Wrangler) with
  endpoints `GET /health`, `GET /v1/registry`, `POST /v1/chat`, and `POST /v1/story`
  (`kind: "STORY" | "JOKE"`).
- OpenAI-compatible free-tier routing defaults: Google Gemini (`gemini-2.5-flash`,
  priority 10), Groq (`llama-3.3-70b-versatile`, priority 20), and OpenRouter
  (`openrouter/free`, priority 30), each with timeout and per-request abort.
- Automatic provider fallback on missing/disabled provider, timeout, network or HTTP error,
  malformed/empty completion, and output that fails safety or format validation. If every
  provider fails, the Worker returns `503 AI_UNAVAILABLE` (silent Classic Mode fallback).
- Remote provider registry overrides via `PROVIDER_REGISTRY_JSON` (priority, model,
  enabled, jsonMode) validated with Zod; `GET /v1/registry` exposes a secret-free snapshot.
- Family-safe Zaki system prompts for chat, stories, and jokes adapted to growth stage
  (Baby → Adult), Funny/Serious personality, and English/Arabic, with strict JSON output
  requirements and stage-based story page bounds and cue normalization.
- Input and output guardrails for self-harm, sexual content, violence, substances,
  profanity, jailbreak/prompt injection, and PII/contact sharing in English and normalized
  Arabic; localized safe replies run locally without calling a provider.
- Per-client in-memory fixed-window rate limits (minute and UTC day) shared across AI
  routes, with `429 RATE_LIMITED`, `Retry-After`, and `X-RateLimit-*` headers.
- Request validation (strict schemas, 8 KB body limit, clamped env tuning), metadata-only
  failure logs with request IDs, security headers, and no provider keys in the Android app.
- Deployment docs (`server/README.md`), `.dev.vars.example`, Wrangler dry-run, and Vitest
  unit coverage for routing/fallback, validation, guardrails, story/joke parsing, registry
  overrides, and rate limiting.

### Phase 5 — Smart Chat, voice & audio ✅ Done

**Smart Chat**
- Chat screen with text input, on-device speech recognition (system `RecognizerIntent`; no
  `RECORD_AUDIO` permission), spoken replies via on-device TTS, and a stage/room/outfit-aware
  mascot stage.
- Pure-Kotlin `VoiceEffectProcessor` (overlapping Hann-windowed pitch grains plus a peaking
  formant biquad) and `WavPcm16Codec` feed an `AudioTrack` playback path in
  `DeviceZakiVoicePlayer`, with automatic direct-TTS fallback. `VoiceEffectPlanner` tunes
  pitch/formant/rate by growth stage and reply mood; disabling fun effects bypasses DSP.
- First-run Smart AI disclosure dialog; accepting or choosing Classic Mode is persisted.
  Parental math gate protects AI settings (Smart AI, fun voice effects, read replies aloud,
  clear conversation); Settings shows an informational Smart AI section.
- Room-backed conversation history (`zaki-ai.db`, schema v1 exported) with daily smart
  reply cap (20/day), 600-character message limit, inline "Report Response" control,
  Classic Mode reply labelling, token reward hook (`TokenSource.CHAT`, 1 token per reply,
  daily cap 10), and silent Classic Mode fallback for disabled AI, daily cap, or any
  network/HTTP/parse failure. Offline `ClassicChatResponder` pools cover both languages,
  all stages and both personalities.
- `WorkerAiGateway` calls the HTTPS-only Worker `/v1/chat` and `/v1/story` with no provider
  keys in the app; `BuildConfig.AI_WORKER_BASE_URL` comes from `local.properties`
  (`zaki.aiWorkerBaseUrl`) or `ZAKI_AI_WORKER_BASE_URL` and empty values keep Classic Mode.
- `OnlineStoryProvider` wires AI-generated stories and jokes into Interactive Stories Mode
  with stage cue normalization, newest-five title exclusion, and silent offline fallback.
- AI conversation history is excluded from cloud backup and device transfer
  (`zaki-ai.db` database and sidecar files plus `ai/` files).
- On-device SFX and haptics for send, reply, and report actions honor Settings; no
  background music or new permissions beyond `INTERNET`.

### Phase 6 — Families compliance, privacy & accessibility (in-app policy ✅; manual accessibility QA pending)

- First-launch AI disclosure, privacy policy screen (in-app + hosted), Data Safety inputs,
  Families Policy self-check, content rating questionnaire notes, parental gate audit.
- Accessibility pass: TalkBack labels, 200% font scale, reduced motion, contrast checks in
  light and dark; bilingual copy review.

### Phase 7 — Release hardening

- R8/minify/resource shrink verification on release AAB, baseline profiles if needed,
  crash/error safety review, backup/data-extraction rules, dependency and permission audit.
- Full test suite, release lint/tests, signed AAB verification, upgrade/migration checks.

### Phase 8 — Store listing & launch

- `store-listing/` assets: EN/AR title, short and full descriptions within Play limits,
  feature graphic, phone screenshots (light/dark, EN/AR), 512px icon, release notes,
  asset specs and deployment checklist.
- Final app name and application ID confirmation before Play upload.

## Phase 2 verification checklist

| Gate | Command / check | Status |
| --- | --- | --- |
| Format | `./gradlew ktlintCheck` | ✅ Passed |
| Static analysis | `./gradlew detekt` | ✅ Passed (0 issues) |
| Lint | `./gradlew lintDebug` | ✅ Passed (0 errors; 26 informational dependency-update warnings) |
| Unit tests | `./gradlew testDebugUnitTest` | ✅ Passed (61 tests, 0 failures) |
| Build | `./gradlew assembleDebug` | ✅ Passed |
| Policy scan | `bash scripts/policy-scan.sh` | ✅ Passed (0 errors) |
| Manual UI QA | EN LTR / AR RTL, light / dark, gate, shop, preview pack | ⏳ UNVERIFIED until a device/emulator is available |

Notes (Phase 2):

- Room schema v1 is exported to
  `app/schemas/app.zaki.pet.feature.game.data.GameDatabase/1.json` and tracked in git.
- Token-count copy uses Android `<plurals>` in both languages with full Arabic plural
  categories.
- On-device Room persistence, billing activity binding, and visual/RTL/TalkBack QA are
  still to be exercised on a device or emulator; `PlayBillingGateway` also needs Play
  Console product IDs before it can be tested against real billing.

## Phase 3 verification checklist

| Gate | Command / check | Status |
| --- | --- | --- |
| Format | `./gradlew ktlintCheck` | ✅ Passed |
| Static analysis | `./gradlew detekt` | ✅ Passed (0 issues) |
| Lint | `./gradlew lintDebug` | ✅ Passed (0 errors; 26 informational dependency-version warnings) |
| Unit tests | `./gradlew testDebugUnitTest` | ✅ Passed (100 tests across 19 classes, 0 failures) |
| Build | `./gradlew assembleDebug` | ✅ Passed |
| Policy scan | `bash scripts/policy-scan.sh` | ✅ Passed (0 errors; 257 EN/AR string/plural keys with matching key sets) |
| Manual UI QA | Gameplay feel, SFX/haptics on device, EN LTR / AR RTL, light / dark, TalkBack, 200% font scale | ⏳ UNVERIFIED until a device/emulator is available |

Notes (Phase 3):

- Room schema v1 is unchanged: mini-game tokens use the existing pet token balance and
  `daily_earnings` table.
- Bilingual string resources use 240 `<string>` entries and 17 `<plurals>` entries in both
  English and Arabic, with full Arabic plural categories.
- `DeviceZakiTonePlayer` uses `ToneGenerator` (no permission) for short SFX only; no
  background music.
- On-device gameplay feel, Room persistence, TalkBack, and audio/haptics verification
  remain unverified until a device or emulator is available.

## Phase 4 verification checklist

| Gate | Command / check | Status |
| --- | --- | --- |
| TypeScript | `cd server && npm run typecheck` (`tsc --noEmit`, strict) | ✅ Passed |
| Worker unit tests | `cd server && npm test` (Vitest: routing, fallback, validation, guardrails, stories/jokes, rate limits) | ✅ Passed (53 tests across 7 files, 0 failures) |
| Worker dry-run bundle | `cd server && npm run deploy:dry-run` (`wrangler deploy --dry-run --outdir dist`) | ✅ Passed (866.27 KiB / 146.13 KiB gzip) |
| Policy scan | `bash scripts/policy-scan.sh` | ✅ Passed (0 errors; server secrets excluded) |
| Android gate | `./gradlew ktlintCheck detekt lintDebug testDebugUnitTest assembleDebug` | ✅ Passed (unchanged from Phase 3) |
| Live deploy & provider smoke test | `wrangler deploy` with real account/secrets + curl `*.workers.dev` | ⏳ UNVERIFIED — no Cloudflare account or provider keys in this environment |
| Android integration | App calling `/v1/chat` and `/v1/story` | ⏳ Deferred to Phase 5 wiring |

Notes (Phase 4):

- `server/.dev.vars` is git-ignored; only `.dev.vars.example` with placeholder values is
  tracked. Provider keys are stored as Wrangler secrets and never returned by the Worker.
- The rate limiter is per-isolate best effort; a Cloudflare WAF rate-limiting rule on
  `/v1/*` is recommended for a hard limit across isolates (documented in `server/README.md`).
- Free-tier model names and limits change over time; override models or provider order
  with `*_MODEL` vars or `PROVIDER_REGISTRY_JSON` without code changes.
- Unit tests inject a mock `fetch` and clock; real Gemini/Groq/OpenRouter calls and a live
  Cloudflare deploy could not be exercised here and remain manual launch checks.

## Phase 5 verification checklist

| Gate | Command / check | Status |
| --- | --- | --- |
| Format | `./gradlew ktlintCheck` | ✅ Passed |
| Static analysis | `./gradlew detekt` | ✅ Passed (0 issues) |
| Lint | `./gradlew lintDebug` | ✅ Passed (0 errors; 24 informational dependency-version warnings) |
| Unit tests | `./gradlew testDebugUnitTest` | ✅ Passed (198 tests across 35 classes, 0 failures) |
| Build | `./gradlew assembleDebug` | ✅ Passed |
| Worker check | `cd server && npm run check` | ✅ Passed (typecheck + 53 Vitest tests) |
| Policy scan | `bash scripts/policy-scan.sh` | ✅ Passed (0 errors; 294 `<string>` + 18 `<plurals>` keys with matching EN/AR sets) |
| Manual UI & device QA | Mic/STT, TTS/DSP audio, TalkBack, EN LTR / AR RTL, light/dark, 200% font scale | ⏳ UNVERIFIED until a device/emulator is available |
| Live AI integration | `wrangler deploy` + real Worker calls from the app | ⏳ UNVERIFIED — no Cloudflare account or provider keys in this environment |

Notes (Phase 5):

- Chat history persists in the separate Room database `zaki-ai.db`; its v1 schema is
  exported to `app/schemas/app.zaki.pet.feature.chat.data.ChatDatabase/1.json` and tracked
  in git. The database, its sidecar files, and `ai/` files are excluded from backup and
  data extraction.
- `INTERNET` is the only permission added; speech recognition launches the system
  `RecognizerIntent` activity instead of requesting microphone access in the app.
- `AI_WORKER_BASE_URL` is empty by default, so the app runs fully offline in Classic Mode
  until a Worker URL is configured (HTTPS only).
- Phase 5 added 65 unit tests (100 → 165), covering `ClassicChatResponder`,
  `RoomChatRepository` (smart flow, daily cap, silent fallback, report, clear, quota),
  `ChatViewModel`, `WorkerAiGateway`, `UserSettings` Smart AI gating, `MainViewModel` AI
  settings, `VoiceEffectPlanner`, `VoiceEffectProcessor`, `WavPcm16Codec`, `StoryCueRules`,
  and `OnlineStoryProvider`.
- `scripts/policy-scan.sh` was fixed to properly ignore the tracked
  `server/.dev.vars.example` while still rejecting committed `server/.dev.vars` files.
- On-device microphone, TTS/`AudioTrack` DSP playback, Room persistence, TalkBack, RTL,
  light/dark, and large-font QA remain unverified until a device or emulator is available;
  real provider calls require a deployed Worker with secrets.

## Release & store readiness package (v1.0.0)

| Gate / deliverable | Details | Status |
| --- | --- | --- |
| Version finalization | `app/build.gradle.kts`: versionName `1.0.0`, versionCode `1`; app name `Zaki` / `زكي`; package `app.zaki.pet` | ✅ Done |
| Local release keystore | `zaki-release.jks` + `keystore.properties` generated locally, both git-ignored; certificate SHA-256 `F7:5D:70:B0:32:C4:7A:32:BA:A6:2D:69:6A:CD:59:8F:3D:49:9C:BA:2F:91:5D:8A:AF:F0:65:79:05:09:2C:FD` | ✅ Generated, not committed |
| Release gate | `./gradlew clean ktlintCheck detekt lintRelease testReleaseUnitTest assembleRelease bundleRelease` | ✅ Passed |
| Release tests | `testReleaseUnitTest` | ✅ 246 tests across 45 classes, 0 failures |
| Release lint | `lintRelease` | ✅ 0 errors; 25 dependency-version warnings |
| Signed APK | `release/zaki-1.0.0-release.apk` (~3.2 MB), APK Signature Scheme v2 verified with `apksigner`; `aapt2` confirms `app.zaki.pet` 1.0.0 (code 1), minSdk 26, targetSdk 36 | ✅ Built & verified |
| Signed AAB | `release/zaki-1.0.0-release.aab` (~6.9 MB), JAR-signed and verified with `jarsigner` | ✅ Built & verified |
| ProGuard/R8 mapping | `release/mapping-1.0.0.txt` copied for Play deobfuscation upload; artifacts and mapping git-ignored under `release/` | ✅ Generated, not committed |
| Checksums | `release/SHA256SUMS.txt` for APK, AAB, mapping | ✅ Generated |
| Smart AI in artifacts | `BuildConfig.AI_WORKER_BASE_URL` is empty in these artifacts → Classic Mode only until rebuilt with a deployed Worker URL | ⚠️ Documented |
| Billing state | `ENABLE_PLAY_BILLING = false`; preview gateway at $0; no products or real purchases | ✅ Disabled |
| Bilingual store listing | `store-listing/play-listing-en.md`, `play-listing-ar.md` (title/short/full within Play limits; ASO copy), `other-stores-en-ar.md` (Amazon & itch.io), `README.md` | ✅ Complete |
| Privacy policy | `store-listing/privacy-policy-en.md` / `.html` and `privacy-policy-ar.md` / `.html`; standalone accessible HTML, LTR/RTL, no scripts/external assets, hosted-ready | ✅ Complete; host URL manual |
| Data Safety & rating worksheet | `store-listing/data-safety-and-rating.md`: Play declarations, Data Safety table with provider sharing/ephemeral decision guidance, merged-permission audit, Families self-check, IARC notes, pre-submit gaps | ✅ Complete |
| Asset/screenshot guide | `store-listing/ASSET_GUIDE.md`: specs for 512 icon, 1024×500 feature graphics, 1080×1920/2400 screenshots, shot list, adb capture steps, brand palette/typography, asset QA | ✅ Complete |
| Deployment guide | `DEPLOYMENT_GUIDE.md`: artifact/checksum/signature details, phone install, Worker deploy (secrets/curl/rebuild), privacy policy hosting, Play/Amazon/itch.io upload, manual checklist, troubleshooting | ✅ Complete |
| Worker regression | `cd server && npm run check` | ✅ Passed (strict tsc + 57 Vitest tests across 8 files) |
| Policy scan | `bash scripts/policy-scan.sh` after release changes | ✅ Passed (0 errors) |
| Manual device QA | Install on phone, gameplay, chat, STT/TTS/DSP, TalkBack, RTL/LTR, light/dark, font scale | ⏳ UNVERIFIED — no device/emulator |
| Live Worker / provider calls | `wrangler deploy` + real provider keys + app rebuilt with Worker URL | ⏳ UNVERIFIED — no Cloudflare account or provider keys |
| Store assets | Real screenshots, 512 icon export, feature graphics, optional video | ⏳ Manual — generate via `ASSET_GUIDE.md` |
| Pre-submission gaps | Developer-visible AI report channel, policy hosting URL, support email, Families/content forms | ⏳ Documented in `store-listing/data-safety-and-rating.md` §6 and `DEPLOYMENT_GUIDE.md` §8. The in-app Privacy Policy screen is now implemented. |

Notes (release package):

- Merged release manifest permissions: app declares `INTERNET` and `CAMERA` (camera marked not required); bundled libraries add
  `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING` (inactive Play Billing 8.3.0),
  plus `app.zaki.pet.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` from AndroidX. The privacy
  policy, store reviewer notes, and Data Safety worksheet disclose these accurately.
- The signed artifacts were deliberately built with no Worker URL so they are safe to
  install/test offline; after deploying the Worker, add `zaki.aiWorkerBaseUrl` to
  `local.properties` and rebuild per `DEPLOYMENT_GUIDE.md` §4–§5, or paste the HTTPS URL
  in parent-gated Settings → Custom AI Worker URL. Store copy and Data Safety answers must
  match whichever build is uploaded.
- `reportMessage` remains a local-only flag in 1.0.0 (as implemented in Phase 5); Google
  Play's AI-Generated Content policy expects reports to reach developers, so this remains
  a pre-submission gap. The former in-app privacy policy gap is resolved by the new
  parent-gated Privacy Policy screen.
- The generated release keystore and `release/` outputs exist only on the build machine and
  are git-ignored; back up the keystore and passwords before shipping.
- Post-publish 1.0.0 startup fix (rebuilt artifacts): `Theme.Zaki` previously inherited
  from the framework `android:Theme.Material.*` themes, which made `AppCompatActivity`
  throw `IllegalStateException: You need to use a Theme.AppCompat theme (or descendant)
  with this activity` as soon as Compose called `setContentView`. Both themes now inherit
  from `Theme.AppCompat.*` (`values`: Light, `values-night`: dark) and the policy scan
  verifies this. `app/proguard-rules.pro` also now carries explicit keep rules for Hilt,
  Room, kotlinx.serialization, Compose runtime and DataStore, with Room and serialization
  generated types preserved.


## Post-release 1.0.0 update — 3D companion, Treat Dash, 3D rooms & AI Worker URL

- **3D-perspective mascot & interactions:** `ZakiMascot` applies a real camera
  (`graphicsLayer` `cameraDistance` plus touch/cursor-driven `rotationX`/`rotationY`),
  layered head/body tilt, volumetric shading (highlights, neck ambient occlusion, head rim
  light), a dynamic ground shadow, blinking eyes with pupil tracking, lip-sync during
  spoken replies, an animated mouth with an override hook for feeding, and
  squash-and-stretch reactions to poke, tickle, pet and tap interactions.
- **3D-depth interactive rooms (same shop IDs, prices, unlock stages and economy):**
  perspective vanishing-point floor and lane lines, pointer-driven parallax backdrop and
  foreground layers, and room-specific 3D effects. Kitchen feeding launches 3D-shaded food
  on a parabolic trajectory toward Zaki's mouth with perspective shrinking, open-mouth
  anticipation, chewing/crunching, gravity crumbs, sparkles and delayed crunch SFX.
  Bathroom play spawns 3D-shaded soap bubbles, shower drops, ripples and splashes.
  Living Room keeps animated fireplace embers; Bedroom adds night lighting, moonbeam,
  moon glow, twinkling stars and floating 3D Zzz. Legacy room IDs remain mapped in
  `GameVisuals` so existing saves keep their unlocks.
- **Zaki 3D Treat Dash:** replaced the drag-and-catch Falling Treats UI with a 3-lane,
  3D-perspective runner/catcher. Swipe left/right to switch lanes, swipe up to jump low
  obstacles and swipe down to duck high bars; perspective-scaled, 3D-shaded treats, coins,
  low/high obstacles and a stage/outfit-aware runner Zaki are depth-sorted across far and
  near layers. Speed ramps through the round, combos multiply treat/coin score every five
  catches, obstacle hits cost lives, and round rewards use the existing daily-capped token
  hook. Tap-to-lane and accessibility custom actions remain available; the legacy
  `FallingTreatsEngine` and its tests are retained for compatibility.
- **Feedback:** expanded `ZakiSoundEffect` and `ZakiHapticCue` mappings for room play,
  feed/crunch, bubble/splash, night/rest, open/page/catch/miss/reward and mascot
  interactions through `DeviceZakiTonePlayer`, `ZakiFeedbackHost` and `HomeRoomFeedback`.
- **Parent-gated AI Worker URL:** Settings can validate (HTTPS-only canonicalized origin),
  save, reset and live-test a custom AI Worker URL persisted in DataStore. `AiModule` and
  `WorkerAiGateway` resolve the saved URL or `BuildConfig.AI_WORKER_BASE_URL` per request;
  the Test Smart AI action sends a real test chat and reports provider/model or a clear
  failure status. No provider keys are stored in the app. The signed artifacts are built
  with an empty `AI_WORKER_BASE_URL` (Classic Mode default; custom URL saved on-device).
- **Verification:** `ktlintCheck`, `detekt`, `lintDebug`, `lintRelease`, 246 debug and 246
  release unit tests (45 classes, 0 failures), `assembleDebug`, `assembleRelease`,
  `bundleRelease`, and `scripts/policy-scan.sh` (0 errors; 428 `<string>` + 18 `<plurals>`
  keys matched across EN/AR) all passed; APK v2 and AAB signatures reverified. Manual
  on-device visual/TTS/TalkBack/RTL QA and live Worker deploy with real provider keys
  remain unverified until a device and Cloudflare account are available.


## Post-release 1.0.0 update — interactive rooms, companion, challenges, photos & market

This update builds on the shipped 1.0.0 foundation without changing the package ID,
version, economy or existing save compatibility.

### Mascot, companion and rooms

- **Multi-zone mascot interactions:** head tap triggers a dizzy spin with orbiting stars;
  belly rub/tickle triggers giggles; foot poke makes Zaki jump; ear tap twitches the ear;
  drag/swipe swings him with squash-and-stretch physics, cartoon SFX and haptics.
- **Tiny Pet Companion:** an animated companion sits beside Zaki, reacts when tapped and
  evolves through four size/appearance tiers with the growth stage.
- **Four interactive 3D rooms:** Living Room basketball hoop and drum kit with achievements;
  Kitchen parabolic food toss into an opening mouth with chewing and crumbs; Bathroom
  soap bubbles, shower drops and splash art; Bedroom night-lamp toggle, moonlight, snoring
  Zzz, nap action and energy recovery. Day/night variants and pointer parallax are kept.
- **Feedback:** expanded SFX/haptic cues for room toys, feed/crunch, bubbles/splash,
  night/rest, mascot reactions and reward moments.

### Daily play, photos and market

- **Daily Spin-the-Wheel:** one free spin per day, eight token segments, balance-limit and
  already-spun handling, persisted `lastSpinEpochDay`.
- **7-Day Login Streak:** daily reward card integrated with the existing streak cycle and
  a week-streak achievement.
- **Riddles & Trivia:** offline bilingual question libraries plus optional Smart AI
  generation through the Worker, answer validation, token rewards (`TokenSource.RIDDLE`,
  daily cap 40) and Riddle Solver / Trivia Master trophies.
- **Photo Booth:** full-resolution camera capture through `ActivityResultContracts.TakePicture`
  and a non-exported `FileProvider`, sampled decode capped at 1600 px, framed Zaki preview,
  native `Intent.ACTION_SEND` share sheet, Photo Star trophy, camera permission handling
  and no gallery access.
- **Achievement Trophies:** 12 achievements covering feeding, outfits, room themes,
  Treat Dash, riddles, trivia, spin, 7-day streak, photos, basketball, drums and growth.
- **Market upgrade:** Food / Outfits / Room Themes / Token Packs tabs, a daily special
  with a 30% discount and struck original price, live 3D try-on preview, and $0
  Free-Preview packs behind the parental gate.
- **Safety/privacy:** in-app Privacy Policy screen, camera/photos disclosure, and expanded
  Worker anti-bullying guardrails across chat, stories, jokes, riddles and trivia.

### Persistence and compatibility

- Room `GameDatabase` bumped to version 2 with `MIGRATION_1_2` adding
  `pet_state.lastSpinEpochDay` and the `unlocked_achievements` table. Existing saves keep
  their pet, tokens, items, outfits and rooms.
- `GameSnapshot` carries `lastSpinEpochDay` and `unlockedAchievementIds`; legacy room IDs
  still map through `GameVisuals.toRoomStyle()`.

### Verification

| Gate | Command / check | Status |
| --- | --- | --- |
| Format | `./gradlew ktlintCheck --offline` | ✅ Passed |
| Static analysis | `./gradlew detekt --offline` | ✅ Passed (0 issues) |
| Unit tests | `./gradlew testDebugUnitTest --offline` | ✅ Passed (246 tests across 45 classes, 0 failures) |
| Worker check | `cd server && npm run check` | ✅ Passed (strict TypeScript + 57 Vitest tests across 8 files) |
| Policy scan | `bash scripts/policy-scan.sh` | ✅ Passed (0 errors; EN/AR string and plural key parity) |
| Android lint/build | `bash scripts/verify.sh` | ✅ Passed (debug lint/build) |
| Release build/signing | `assembleRelease` + `bundleRelease`, APK v2 / AAB JAR signature verification | ✅ Rebuilt and verified locally |
| Manual device QA | Touch feel, camera capture/share, TTS/DSP, TalkBack, RTL/LTR, light/dark, 200% font scale | ⏳ UNVERIFIED — no device/emulator |
| Live Worker/provider | Deploy with real Cloudflare account and provider keys; real chat/story/riddle calls | ⏳ UNVERIFIED — no Cloudflare account or provider keys |
| Store assets | Real screenshots, 512 icon export, feature graphics, optional video | ⏳ Manual via `store-listing/ASSET_GUIDE.md` |

Remaining pre-submission gaps are tracked in
`store-listing/data-safety-and-rating.md` §6 and `DEPLOYMENT_GUIDE.md` §8: hosted privacy
policy URL, support email/legal developer name, developer-visible AI report channel,
real store graphics/screenshots, Families/content declarations and manual device QA.
