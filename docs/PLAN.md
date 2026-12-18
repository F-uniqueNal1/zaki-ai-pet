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

### Phase 3 — Play & Stories (Interactive Stories Mode + Falling Treats)

- **Falling Treats mini-game:** tilt/touch-free drag-and-catch gameplay using Compose
  Canvas; award tokens through the Phase 2 capped mini-game reward hook; stage-scaled
  speed and treat types.
- **Interactive Stories Mode alongside Jokes:**
  - "Tell a Story" and "Tell a Joke" actions on Home / Play with an expressive narrator
    bubble and mascot performance animations (bounce, ear perk, blink, outfit-aware).
  - Built-in offline story library: short family-friendly stories in English and Arabic,
    tagged by growth stage (Baby → Kid → Teen → Adult) and personality (Funny / Serious),
    with length, vocabulary, and pacing adapting to both.
  - Curated clean bilingual joke library with the same stage/personality adaptation.
  - Story player UI: page/progress indicator, replay, next story, stage badge, and
    read-along text. SFX and haptics only when enabled; no background music.
  - `StoryProvider` domain interface so Phase 4/5 can request AI-generated stories when
    online and silently fall back to the offline library in Classic Mode.
- Unit tests for story selection/adaptation, joke curation, mini-game scoring/reward caps.

### Phase 4 — AI backend (Cloudflare Worker)

- TypeScript strict Cloudflare Worker (Hono, Zod, Vitest): OpenAI-compatible free-tier
  routing (Gemini / Groq / OpenRouter free models), automatic provider fallback, rate
  limits, remote provider registry, family-safe system prompts, moderation guardrails,
  and a story-generation endpoint.
- Provider keys live only in Worker secrets. No provider keys ship in the Android app.
- Deploy docs, `.dev.vars.example`, and unit tests for routing/fallback/validation.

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

Notes:

- Room schema v1 is exported to
  `app/schemas/app.zaki.pet.feature.game.data.GameDatabase/1.json` and tracked in git.
- Token-count copy uses Android `<plurals>` in both languages with full Arabic plural
  categories.
- On-device Room persistence, billing activity binding, and visual/RTL/TalkBack QA are
  still to be exercised on a device or emulator; `PlayBillingGateway` also needs Play
  Console product IDs before it can be tested against real billing.
