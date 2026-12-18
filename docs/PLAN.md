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

### Phase 3 — Play & Stories (Interactive Stories Mode + Falling Treats) ✅ Done

**Falling Treats mini-game**
- 45-second drag-and-catch round rendered on Compose Canvas (no tilt or permissions):
  drag or tap along the bottom of the arena to move the woven basket.
- Stage-scaled difficulty and unlocked treats: berries (+1 token, Baby), crunchy crickets
  (+2, Kid), figs (+2, Teen), and pomegranates (+3, Adult), with increasing fall speed,
  spawn rate, and speed ramp plus stage-specific lives and basket width.
- Live HUD (score, hearts/lives, round time bar), READY overlay with mascot, instructions
  and treat legend, and FINISHED overlay showing caught treats and the token reward.
- Round score is submitted through the existing daily-capped
  `GameRepository.earnTokens(TokenSource.MINI_GAME, amount)` hook; the result overlay
  reports granted, partially capped (daily cap), daily-cap reached, balance-limit, and
  zero-catch outcomes.
- Settings-aware SFX and haptics through `ZakiFeedback`; a round pauses while the story
  player is open.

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
  stories view model, Falling Treats config/engine/scoring/finishes, feedback gating, and
  mini-game reward mapping.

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

### Phase 5 — Smart Chat, voice & audio

- Chat screen with text and on-device speech recognition and text-to-speech; fun pitch and
  formant DSP voice effects. Conversation history excluded from backups.
- Smart AI enabled after first-run parental disclosure; automatic silent Classic Mode
  fallback (pitch-shifted voice + offline jokes/stories, no error pop-ups). Daily caps.
- Inline "Report Response" control and AI settings behind the parental gate.
- Online AI-generated stories wired into Interactive Stories Mode with offline fallback.
- Chat earns tokens through the Phase 2 daily-capped chat reward hook.
- On-device SFX + haptics honoring Settings; no background music.

### Phase 6 — Families compliance, privacy & accessibility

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
