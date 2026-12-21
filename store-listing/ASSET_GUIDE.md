# Asset & Screenshot Production Guide

Everything in the store listing except the visual assets is ready to paste. This guide
explains how to produce the icon, feature graphic, screenshots and optional promo images
for Google Play, Amazon Appstore and itch.io in English and Arabic. No screenshots or
graphics are generated in this repository because they must show the real app on a
device/emulator.

## 1. Asset checklist and specifications

Create a folder `store-listing/assets/` (or keep the files locally; see §6) with:

| Asset | Size / format | Where required |
| --- | --- | --- |
| App icon | **512×512 px**, 32-bit PNG (no transparency), no rounded corners baked in | Google Play, Amazon Appstore |
| Adaptive launcher icon | Already in app (`mipmap-anydpi/ic_launcher.xml`) | Android launcher; no separate upload |
| Feature graphic (EN + AR) | **1024×500 px**, PNG or JPEG (24-bit, no alpha), ≤1 MB recommended | Google Play |
| Phone screenshots (EN + AR) | **1080×1920 px** (9:16) or **1080×2400 px** (9:20), PNG/JPEG, 2–8 per language | Google Play, Amazon, itch.io |
| Tablet screenshots (optional) | 7" / 10" landscape or portrait, e.g. 1200×1920 or 1600×2560 | Optional Google Play tablet listing |
| itch.io cover image | **630×500 px** (or 315×250), PNG/JPG | itch.io project cover |
| Promo video (optional) | 30–60 s, 1080p, YouTube/Vimeo link | Optional Google Play / Amazon |
| Privacy policy pages | HTML files already in `store-listing/` | Host and link in every store console |

Google Play accepts 2–8 phone screenshots per language/device type; upload at least 4
and aim for 6–8. Minimum dimension is 320 px and maximum is 3840 px; keep all screenshots
the same size and orientation in a set. Do not upload screenshots that include debug
overlays, the `.debug` package name, test notifications, personal data, signing keys or
internal IDs.

## 2. Brand palette and typography

Use the app's own theme tokens from `app/src/main/kotlin/app/zaki/pet/core/designsystem/theme/Color.kt`:

| Token | Hex | Suggested use |
| --- | --- | --- |
| Zaki Orange | `#F28C28` | Primary character/brand accent |
| Zaki Cream | `#FFF1D6` | Warm card/background surface |
| Zaki Brown | `#3B2A20` | Body text on cream |
| Zaki Teal | `#2F9E8F` | Secondary accent, calm UI highlights |
| Zaki Berry | `#E4572E` | Playful callout / action accent |
| Zaki Blush | `#F7A399` | Soft secondary details |
| Zaki Sand | `#FFF9F0` | Light background |
| Zaki Night | `#140F0B` | Dark background |
| Zaki Gold | `#F6C445` | Rewards, tokens, stars |
| Launcher background | `#FFE2B8` | Layered icon background |

Use the app font **Baloo Bhaijaan 2** (`app/src/main/res/font/baloo_bhaijaan_2.ttf`) for
overlay captions if appropriate. Keep body text high-contrast and at least 24 px tall on
1080-wide screenshots. Arabic text must be rendered by a proper RTL-aware editor
(Figma, Canva, Android Studio, Inkscape/Pango, etc.) so letters join correctly and
punctuation stays on the right; never reverse Arabic strings manually.

## 3. App icon

The adaptive launcher icon already exists:

- Foreground: `app/src/main/res/drawable/ic_launcher_foreground.xml`
- Background colour: `#FFE2B8` (`ic_launcher_background` in `colors.xml`)
- Monochrome layer: `app/src/main/res/drawable/ic_launcher_monochrome.xml`
- Adaptive descriptor: `app/src/main/res/mipmap-anydpi/ic_launcher.xml`

To export the 512×512 store icon:

1. Open the project in Android Studio and open `ic_launcher_foreground.xml` in the
   vector preview, or render the vector with Inkscape/CairoSVG. Use a square canvas with
   the `#FFE2B8` background and the fox head centered, keeping the original safe-zone
   proportions (the foreground artwork is already scaled to sit within the adaptive icon
   safe area).
2. Export a **512×512 PNG** with no rounded corners and no transparency
   (`store-listing/assets/icon-512.png`).
3. Check at 48 px and 512 px: ears, eyes and muzzle must remain recognizable; no text in
   the icon; no gradient banding; no outer white border.
4. Use the same icon everywhere (Play, Amazon, itch.io avatar/cover, social posts) for
   brand consistency.

Do not replace the icon with a screenshot of the home screen; Google Play expects a
clean app icon on a solid or illustrated background.

## 4. Feature graphic (Google Play, 1024×500)

Make one English and one Arabic version:

- **Canvas:** 1024×500 px, PNG or JPEG, no transparency, RGB.
- **Composition:** warm desert dawn/dusk gradient or cream/sand background, Zaki fox
  illustration or app icon artwork on one side, large wordmark and a short line on the
  other. Keep logo and text ≥40 px from the edges; Play crops the graphic on some
  layouts, so keep the focal content within a central safe area.
- **English copy ideas:** `Zaki` + `Your talking fennec friend` or
  `Feed. Play. Story time.`
- **Arabic copy ideas:** `زكي` + `صديقك الثعلب المتكلم` or `أطعمه، العب معه، واستمع لحكاياته`
  (right-to-left layout: artwork on the right if it matches the text flow).
- **Do not include:** competitor names/logos, fake awards/ratings, "100% safe AI",
  "COPPA certified", pricing claims about real purchases, QR codes, or tiny unreadable
  UI text.
- Save as `feature-graphic-en-1024x500.png` and `feature-graphic-ar-1024x500.png`.

## 5. Screenshot shot list

Capture from the **release** APK (`release/zaki-1.0.0-release.apk`) or a release build
with the same UI, not the debug build. Capture both languages and at least one light/dark
pair. Recommended 8-shot story per language:

| # | Screen / moment | What to show | Why it sells the app |
| --- | --- | --- | --- |
| 1 | Home — pet care | Zaki (Baby or Kid stage) in a cozy themed room with hunger/happiness/energy visible and a topped-up treat button | Hero shot; instantly communicates virtual pet care |
| 2 | Interactive room play | Living Room basketball hoop or drum kit mid-reaction, or Kitchen food flying toward Zaki's open mouth | Shows the 3D rooms are playable, not just backgrounds |
| 3 | Companion & growth | Zaki with his Tiny Pet Companion, plus a growth-stage badge or Baby → Kid → Teen → Adult timeline | Shows progression, personality and the evolving companion |
| 4 | Market — daily special & 3D try-on | Token balance, Daily Special discount, an outfit/room in the live 3D preview, and a Free Preview token pack marked $0 | Shows customization, honest free-preview monetization and the daily deal |
| 5 | Zaki 3D Treat Dash gameplay | Mid-run with perspective lanes, 3D treats/coins/obstacles and score/combo HUD visible | Shows active 3D mini-game fun |
| 6 | Riddles, trivia or daily spin | A riddle/trivia question with answer choices, or the prize wheel and 7-day streak card | Shows fresh daily challenges and token rewards |
| 7 | Photo Booth | Framed Zaki photo preview with Take/Retake/Share actions (use the Zaki frame, not a real child's face) | Shows the camera feature and native sharing |
| 8 | Parent trust / Arabic RTL | First-run AI disclosure, parent-gated Privacy Policy screen, or Arabic home/chat in RTL layout | Builds parent trust and demonstrates localization; use the Arabic RTL shot for the Arabic listing |

Additional alternates: Achievement Trophies shelf, Bedroom night lamp with Zzz, Bathroom bubbles/shower splash, and a Smart AI chat screenshot only if the uploaded build actually has a deployed Worker URL.

You can also capture a dark-mode variant for the listing gallery or feature graphic.
Do not show empty placeholder states, error dialogs, the parental-gate answer, debug
menus, or a chat message containing real personal information.

### 5.1 Capture steps on a physical phone

1. Enable Developer options and USB debugging, then connect the phone:
   `adb devices`.
2. Install the signed release APK:
   `adb install -r release/zaki-1.0.0-release.apk`.
3. Set the phone language to English (United States) for EN shots, then العربية for AR
   shots (System Settings > Languages). Use the app's language selector if available.
4. Set screen brightness high, hide personal notifications (Do Not Disturb), and enable
   demo mode or a clean status bar:
   ```bash
   adb shell settings put global sysui_demo_allowed 1
   adb shell am broadcast -a com.android.systemui.demo -e command enter
   adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0900
   adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
   adb shell am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4 -e mobile show -e datatype none
   adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
   ```
   Exit demo mode later with
   `adb shell am broadcast -a com.android.systemui.demo -e command exit`.
5. Play to the desired state (feed Zaki, unlock an outfit if testing locally, start a
   mini-game, open a story, solve a riddle, spin the wheel, visit Photo Booth). Never edit
   the APK or fake UI for screenshots. For Photo Booth, grant the camera permission when
   prompted and use the framed Zaki preview; do not photograph a real child or include
   personal photos.
6. Capture each screen:
   ```bash
   mkdir -p store-listing/assets/screenshots/en store-listing/assets/screenshots/ar
   adb exec-out screencap -p > store-listing/assets/screenshots/en/01-home.png
   ```
   Repeat for `02-growth.png` … `08-rtl-chat.png` (use `ar/` for Arabic).
7. Crop/scale to a consistent 1080×1920 or 1080×2400 frame without distorting the UI.
   If you add marketing captions, place them in a dedicated band outside the core UI and
   keep them truthful and readable in both LTR and RTL.
8. Verify each PNG opens cleanly, contains no personal notifications, and matches the
   language of the listing it will be uploaded to.

If you later deploy the Worker and rebuild with Smart AI active, you may add a Smart AI
chat screenshot; label it accurately and do not imply that AI is always on. The packaged
1.0.0 artifacts currently run Classic Mode only.

## 6. Amazon Appstore and itch.io extras

- **Amazon Appstore:** upload the signed APK; icon 512×512 PNG; at least three phone
  screenshots per language (reuse the Play set); optional promo image. Keep the short
  blurb in `other-stores-en-ar.md`. Amazon may ask for permission explanations — use the
  merged-manifest wording from `data-safety-and-rating.md` §3.
- **itch.io:** project cover 630×500 px (or 315×250) with Zaki artwork and the wordmark
  `Zaki` / `زكي`; upload the signed APK as the Android download (never the AAB or
  keystore); add 3–8 screenshots per language; use the copy from
  `other-stores-en-ar.md`. Set pricing to Free / no payments unless you intentionally
  configure paid downloads.
- **Naming convention for local exports:** `icon-512.png`,
  `feature-graphic-en-1024x500.png`, `feature-graphic-ar-1024x500.png`,
  `screenshots/en/01-home.png`, `screenshots/ar/01-home.png`,
  `itch-cover-630x500.png`.

## 7. Asset QA checklist

- [ ] Icon exported at 512×512 PNG, no alpha/rounded corners, recognizable at 48 px.
- [ ] Feature graphic 1024×500 PNG/JPEG for EN and AR; text inside safe margins; Arabic
      reads right-to-left and letters are joined; no fake ratings/awards/badges.
- [ ] 6–8 screenshots per language from the release build; two languages and RTL verified.
- [ ] No debug UI, personal data, math-gate answer, API keys, emails, or dev URLs visible.
- [ ] All claims in captions match the shipped build (four interactive rooms, companion,
      Classic Mode offline, $0 preview token packs, optional Smart AI only after parent
      acceptance).
- [ ] Files named consistently; no keystore, `keystore.properties`, `.dev.vars`, or mapping
      files placed in `store-listing/assets/`.
