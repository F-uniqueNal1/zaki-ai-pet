# Zaki — Store Listing & Release Package

Complete English and Arabic listing copy, privacy policies, store-form guidance, and an
asset production guide for **Zaki: Talking Pet Fox** (`app.zaki.pet`).

## Product snapshot

| Field | Value |
| --- | --- |
| App name (English) | Zaki |
| App name (Arabic) | زكي |
| Package / application ID | `app.zaki.pet` |
| Version | `1.0.0` (versionCode `1`) |
| Platform | Android 8.0+ (API 26), targetSdk 36 |
| Languages | English (LTR) and Arabic (RTL) |
| Price | Free |
| Ads | None |
| Real-money billing | None in this release (`ENABLE_PLAY_BILLING = false`; token packs are a $0 preview). The Play Billing library is bundled but inactive. |
| Permissions | App manifest: `INTERNET` for optional Smart AI and `CAMERA` only for the optional Photo Booth. Merged release manifest also includes library permissions `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING`, plus an internal AndroidX signature permission. |
| Suggested category | Games > Simulation (alternative positioning: Educational) |
| Suggested content rating | Everyone / PEGI 3 / ESRB E (confirm via IARC questionnaire) |
| Distribution artifacts | Signed APK for direct install, Amazon Appstore and itch.io; signed AAB for Google Play |

## 1.0.0 feature highlights

- Four interactive 3D rooms: Living Room basketball hoop and drum kit, Kitchen food toss
  with chewing and crumbs, Bathroom soap bubbles and shower splashes, and Bedroom night
  lamp, snoring Zzz and energy recovery.
- Tiny Pet Companion that reacts to taps and evolves with Zaki's growth stage.
- Multi-zone mascot interactions: dizzy head tap, belly-rub giggles, foot-poke jump, ear
  twitch and drag/swipe swing.
- Daily Spin-the-Wheel, 7-day login streak, AI/offline Riddles & Trivia, Photo Booth with
  native sharing, and Achievement Trophies.
- Market daily special, live 3D try-on preview, and categorized Free-Preview Token Packs.
- In-app Privacy Policy screen, camera/photos disclosure, and expanded anti-bullying
  guardrails in the Worker.

## Files in this package

| File | Purpose |
| --- | --- |
| [`play-listing-en.md`](play-listing-en.md) | Google Play metadata, ASO copy, release notes and keyword notes (English) |
| [`play-listing-ar.md`](play-listing-ar.md) | Google Play metadata, ASO copy, release notes and keyword notes (Arabic) |
| [`other-stores-en-ar.md`](other-stores-en-ar.md) | Amazon Appstore and itch.io copy in English and Arabic |
| [`privacy-policy-en.md`](privacy-policy-en.md) / [`privacy-policy-ar.md`](privacy-policy-ar.md) | Bilingual privacy policy (Markdown source) |
| [`privacy-policy-en.html`](privacy-policy-en.html) / [`privacy-policy-ar.html`](privacy-policy-ar.html) | Ready-to-host privacy policy pages (no scripts, no external assets) |
| [`data-safety-and-rating.md`](data-safety-and-rating.md) | Google Play Data Safety answers, Families notes and IARC content-rating worksheet |
| [`ASSET_GUIDE.md`](ASSET_GUIDE.md) | Icon, feature graphic, screenshot and video specifications plus screenshot plan |
| [`../DEPLOYMENT_GUIDE.md`](../DEPLOYMENT_GUIDE.md) | Build signing, phone install, Worker deployment and store upload steps |

## Before publishing — required values

The copy in this folder is ready to paste. A few values belong to your store account and
must be entered in the store console (or edited before hosting the policy):

1. **Support email** — set a real, monitored support email in Google Play Console, Amazon
   Developer Console and the itch.io page, and use the same address in your privacy policy
   if you prefer a direct address. The policy text refers to "the support email shown on
   the Zaki store listing" so it is publishable without hardcoding an address.
2. **Privacy policy URL** — host `privacy-policy-en.html` and `privacy-policy-ar.html` in
   the same folder on any HTTPS static host (for example Cloudflare Pages, GitHub Pages,
   or your own site). Use the English page URL in Google Play and Amazon; the page links
   to the Arabic version. See the hosting steps in `DEPLOYMENT_GUIDE.md`.
3. **Developer / publisher name** — use the legal developer name registered in your store
   account.
4. **Final app name and application ID** — `Zaki` and `app.zaki.pet` are the confirmed
   names for this release package. Changing either requires a rebuild and a new upload.
5. **Store screenshots and graphics** — capture/export them using `ASSET_GUIDE.md`
   (screenshots are the only store asset that cannot be produced without a device or
   emulator). Include the interactive rooms, companion, riddles/spin, Photo Booth and an
   Arabic RTL shot.
6. **Camera/photos declaration** — the app requests `CAMERA` only for Photo Booth; photos
   stay in the app private cache and leave the device only through the user-initiated
   Android share sheet. Keep the Data Safety and privacy-policy answers consistent with
   that behavior.

## Release checklist

- [x] Signed APK generated and verified (`release/zaki-1.0.0-release.apk`).
- [x] Signed AAB generated and verified (`release/zaki-1.0.0-release.aab`).
- [ ] `keystore.properties` and `zaki-release.jks` backed up somewhere safe and never
      committed (both are git-ignored).
- [ ] Cloudflare Worker deployed with at least one provider secret; smoke-tested.
- [ ] If Smart AI is wanted in the published build, rebuild with
      `zaki.aiWorkerBaseUrl=https://<your-worker>.workers.dev` in `local.properties`.
      The generated release artifacts use Classic Mode only until rebuilt with that URL.
- [ ] Privacy policy hosted over HTTPS and URL added to every store console.
- [ ] Screenshots captured in English (LTR) and Arabic (RTL), light and dark where useful.
- [ ] Google Play Data Safety and IARC content-rating forms completed from
      `data-safety-and-rating.md`.
- [ ] Target audience / Families declarations reviewed for your store account.
- [x] In-app Privacy Policy screen added behind the parental gate in Settings.
- [ ] Developer-visible AI report handling reviewed (see `data-safety-and-rating.md` §6;
      Report Response is still local-only in 1.0.0).
- [ ] Internal testing track or direct APK install tested on a physical phone.

## Copy-paste tips

- Character limits used here: Google Play title **30**, short description **80**, full
  description **4,000**, release notes **500**. All fields in this package are within
  those limits.
- Keep the Arabic text right-to-left; paste it as plain text (not reversed) into the
  console fields. File names and asset IDs stay in English.
- Do not add competitor names (for example other "Talking" pet apps) to keywords, titles
  or descriptions.
- Never write API keys or signing passwords into store listings, screenshots or docs.
