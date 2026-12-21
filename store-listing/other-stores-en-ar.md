# Amazon Appstore & itch.io Listings (English & Arabic)

Both stores distribute the **signed APK**, not the AAB. Use
`release/zaki-1.0.0-release.apk` (or
`app/build/outputs/apk/release/app-release.apk`) and the privacy policy hosted from
`privacy-policy-en.html` / `privacy-policy-ar.html`.

---

## Amazon Appstore

### English (en-US)

- **App title:** `Zaki: Talking Pet Fox`
- **Short blurb (about 180 characters or fewer):**

```text
Adopt Zaki, a bilingual fennec fox virtual pet! Feed, play, explore 3D rooms, solve riddles, take photos, and chat offline or with optional parent-controlled Smart AI.
```

- **Full description:** Use the English full description in `play-listing-en.md`.
- **Keywords / search terms:** `fennec fox`, `virtual pet`, `talking pet`, `pet care`,
  `kids game`, `family game`, `offline game`, `stories for kids`, `jokes`,
  `mini game`, `riddles`, `trivia`, `photo booth`, `daily rewards`,
  `Arabic for kids`, `bilingual`, `voice effects`, `parent controls`
- **Category:** Games > Simulation (or Educational)
- **Price:** Free
- **In-app purchases:** None in this release (`ENABLE_PLAY_BILLING = false`; token packs are
  a $0 preview)
- **Ads:** None
- **Content rating:** Complete the Amazon content questionnaire truthfully; expected
  Everyone / all ages (no violence, sex, profanity, drugs, gambling, ads or external links
  to social features).
- **Privacy policy URL:** hosted HTTPS URL of `privacy-policy-en.html`
- **Permissions explanation (if prompted):** the app manifest declares `INTERNET`, used
  to contact Zaki's AI service when Smart AI is enabled, and `CAMERA`, requested only when
  the user takes a photo in Photo Booth. Photos stay in the app private cache and are shared only
  through the user-initiated Android share sheet. The merged release manifest also
  contains `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING` from the bundled
  (inactive) Play Billing library.
- **Upload:** signed APK (`release/zaki-1.0.0-release.apk`), 512×512 app icon, at least
  three phone screenshots captured per `ASSET_GUIDE.md`, optional promo graphic. Confirm
  current Amazon Console limits at upload time.

### العربية (ar)

- **عنوان التطبيق:** `زكي: حيوانك الأليف المتكلم`
- **وصف قصير (حوالي 180 حرفًا أو أقل):**

```text
تبنَّ زكي، ثعلب فنّك أليف ثنائي اللغة! أطعمه والعب معه واستكشف الغرف ثلاثية الأبعاد وحل الألغاز والتقط الصور وتحدّث معه دون اتصال أو مع ذكاء اصطناعي اختياري.
```

- **الوصف الكامل:** استخدم الوصف العربي الكامل من `play-listing-ar.md`.
- **الكلمات المفتاحية:** `ثعلب فنّك`، `حيوان أليف`، `لعبة أطفال`، `العناية بالحيوان`،
  `قصص أطفال`، `نكت أطفال`، `ألغاز`، `معلومات عامة`، `استوديو صور`، `جوائز`،
  `لعبة دون اتصال`، `ثنائي اللغة`، `تأثيرات صوتية`، `تحكم الوالدين`، `ألعاب عربية`
- **التصنيف:** الألعاب > المحاكاة (أو تعليمي)
- **السعر:** مجاني
- **المشتريات داخل التطبيق:** لا يوجد في هذا الإصدار (حزم الرموز معاينة مجانية)
- **الإعلانات:** لا يوجد
- **التصنيف العمري:** أكمل استبيان المحتوى في Amazon بصدق؛ المتوقع مناسب لجميع الأعمار
  (لا عنف أو محتوى جنسي أو ألفاظ نابية أو مخدرات أو قمار أو إعلانات).
- **سياسة الخصوصية:** رابط HTTPS لصفحة `privacy-policy-ar.html` المستضافة.
- **الرفع:** ملف APK الموقّع، وأيقونة 512×512، وثلاث لقطات شاشة على الأقل وفق
  `ASSET_GUIDE.md`.

---

## itch.io

### Page setup

| Field | Suggested value |
| --- | --- |
| Title | `Zaki: Talking Pet Fox` |
| Tagline | `Adopt a bilingual fennec fox virtual pet — feed, play, stories, jokes and gentle chat.` |
| Project URL slug | `zaki-talking-pet` (or your preferred slug) |
| Classification | Game |
| Kind of project | Downloadable (Android APK) |
| Genre | Simulation (or Educational) |
| Platform | Android |
| Pricing | Free (or "No payments" / $0; do not enable paid downloads unless you intend to sell) |
| Tags | `virtual-pet`, `fennec-fox`, `kids`, `family`, `arabic`, `bilingual`, `casual`, `story`, `cute`, `android`, `offline` |

- **Project description (EN):** Paste the English full description from
  `play-listing-en.md`. itch.io renders plain text with line breaks; convert the section
  headings to Markdown `###` headings and the bullet lines will render as lists.
- **Project description (AR):** Paste the Arabic full description from
  `play-listing-ar.md`. Add a line at the top of the Arabic section:
  `اللغة العربية — من اليمين إلى اليسار`. itch.io handles RTL text inside paragraphs; check
  the preview before publishing.
- **Uploads:** upload the signed APK as the Android download. Do not upload the AAB, the
  keystore, `keystore.properties`, or any provider/Worker secrets.
- **Cover image:** 630×500 px PNG or JPG (a 2× 315×250 layout also works). Use a warm
  desert scene with Zaki and the wordmark `Zaki` (or `زكي`); keep text inside the central
  safe area.
- **Screenshots:** 3–8 images, 1080×1920 or similar 9:16 PNG/JPEG, English and Arabic
  sets; see `ASSET_GUIDE.md` for the shot list.
- **Release notes / status:** `1.0.0 — Four interactive 3D rooms, Tiny Pet Companion,
  daily spin, riddles/trivia, Photo Booth, trophies, daily shop deals and 3D try-on.
  Classic Mode works offline; Smart AI is optional and parent-controlled.`
- **Privacy / support:** Add the hosted privacy policy URL and support email in the
  page's description or community links. The app also includes a parent-gated in-app
  Privacy Policy screen.

### Arabic blurb for itch.io / Amazon

```text
زكي: حيوانك الأليف المتكلم — تبنَّ ثعلب فنّك صغيرًا وشاهده يكبر مع العناية واللعب والغرف ثلاثية الأبعاد والألغاز والصور والحكايات والنكت. ثنائي اللغة، يعمل دون اتصال، بلا إعلانات، مع ذكاء اصطناعي اختياري يتحكم به الوالدون.
```

### Asset sizes for itch.io and Amazon

See `ASSET_GUIDE.md` for the shared capture/export workflow, brand palette, icon and cover
guidance. Store dashboards update their image limits from time to time — if a console
shows a different target size, export a resized copy at the same aspect ratio.
