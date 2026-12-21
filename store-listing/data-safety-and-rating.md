# Privacy Policy Hosting, Data Safety & Content Rating Worksheet

Use this worksheet while completing Google Play Console (and the equivalent forms on
Amazon Appstore and itch.io). Store forms and policies change; always re-read the live
console wording before submitting. This is guidance, not legal advice.

## 0. Values you must supply

| Item | Value for this release |
| --- | --- |
| App name | `Zaki` (English), `زكي` (Arabic) |
| Package / application ID | `app.zaki.pet` |
| Version | `1.0.0` (versionCode `1`) |
| Category | Games > Simulation (Educational is a reasonable alternative) |
| Support email | Use a real, monitored address in every console and in the store description |
| Privacy policy URL | HTTPS URL of the hosted `privacy-policy-en.html` (English) and `privacy-policy-ar.html` (Arabic) |
| Privacy policy hosting | See `DEPLOYMENT_GUIDE.md` §6; host the files in `store-listing/` unmodified except optional support-email edits |
| Ads | No |
| Accounts / login | None; all features are available without sign-in |
| Real-money purchases | None in 1.0.0. Token packs are a $0 Free Preview; `ENABLE_PLAY_BILLING = false` |
| Bundled billing library | Google Play Billing `8.3.0` is compiled behind the disabled flag; declare the library version if Play Console asks |
| Target audience | Choose honestly (see §4); this app is designed to be family-friendly |

## 1. Google Play "App content" declarations

| Console section | Recommended answer | Notes |
| --- | --- | --- |
| Privacy policy | Enter the hosted HTTPS URL | Required even though there are no accounts. The app also has a parent-gated in-app Privacy Policy screen. |
| App access | All functionality available without special access; no instructions needed | Classic Mode and local features need no login; Smart AI is optional and gated by a parent disclosure. |
| Ads | No, app does not contain ads | No ad SDKs are included or called. |
| Content rating | Complete the IARC questionnaire; see §5 | Expected: ESRB Everyone / PEGI 3 / IARC 3+; confirm the actual certificate Play issues. |
| Target audience and content | Select age groups the app is genuinely designed for; see §4 | If any selected group is under 13, Families policy applies. |
| Financial features | None | No financial products, loans, crypto, or payment processing. Billing is inactive. |
| Health | No health features | — |
| Government apps | No | — |
| News apps | No | — |
| Data safety | See §2 | Must match the privacy policy. |
| Advertising ID | No advertising ID used | No `AD_ID` permission or ads/analytics SDK. |
| Photo/video permissions | Camera permission requested for the optional Photo Booth | Photos stay in the app private cache; they are not collected by the developer. See §3. |
| Background location | Not requested | — |
| Play Billing library declaration | If prompted, state version `8.3.0` | Library is bundled but inactive; no products configured; no purchase flow launches. |

## 2. Google Play Data Safety form

Google defines **collection** as transmitting data off the device (including by libraries),
and **sharing** as transferring collected data to a third party. Transfers to a service
provider acting only on your instructions count as collected, not shared. Ephemeral
off-device processing must still be declared, but may be hidden from the public listing if
the ephemeral standard is met.

### 2.1 Recommended "Data types" table

| Data type | Collected? | Shared? | Optional? | Purposes | Ephemeral? | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| Messages > Other in-app messages | Yes | Conditional — see below | Yes | App functionality | Conditional — see below | Typed chat message text (max 600 chars) plus language, growth stage, and personality setting; story/joke requests send language, stage, personality, request type, and up to five recent titles. |
| Audio > Voice or sound recordings | No | No | — | — | — | The app never receives, records, or stores microphone audio. Voice typing runs in the device's system speech-recognition activity. |
| Financial info | No | No | — | — | — | No real purchases in 1.0.0; no payment data enters the app. |
| Location | No | No | — | — | — | Not requested or collected. |
| Personal info (name, email, phone, address, etc.) | No | No | — | — | — | No account or profile fields. Support emails you send voluntarily are handled by your email provider and support inbox. |
| Photos and videos > Photos | No (processed on device only) | No | Optional | App functionality (Photo Booth) | — | Photo Booth opens the device camera, stores captures and temporary share copies in the app private cache, and sends an image off-device only when the user chooses another app in the Android share sheet. The developer does not receive the photo. No gallery/library access. |
| Contacts, calendar, files | No | No | — | — | — | Not requested or accessible. |
| App activity / in-app actions | No | No | — | — | — | No developer analytics SDK or server event logging. Local game progress stays on device. |
| App info and performance / crash logs | No | No | — | — | — | No crash-reporting or analytics SDK. |
| Device or other IDs | No | No | — | — | — | No advertising ID, account ID, or device identifier is attached to requests. The Worker rate limiter uses a truncated IP address transiently in memory; see §2.3. |

### 2.2 Deciding "Shared" and "Ephemeral" for chat messages

The app sends each Smart AI message through your Cloudflare Worker to an AI model
provider. Your answers must match how **you** deploy that Worker:

- **Shared = Yes (conservative default):** choose this if the configured provider is a
  third party that may use or retain inputs under its own terms (for example, some
  free-tier AI APIs use prompts to improve their services), or if you have not confirmed
  a service-provider relationship. In this case also set **Ephemeral = No** unless you
  have verified that neither Cloudflare nor the provider persists prompt content or
  request logs beyond real-time processing.
- **Shared = No, Ephemeral = Yes:** choose this only if every configured provider
  processes prompts solely on your behalf under terms that prohibit using or retaining
  them for its own purposes, and your Worker/provider logging configuration keeps
  prompts only in memory for the request. The included Worker code itself has no
  database and does not log prompt bodies, but the hosting platform and model provider
  may process request metadata or content under their own terms.
- **Shared = No, Ephemeral = No:** use if the Worker does not persist prompts but you
  cannot rule out provider logging; declare collection only and describe provider
  processing in the privacy policy.

The privacy policy in this package already discloses routing through Cloudflare and the
configured AI provider, rate limiting via a transient truncated IP address, and provider
terms. Keep the Data Safety form consistent with whichever provider setup you deploy. If
you use a provider whose terms allow training on inputs, disclose that in your privacy
policy before publishing.

### 2.3 Other Data Safety questions

| Question | Recommended answer |
| --- | --- |
| Is all data encrypted in transit? | Yes (HTTPS/TLS only; cleartext traffic is disabled). |
| Do you provide a way for users to request data deletion? | Yes or No depending on your support process — but in all cases state that local data is deleted by clearing app storage or uninstalling, and conversation history is not stored on a developer server. If you answer Yes, provide the support email or a web request page. |
| Is any collected data used for advertising or marketing? | No. |
| Is any collected data sold? | No. |
| Is any collected data required (not optional)? | No for Smart AI messages — Classic Mode works without sending anything. The rest of the app collects no user data. |
| Independent security review | No (unless you commission one). |
| Families policy commitment | Only answer Yes after completing the Families self-check in §4 and confirming the app meets current policy. |

### 2.4 What not to declare

- Do not declare microphone recordings or voice data sent off-device: the app never
  receives audio.
- Do not declare ads or analytics collection: no ad/analytics SDK is active.
- Do not claim the app "collects no data" while Smart AI is available: typed messages do
  leave the device when a parent enables Smart AI.
- Do not declare the Report Response action as a data transfer: in 1.0.0 it sets a local
  flag only.
- Do not declare Photo Booth photos as collected by the developer: they are created and
  kept on the device and are transferred only when the user picks a share target. If you
  later add cloud photo storage, a developer-operated sharing feature, or photo analytics,
  update this form and the privacy policy before shipping.

## 3. Bundled libraries and permissions audit

From the signed release manifest (verified with `aapt2 dump xmltree`):

| Permission | Source | App use |
| --- | --- | --- |
| `android.permission.INTERNET` | App manifest | Optional Smart AI HTTPS requests |
| `android.permission.CAMERA` | App manifest | Optional Photo Booth capture; runtime permission requested only when the screen is used |
| `android.permission.ACCESS_NETWORK_STATE` | Bundled AndroidX/Play libraries | Not called by app code |
| `com.android.vending.BILLING` | Google Play Billing library 8.3.0 | Billing disabled (`ENABLE_PLAY_BILLING = false`); no `BillingClient` flow starts; preview gateway only |
| `app.zaki.pet.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | AndroidX Core | Internal signature-level receiver protection |

Other merged-manifest components from libraries include `ProxyBillingActivity(V2)` and
Google Play services classes (from the billing dependency), `androidx.profileinstaller`
components, and Room's `MultiInstanceInvalidationService`. All are non-exported except the
launcher `MainActivity` and the standard AndroidX `ProfileInstallReceiver` (protected by
its library permission).

Runtime behaviour to remember:

- No location, contacts, microphone, external storage, SMS, or phone permissions are
  requested.
- `CAMERA` is requested only for the optional Photo Booth. Captures and temporary share
  copies are written to the app private cache under `shared_photos/`; the app does not read
  the existing gallery and does not upload photos to the developer or AI service. Sharing
  is user-initiated through the Android share sheet, and the chosen app handles the image
  under its own policy.
- No ad SDK and no developer analytics/telemetry calls are made.
- The inactive billing dependency pulls in Google Play services transport classes; they
  are not used for purchases or analytics by the app.
- If you later flip `ENABLE_PLAY_BILLING = true`, update the Data Safety form, Families
  declarations, privacy policy, store listings and this worksheet before shipping.

## 4. Target audience, content and Families policy self-check

Choose target age groups that honestly describe the design. Because Zaki is explicitly
"for kids and kids at heart" and uses a cute animal character, selecting only 13+ would
likely conflict with the listing's marketing. Selecting any age group under 13 triggers
Google Play Families policy requirements.

Recommended if you choose to target children: select the age bands that match your intended
audience (for example Ages 5 and under, 6–8, and 9–12; add 13+ only if you truly design
for mixed audiences). Do not select age groups just to widen distribution.

Families self-check for version 1.0.0:

- [x] No ads; no advertising SDK; no advertising ID.
- [x] Privacy policy hosted at a public HTTPS URL and linked in the store listing (host
  before submission; see `DEPLOYMENT_GUIDE.md` §6).
- [x] No account, sign-up, social features, user-to-user chat, external links, or web
  browsing. Smart AI talks to an automated character, not other people.
- [x] Parental math gate protects the Token Shop, Settings, checkout preview, and Smart AI
  settings. First-run AI disclosure requires a grown-up decision; Classic Mode is the
  offline fallback.
- [x] Safety guardrails and stage prompts exist in the Worker (guardrail replies and
  provider fallback); no automated filter is perfect, so the parent note stays explicit.
- [x] No real-money purchases in this release; token packs are $0 preview and billing is
  disabled.
- [x] No location, microphone, contacts, or external-storage access; voice typing is
  delegated to the device's speech-recognition activity. Camera access is limited to the
  optional Photo Booth and its runtime permission.
- [x] Content-rating questionnaire answers below are truthful for the shipped content.
- [x] **In-app privacy policy:** the parent-gated Settings screen links to an in-app
  Privacy Policy screen covering Smart AI, voice, camera/photos, local data, children and
  third-party services. The hosted HTTPS policy URL is still required in each store
  console.
- [ ] **Gap — developer-visible AI reporting:** Play's AI-Generated Content policy expects
  in-app reporting/flagging of offensive AI content to reach developers. In 1.0.0
  "Report Response" marks the message locally for a grown-up to check; it is not sent to
  the developer. Wire a report endpoint or another developer-visible feedback channel
  before relying on Smart AI for a Google Play launch.
- [ ] **Gap — live Smart AI:** the packaged 1.0.0 artifacts were built with an empty
  `AI_WORKER_BASE_URL` and therefore run Classic Mode only until rebuilt with your
  deployed Worker URL. Update the listing/reviewer notes to match the build you upload,
  or rebuild before submission.
- [ ] Complete Google Play's Families self-certification and target-audience form
  truthfully after reviewing the current policy text. This package is not a certification.

If you do not want Families obligations, target only 13+ and adjust the store copy to
remove child-directed positioning — but the game's content and design still need to be
truthful in the Target Audience form.

## 5. IARC content-rating questionnaire notes

Answer about the actual app. Typical answers for this release:

| Topic | Typical answer | Explanation |
| --- | --- | --- |
| Violence | No | No violence, weapons, blood, or combat. |
| Sexuality / nudity | No | None. |
| Profanity / crude humour | No | Built-in jokes are family-friendly; AI safety guardrails filter risky prompts. |
| Controlled substances | No | Feeding treats and berries are cartoon pet care, not alcohol/tobacco/drugs. |
| Gambling | No | Tokens are earned through play/care/daily gifts, the daily spin wheel, riddles/trivia and the mini-game, and are spent on cosmetic/game items. Token packs are $0 preview; no real-money wagering or paid randomized rewards. |
| User-generated content sharing | No (device share only) | Chat is private between the user and Zaki/automated AI; there are no profiles or public posts. Photo Booth can hand a framed photo to another app through the Android share sheet when the user chooses, but the app has no social network or developer-operated sharing service. |
| User location sharing | No | Location permission is not requested and location is not sent. |
| Digital purchases | No in 1.0.0 | Billing is disabled and token packs cost $0. Re-answer if you enable real purchases. |
| AI-generated content | If asked: Yes (text chat, stories, jokes, riddles, trivia) | Optional Smart AI creates text replies/stories/jokes/riddles/trivia; safety guardrails (including anti-bullying) and a local report control exist. Disclose it accurately; do not claim guaranteed moderation. |
| Misc. | No | No politics, religion, discrimination, or illegal activity. |

Do not pre-fill ratings or claim certificates in the listing. Google Play/Amazon issue
the official ratings after you submit the questionnaire.

## 6. Release-blocking gaps to address before public Google Play submission

1. Host the privacy policy over HTTPS and enter its URL in every store console. The app
   already includes a parent-gated in-app Privacy Policy screen.
2. Make AI response reports reach a developer-controlled channel if Smart AI is offered
   on Google Play, or turn off/remove online Smart AI from the build until you can.
3. If Smart AI should be live in the store build, deploy the Worker and rebuild with
   `zaki.aiWorkerBaseUrl` set; otherwise clearly describe the release as Classic Mode only.
4. Capture real screenshots and create the 512×512 icon/feature graphic using
   `ASSET_GUIDE.md`; do not upload placeholder or emulator-debug screenshots.
5. Complete manual device QA (install, care loop, multi-zone mascot interactions, room
   toys, companion, mini-game, riddles/trivia, spin/streak, shop daily special and 3D
   try-on, Photo Booth camera capture and share, trophies, stories, chat, voice effects,
   TTS, TalkBack, RTL/LTR, light/dark, 200% font scale, no crashes).
6. Confirm support email and legal developer name in every store console and update the
   hosted policy/listing if you want to print the email directly.
7. Recheck current Google Play AI-Generated Content and Families policies during review;
   they change often.
