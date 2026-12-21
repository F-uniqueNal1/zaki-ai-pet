# Zaki — Deployment Guide

This guide covers the signed 1.0.0 release artifacts, installing the APK on a physical
Android phone, deploying the free Cloudflare Worker for Smart AI, rebuilding with that
Worker URL, hosting the privacy policy, and submitting to Google Play, Amazon Appstore
and itch.io.

> **Release status:** signed APK/AAB generated and verified locally; automated tests,
> lint, Detekt, ktlint, Worker tests and policy scan passed. Manual on-device QA, live
> Worker/provider calls, store console review and some pre-submission compliance items
> remain manual (see §8).

## 1. What was generated

All files below were rebuilt on December 21, 2026 from source at version
`1.0.0` / versionCode `1`, package `app.zaki.pet`.

| File | Purpose | Size |
| --- | --- | --- |
| `release/zaki-1.0.0-release.apk` | Signed universal release APK — install on a phone, upload to Amazon Appstore and itch.io | ~3.2 MB |
| `release/zaki-1.0.0-release.aab` | Signed Android App Bundle — upload to Google Play | ~6.9 MB |
| `release/mapping-1.0.0.txt` | R8/ProGuard deobfuscation mapping — keep private; upload to Play Console with the AAB if prompted | ~54 MB |
| `release/SHA256SUMS.txt` | Checksums of the three files above | — |

`release/`, `keystore.properties` and `zaki-release.jks` are git-ignored. They exist only
in this working copy; back up the keystore and password now (see §3).

### Signing details

| Field | Value |
| --- | --- |
| Keystore file | `zaki-release.jks` (PKCS12, RSA 4096-bit) |
| Signing config | `keystore.properties` at repo root, `keyAlias=zaki-release` |
| Certificate DN | `CN=Zaki Talking Pet, OU=Mobile, O=Zaki, L=Riyadh, ST=Riyadh, C=SA` |
| Certificate SHA-256 | `F7:5D:70:B0:32:C4:7A:32:BA:A6:2D:69:6A:CD:59:8F:3D:49:9C:BA:2F:91:5D:8A:AF:F0:65:79:05:09:2C:FD` |
| Key validity | 2026-12-19 to 2054-05-06 |
| APK signature | APK Signature Scheme v2 verified (`apksigner verify --verbose`) |
| AAB signature | JAR-signed and verified (`jarsigner -verify`, exit 0) |

Keep `zaki-release.jks`, `keystore.properties` and the store/key passwords private and
backed up. Never commit them, email them or upload them to a store. For Google Play,
enroll in Play App Signing and treat this keystore as your upload key.

### What is inside this build

- Package `app.zaki.pet`, app name `Zaki` / `زكي`, version `1.0.0` (versionCode `1`),
  minSdk 26 (Android 8.0), targetSdk 36.
- Release minification and resource shrinking are enabled (R8).
- **Interactive 1.0.0 feature set:** four 3D rooms with basketball, drums, food toss,
  bubbles/shower and bedroom night mode; Tiny Pet Companion; multi-zone mascot reactions;
  daily Spin-the-Wheel and 7-day streak; AI/offline Riddles & Trivia; Photo Booth with
  native sharing; Achievement Trophies; market daily special, 3D try-on and $0 token packs;
  and an in-app Privacy Policy screen.
- **Smart AI URL is empty in these artifacts** (built without `zaki.aiWorkerBaseUrl`).
  The installed release runs fully offline in **Classic Mode** until you either deploy the
  Worker and paste its HTTPS URL in parent-gated Settings → Custom AI Worker URL (§5) or
  rebuild with its URL baked in.
- **Billing is in Free Preview Mode** (`ENABLE_PLAY_BILLING = false`); token packs cost
  $0 and no real purchase flow starts.
- App manifest declares `INTERNET` for optional Smart AI and `CAMERA` for the optional
  Photo Booth, with `android.hardware.camera` marked `required="false"`. Bundled libraries
  add `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING` to the merged manifest (see
  `store-listing/data-safety-and-rating.md` §3).
- Cleartext HTTP is disabled. Photo Booth captures and temporary share copies stay in the
  app private cache and leave the device only through the user-initiated Android share
  sheet.
- Room game database is version 2 with `MIGRATION_1_2` for daily-spin and achievement
  state; existing saves keep their pet, tokens, items and rooms.

## 2. Install the signed APK on your phone

### Option A — Direct file transfer (no computer tools needed)

1. Copy `release/zaki-1.0.0-release.apk` to your phone (USB cable, Google Drive,
   Telegram to yourself, email attachment, etc.).
2. On the phone, tap the APK in Files/Downloads.
3. If prompted, allow **Install unknown apps** for the app you are opening the file from
   (Files, Chrome, etc.). This grant is per source app and can be revoked later.
4. Tap **Install**, then **Open**. First launch shows the parental AI disclosure; choose
   Classic Mode or accept Smart AI (Smart AI still falls back to Classic Mode because no
   Worker URL is built into these artifacts until you rebuild in §5).

### Option B — ADB from a computer

```bash
# Confirm the phone is connected and authorized
adb devices

# Install (package app.zaki.pet; the debug build is app.zaki.pet.debug, so they can coexist)
adb install -r release/zaki-1.0.0-release.apk
```

Uninstall an older release signed with a different key first if Android reports a
signature mismatch (`adb uninstall app.zaki.pet`).

### Verify the artifacts

```bash
cd /home/feddjerddin/projrt/ai
sha256sum -c release/SHA256SUMS.txt

SDK=$(grep '^sdk.dir=' local.properties | cut -d= -f2-)
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
"$BT/apksigner" verify --verbose --print-certs release/zaki-1.0.0-release.apk
jarsigner -verify release/zaki-1.0.0-release.aab
"$BT/aapt2" dump badging release/zaki-1.0.0-release.apk | head -12
```

If you rebuild, checksums change — regenerate `SHA256SUMS.txt` with
`sha256sum zaki-1.0.0-release.apk zaki-1.0.0-release.aab mapping-1.0.0.txt > SHA256SUMS.txt`
inside `release/`.

## 3. Protect the signing key

The keystore is the identity of the app for direct APK updates and Amazon/itch.io:

1. Copy `zaki-release.jks` and `keystore.properties` to an encrypted backup (password
   manager attachment, encrypted drive, offline USB).
2. Store both passwords in a password manager.
3. Do not put either file in Git, cloud chat, store listings, screenshots or support
   emails. They are already listed in `.gitignore`.
4. If you are submitting to Google Play, enroll in Play App Signing. Google holds the app
   signing key; if the upload key is lost you can request an upload-key reset. For direct
   APK distribution and Amazon/itch.io, losing this keystore means you cannot update the
   existing listing under the same signature.

## 4. Automated checks and rebuilding the release

Environment used here: JDK 17, Android SDK Platform 36 / Build-Tools 36.0.0, Node 22+ for
the Worker. If Gradle networking stalls, run with:

```bash
cd /home/feddjerddin/projrt/ai
export JAVA_TOOL_OPTIONS='-Djava.net.preferIPv4Stack=true -Dsun.net.inetaddr.ttl=0 -Dsun.net.inetaddr.negative.ttl=0'
```

Full development gate (debug build, tests, Worker check, policy scan):

```bash
bash scripts/verify.sh
```

Release gate used to generate these artifacts:

```bash
./gradlew clean ktlintCheck detekt lintRelease testReleaseUnitTest assembleRelease bundleRelease
```

Results from this build:

- `ktlintCheck`: passed
- `detekt`: passed (0 issues)
- `lintRelease`: 0 errors; 24 dependency-version warnings (AndroidGradlePluginVersion / GradleDependency / NewerVersionAvailable)
- `testReleaseUnitTest`: 246 tests across 45 classes, 0 failures
- Worker `npm run check`: TypeScript strict check + 57 Vitest tests across 8 files passed
- Policy scan: passed with 0 errors (428 `<string>` + 18 `<plurals>` keys matching EN/AR)
- `apksigner verify` (APK Signature Scheme v2) and `jarsigner -verify` (AAB, exit 0): passed

To rebuild after changes (for example, after adding your Worker URL):

```bash
./gradlew clean ktlintCheck detekt lintRelease testReleaseUnitTest assembleRelease bundleRelease
mkdir -p release
cp app/build/outputs/apk/release/app-release.apk release/zaki-1.0.0-release.apk
cp app/build/outputs/bundle/release/app-release.aab release/zaki-1.0.0-release.aab
cp app/build/outputs/mapping/release/mapping.txt release/mapping-1.0.0.txt
(cd release && sha256sum zaki-1.0.0-release.apk zaki-1.0.0-release.aab mapping-1.0.0.txt > SHA256SUMS.txt)
```

For every store release after the first, bump `versionCode` (and usually `versionName`)
in `app/build.gradle.kts` before building. Never reuse a `versionCode` for an AAB upload.

## 5. Deploy the free Cloudflare Worker (Smart AI)

The Android app never holds provider keys. It calls your Worker over HTTPS, and the Worker
calls an AI provider with keys stored as Wrangler secrets. The Worker is in `server/`
(Hono + strict TypeScript + Vitest). Local Worker docs are in `server/README.md`.

Prerequisites: a free Cloudflare account, Node.js 22+ and npm, and at least one free-tier
API key from Google Gemini, Groq or OpenRouter.

1. Install dependencies and run checks:
   ```bash
   cd /home/feddjerddin/projrt/ai/server
   npm ci
   npm run check
   npm run deploy:dry-run
   ```
2. Log in to Cloudflare (or export `CLOUDFLARE_API_TOKEN` with Workers deploy
   permission):
   ```bash
   npx wrangler login
   ```
3. Store provider keys as secrets — never in `wrangler.toml`, the Android app or Git.
   Add at least one; repeat for each provider you want in the fallback chain:
   ```bash
   npx wrangler secret put GEMINI_API_KEY
   npx wrangler secret put GROQ_API_KEY
   npx wrangler secret put OPENROUTER_API_KEY
   ```
   Optional model/priority overrides can be added as plain vars in the Cloudflare
   dashboard or `[vars]` in `wrangler.toml` (`GEMINI_MODEL`, `GROQ_MODEL`,
   `OPENROUTER_MODEL`, `PROVIDER_REGISTRY_JSON`, `PROVIDER_TIMEOUT_MS`,
   `RATE_LIMIT_PER_MINUTE`, `RATE_LIMIT_PER_DAY`). See `server/README.md`.
4. Deploy:
   ```bash
   npm run deploy
   ```
   Wrangler prints the Worker URL, typically
   `https://zaki-ai.<your-subdomain>.workers.dev`. If the name `zaki-ai` is taken, change
   `name` in `server/wrangler.toml` before deploying. Do not put `GEMINI_API_KEY` etc. in
   `wrangler.toml`.
5. Smoke-test the live URL:
   ```bash
   WORKER_URL="https://zaki-ai.<your-subdomain>.workers.dev"
   curl -sS "$WORKER_URL/health"
   curl -sS "$WORKER_URL/v1/registry"
   curl -sS -X POST "$WORKER_URL/v1/chat" \
     -H 'content-type: application/json' \
     -d '{"message":"Hello Zaki!","language":"en","stage":"BABY","personality":"PLAYFUL"}'
   ```
   Expect JSON with a reply and provider name; 503 means provider keys/models were not
   accepted — check secrets and `npx wrangler tail`.
6. Make the app use it — either:
   - **On the phone (recommended, no rebuild):** open Settings behind the parental gate,
     enter the HTTPS Worker URL in **Custom AI Worker URL**, tap **Save URL**, then
     **Test Smart AI**. The app persists it in DataStore, uses it immediately, and shows
     the provider/model from the live reply or a clear error message. **Use built-in
     service** clears the override.
   - **At build time:** add to the git-ignored `local.properties`:
     ```properties
     zaki.aiWorkerBaseUrl=https://zaki-ai.<your-subdomain>.workers.dev
     ```
     (or export `ZAKI_AI_WORKER_BASE_URL=...` before building). The URL must start with
     `https://`; empty keeps Classic Mode only. Rebuilding is only needed for this
     baked-in default. A custom URL saved in Settings overrides it at runtime.
   - Reinstall/relaunch the app, accept the parental AI disclosure, send a test
     message, and test turning Smart AI off in parent-gated AI settings.

Notes:

- The Worker is free-tier friendly. Rate limiting in `server/src/rateLimit.ts` is
  best-effort per isolate; add a Cloudflare WAF rate-limiting rule on `/v1/*` for a hard
  global limit.
- If the Worker is deleted, out of quota, or unreachable, the app silently falls back to
  Classic Mode; no error dialogs appear.
- For local Worker testing only, copy `server/.dev.vars.example` to `server/.dev.vars`
  and add keys there; `.dev.vars` is git-ignored and must never be deployed as a file.

## 6. Host the privacy policy over HTTPS

Store consoles require a public HTTPS privacy policy URL (not a PDF). The package includes
ready-to-serve HTML pages with no scripts or external assets:

- `store-listing/privacy-policy-en.html` (English, LTR)
- `store-listing/privacy-policy-ar.html` (Arabic, RTL, links to English)

One free option is Cloudflare Pages (same account as the Worker):

```bash
cd /home/feddjerddin/projrt/ai
mkdir -p release/privacy-site
cp store-listing/privacy-policy-en.html store-listing/privacy-policy-ar.html release/privacy-site/
npx wrangler pages deploy release/privacy-site --project-name=zaki-legal
```

That returns URLs like:

- `https://zaki-legal.pages.dev/privacy-policy-en.html`
- `https://zaki-legal.pages.dev/privacy-policy-ar.html`

You can also use GitHub Pages, Netlify, Firebase Hosting or any HTTPS static host. Open
both URLs in a private browser window to verify they load, the language switch works and
Arabic displays right-to-left. If you want to print a support email directly in the
policy, edit the HTML files before uploading (they currently say "the support email shown
on the official Zaki store listing").

## 7. Publish to stores

### Google Play (upload the AAB)

1. Create a new app in Google Play Console: name `Zaki` (add Arabic localization `زكي`),
   package `app.zaki.pet`, default language English, Game > Simulation, Free.
2. Upload `release/zaki-1.0.0-release.aab` to an **Internal testing** release first.
   Enroll in Play App Signing using your upload key (`zaki-release.jks` /
   `keystore.properties`) and upload `release/mapping-1.0.0.txt` if Console asks for the
   deobfuscation file.
3. Add internal testers (your own email), install from the Play test link on your phone,
   and run through the manual QA checklist in §8.
4. Store listing: paste title, short/full description and release notes from
   `store-listing/play-listing-en.md` and `store-listing/play-listing-ar.md`; add the
   localized app name `زكي`; upload graphics from `store-listing/ASSET_GUIDE.md`.
5. App content declarations: privacy policy URL from §6, Data Safety answers from
   `store-listing/data-safety-and-rating.md` §2, content rating/IARC questionnaire from
   §5, target audience & content (Families if targeting under-13), Ads = No, App access =
   no login, financial features = none. If prompted for the Play Billing library version,
   enter `8.3.0` (bundled but inactive).
6. If the build you upload has Smart AI enabled, it must include your deployed Worker URL
   and the privacy policy/Data Safety answers must match §2 of
   `data-safety-and-rating.md`. If you upload the current artifact as-is, describe it
   accurately as Classic Mode only.
7. Roll out to closed/open testing, review the pre-launch report, then promote to
   production. Remember to bump `versionCode` for every new AAB.

### Amazon Appstore (upload the APK)

1. Create the app in Amazon Developer Console; upload `release/zaki-1.0.0-release.apk`
   (Amazon uses APKs, not AABs). Package `app.zaki.pet`, version `1.0.0`.
2. Copy the listing text from `store-listing/other-stores-en-ar.md` (English and Arabic),
   upload the 512×512 icon and at least three phone screenshots per language from
   `ASSET_GUIDE.md`.
3. Add the hosted HTTPS privacy policy URL and your monitored support email. Complete the
   content questionnaire truthfully; mention that Smart AI is optional and billing is
   disabled (no real-money IAP in 1.0.0).
4. If Amazon asks about `com.android.vending.BILLING`: it comes from the bundled but
   inactive Google Play Billing library; no purchase flow is used. Explain this in the
   reviewer notes or remove the billing dependency in a future build.

### itch.io (upload the APK as a free download)

1. Create a project: title `Zaki: Talking Pet Fox`, classification Game, platform
   Android, genre Simulation/Educational, pricing Free (no paid downloads or payments).
2. Upload `release/zaki-1.0.0-release.apk` as the downloadable file. Never upload the AAB,
   keystore, `keystore.properties`, mapping file or `.dev.vars`.
3. Paste the description from `store-listing/other-stores-en-ar.md`; upload a 630×500
   cover image and screenshots per `ASSET_GUIDE.md`; add the privacy policy URL and
   support email.
4. Verify the download page by opening it on a phone and installing the APK.

## 8. Manual QA and pre-submission checklist

Verified automatically in this environment: release build/signing, APK/AAB verification,
release lint (0 errors), Detekt/ktlint, 246 release unit tests, Worker typecheck + 57
tests, policy scan, privacy policy HTML validity (manual check recommended), asset/copy
format checks.

Still manual / unverified:

- [ ] **Install and manual device QA** on your physical phone (or emulator): first-run
      disclosure, parental gate, home care loop, growth stages, 3D depth/parallax feel,
      multi-zone mascot reactions (head/belly/feet/ears/swipe), Tiny Pet Companion,
      basketball/drums/food toss/bubbles/shower/night lamp, Zaki 3D Treat Dash (swipe
      lanes, jump, duck, combos, rewards), daily spin and 7-day streak, riddles/trivia,
      Token Shop daily special and 3D try-on, Photo Booth camera capture/share, trophy
      shelf, stories/jokes, chat Classic Mode, voice typing, TTS and voice effects audio,
      TalkBack, English/RTL Arabic layouts, light/dark, 200% font scale, no crashes.
- [ ] **Live Smart AI:** deploy Worker (§5), rebuild with the URL, verify real replies
      and Classic Mode fallback (airplane mode / disable Smart AI / exceed daily cap).
- [ ] **Host privacy policy** (§6) and enter its HTTPS URL in every store console. The
      app already has a parent-gated in-app Privacy Policy screen; verify it opens and
      scrolls correctly on device.
- [ ] **AI response reporting:** 1.0.0 "Report Response" sets a local flag for a parent;
      it is not sent to the developer. Google Play's AI-Generated Content policy expects
      in-app reporting/flagging to reach developers — add a report endpoint or another
      developer-visible channel before relying on Smart AI for a Play launch, or keep
      Smart AI off/describe the app as Classic Mode only.
- [ ] **Screenshots/icon/feature graphic:** produce from the release APK using
      `ASSET_GUIDE.md`; do not submit without real screenshots.
- [ ] **Support email and developer legal name** in every console and in the hosted
      policy (if you choose to print the email).
- [ ] **Provider terms and Data Safety consistency:** decide whether chat messages are
      "shared" / "ephemeral" based on the AI provider you actually use (§2 of
      `data-safety-and-rating.md`), and update the privacy policy if your provider's terms
      retain or train on prompts.
- [ ] **Families self-certification** (if targeting children) and current Google Play/
      Amazon policy review.
- [ ] **Final app name / application ID:** this package uses `Zaki` (`زكي`) and
      `app.zaki.pet`. Changing either requires rebuilding and creates a new store listing.

## 9. Updating after launch

1. Change code/content; bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Run the release gate from §4.
3. Copy fresh outputs to `release/` and regenerate `SHA256SUMS.txt`.
4. Upload the new AAB to Google Play (and optional new mapping file) and the new APK to
   Amazon/itch.io. Keep the same keystore for update compatibility.
5. Update the privacy policy effective date and Data Safety form whenever data practices
   change.

## 10. Troubleshooting

| Symptom | Fix |
| --- | --- |
| `adb install` says signature mismatch | Uninstall the existing `app.zaki.pet` (`adb uninstall app.zaki.pet`), then install again. Debug builds use `app.zaki.pet.debug` and can coexist. |
| Gradle hangs resolving dependencies | Ensure internet access and use the `JAVA_TOOL_OPTIONS` setting in §4; confirm `sdk.dir` in `local.properties`. |
| App crashes immediately with "You need to use a Theme.AppCompat theme (or descendant) with this activity" | `MainActivity` extends `AppCompatActivity`, so `Theme.Zaki` in both `values/themes.xml` and `values-night/themes.xml` must inherit from a `Theme.AppCompat.*` style (applied through `Theme.Zaki.Starting`'s `postSplashScreenTheme`). The policy scan now guards this. |
| Release build is unsigned | `keystore.properties` must exist at repo root with `storeFile`, `storePassword`, `keyAlias`, `keyPassword`; the `.jks` path is resolved from repo root. |
| Worker returns 503 / app stays in Classic Mode | Check secrets with `npx wrangler secret list`, test `/health` and `/v1/registry`, inspect logs with `npx wrangler tail`. Remember the APK must be rebuilt after setting `zaki.aiWorkerBaseUrl`, or save the URL in parent-gated Settings → Custom AI Worker URL. |
| Photo Booth says camera permission is off | Grant CAMERA in Android Settings → Apps → Zaki → Permissions, then reopen Photo Booth. The rest of the app works without camera access. |
| Photo Booth share fails | Make sure the phone has an app that accepts image shares; Zaki writes the temporary JPEG to its private cache and opens the Android share sheet. Retake the photo if the cache file was cleared. |
| Worker deploy name conflict | Rename `name` in `server/wrangler.toml`, redeploy, and update `local.properties` + rebuild. |
| Store rejects privacy policy URL | It must be public HTTPS, not a PDF, not behind login, and load without scripts failing; test `privacy-policy-en.html` in an incognito window. |
| Play console asks about permissions/billing | Use the merged-manifest explanation and version `8.3.0` notes in `store-listing/data-safety-and-rating.md` §3. |
