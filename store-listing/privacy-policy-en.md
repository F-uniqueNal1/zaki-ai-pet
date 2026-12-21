# Privacy Policy — Zaki: Talking Pet Fox

**Effective date:** December 21, 2026
**App:** Zaki: Talking Pet Fox (`app.zaki.pet`), version 1.0.0
**Platform:** Android 8.0 and newer
**Contact:** the support email shown on the official Zaki store listing

> **Arabic version:** [سياسة الخصوصية بالعربية](privacy-policy-ar.html)

## At a glance

- Zaki is a family-friendly, offline-first virtual pet game. Pet care, the mini-game,
  the Token Shop, built-in stories and jokes, and Classic Mode chat work without an
  internet connection.
- There are **no accounts, no ads, no developer analytics, and no tracking**.
- Optional **Smart AI** is off until a grown-up reviews and accepts the first-run
  disclosure. When it is on, only the **text of the message you send** (plus language,
  Zaki's growth stage, and personality setting) is sent over HTTPS to Zaki's AI service.
- The app **never records or stores your voice**. Voice typing uses your device's system
  speech-recognition service; spoken replies and voice effects are generated on the
  device.
- The optional **Photo Booth** uses your camera only when you open it and grant
  permission. Photos stay in the app's private cache and leave the device only when you
  choose to share them through Android's share sheet.
- In this release, token packs are a **Free Preview at $0**. No real-money purchases are
  processed and no payment information is collected.

## 1. Information stored on your device

Zaki stores the following information locally in the app's private storage:

- Pet progress and care state (hunger, happiness, energy, growth stage), token balance,
  unlocked items, outfits, room themes, and mini-game progress.
- App settings and preferences (language, theme, sound effects, haptics, personality,
  parental-gate choices, AI disclosure acceptance, Smart AI, voice effects, and spoken
  replies).
- Chat history, including messages you type and replies from Zaki (Smart AI or Classic
  Mode), stored in a separate local database named `zaki-ai.db`. A "Report Response"
  action only sets a local flag on that message so a grown-up can review it on the
  device. This release does **not** transmit reports to the developer.
- A local count of Smart AI replies used today to enforce the daily limit.
- Photos you take in Photo Booth, and temporary share copies, stored in the app's private
  cache under `shared_photos/`. Zaki does not upload these files to the developer or AI
  service. Android may clear cached files when storage is low, and clearing app storage or
  uninstalling the app removes them.

The chat database (`zaki-ai.db` and its sidecar files) and the `ai/` app file folder are
excluded from Android cloud backup and device-to-device transfer. Other local game data
and settings may be included in your device's standard Android backup if you have
backup enabled. You can delete all locally stored data at any time by uninstalling the
app or clearing its storage in Android Settings.

## 2. Optional Smart AI

Smart AI is an optional feature that lets Zaki answer messages and create new stories
and jokes. It is not active until a grown-up reads and accepts the first-run AI
disclosure. A grown-up can turn Smart AI on or off at any time from the parent-gated AI
settings on the Chat screen. When Smart AI is off, when the daily reply limit is
reached, or when the service cannot be reached, Zaki quietly switches to Classic Mode
and uses built-in replies, stories, and jokes on the device.

When Smart AI is active:

- **What is sent for chat:** the text of the message you send (up to 600 characters),
  the app language, Zaki's current growth stage, and the selected personality setting.
  A request does not include your prior conversation history, your name, your account
  (there is no account), your contact list, your location, or a device advertising ID.
- **What is sent for stories and jokes:** the request type (story or joke), the app
  language, Zaki's growth stage, the personality setting, and up to five recently shown
  story titles so the service can avoid repeating them.
- **How it is routed:** requests go over HTTPS (TLS) to a Cloudflare Worker operated by
  the developer or by whoever deploys Zaki's AI service. The Worker forwards the request
  to the AI model provider configured by the operator. The included Worker supports
  Google Gemini, Groq, and OpenRouter. Provider API keys are stored as Worker secrets and
  are never included in the app.
- **Retention:** Zaki's Worker application code does not keep a user database or
  intentionally store chat messages. To prevent abuse, the Worker keeps a truncated
  client IP address in short-lived in-memory rate-limit counters that are not written to
  persistent storage. Cloudflare, as the hosting provider, and the configured AI
  provider may process request content and metadata (such as IP address and request
  time) to deliver and secure the service under their own terms and privacy policies.
  The app stores the conversation history only on your device.
- **Voice data:** audio is never sent to Zaki's AI service.

You should not type sensitive personal information into chat. If you choose to include
personal information in a Smart AI message, that text is transmitted to generate a reply
and is saved in your local chat history as described above.

## 3. Voice, speech, and audio

- **Voice typing:** the microphone button opens Android's system speech-recognition
  activity (`RecognizerIntent`). The app does not request the `RECORD_AUDIO` permission
  and does not receive, record, or store audio. Your device's speech-recognition service
  (for example, the speech service selected in Android settings) handles the audio
  according to its own terms and settings.
- **Spoken replies:** Zaki uses Android's on-device text-to-speech (TTS) engine, with
  optional playful pitch and formant voice effects computed on the device. You can turn
  spoken replies and voice effects on or off in the parent-gated AI settings.
- **No background music:** the app only plays short sound effects and spoken replies.

## 4. Camera and photos

Photo Booth is optional. When you first take a photo, Android asks for camera permission
if it has not already been granted. If you decline, the rest of the app still works and you can
enable the permission later in Android Settings.

- **How capture works:** Zaki opens your device's camera app to take the picture. The app
  receives only the photo you approve for the Zaki frame; it does not browse or read your
  existing gallery or photo library.
- **Where photos are stored:** the captured image and a temporary JPEG created for sharing
  are stored in the app's private cache under `shared_photos/`. They are not uploaded to
  the developer, Zaki's AI service, or any analytics service.
- **Sharing:** when you tap Share, Android's system share sheet lets you choose another
  app. That app receives the image and handles it under its own privacy policy. Zaki does
  not choose a recipient or post the photo anywhere.
- **Deleting photos:** clear the app's storage in Android Settings or uninstall the app to
  remove its cached photos. Android may also clear cache files automatically.

## 5. Permissions and bundled libraries

The app's own manifest declares:

- `android.permission.INTERNET` — used to contact Zaki's AI service over HTTPS when Smart
  AI is active. Cleartext HTTP traffic is disabled.
- `android.permission.CAMERA` — requested only when you take a photo in Photo Booth, to
  capture it with the device camera. The app does not access the camera in the background.

Android libraries bundled into the release package add these permissions to the merged
manifest:

- `android.permission.ACCESS_NETWORK_STATE` — a normal permission from bundled AndroidX
  and Google Play libraries.
- `com.android.vending.BILLING` — added by the Google Play Billing library.
- `app.zaki.pet.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` — an internal signature-level
  permission from AndroidX.

About billing and libraries in this release:

- Google Play Billing is compiled into the app behind a disabled build flag
  (`ENABLE_PLAY_BILLING = false`). The app uses a Free Preview billing gateway, token
  packs cost $0, no billing flow is started, no real purchase can be made, and no
  payment or financial information is collected.
- The app does not include advertising SDKs and does not send developer analytics,
  crash reports, or usage tracking. The bundled Google Play Billing library brings in
  Google Play services transport components, but billing is inactive in this release.
- Zaki does not request location, contacts, microphone, external storage, phone, SMS, or
  calendar permissions.

## 6. What we do not do

- We do not require or offer user accounts, sign-in, or profiles.
- We do not show ads or use advertising identifiers.
- We do not sell personal information.
- We do not use chat messages for advertising or build user profiles.
- We do not collect precise or approximate location.
- We do not upload camera photos or use them for advertising, analytics, or AI training.

If you email support, we receive your email address and whatever you include in your
message, and we use it only to respond to you.

## 7. Children's privacy

Zaki is designed to be family-friendly. We do not knowingly collect personal information
from children: there is no account, sign-up, name, email, or phone number field, and the
app does not ask for a child's personal details. Smart AI requires a grown-up to accept
the first-run disclosure and is protected by a parental math gate in settings. Classic
Mode works fully offline with built-in content.

Because a child could type personal information into the chat box, parents and guardians
should supervise chat use, keep Smart AI turned off if they prefer a fully offline
experience, and remind children not to share names, addresses, school names, phone
numbers, or other private details. Photo Booth capture and sharing should also be
supervised by a grown-up; avoid photographing other people without their consent. If you believe a child has sent personal information
to us through Smart AI or email, please contact us using the support email on the store
listing so we can help.

## 8. Security

Smart AI traffic uses HTTPS with cleartext traffic disabled. Provider API keys exist only
as server-side Worker secrets, not in the app. Release builds enable code minification and
resource shrinking. Local app data, including Photo Booth images in the private cache, is
stored in Android's app sandbox. No method of
transmission or storage is completely secure, so please avoid entering sensitive personal
information.

## 9. Changes to this policy

We may update this policy if the app's features or data practices change. We will update
the effective date above and, where appropriate, provide notice in the app or on the store
listing. Material changes will apply prospectively.

## 10. Contact

Questions or requests about privacy can be sent to the support email shown on the official
Zaki store listing (Google Play, Amazon Appstore, or itch.io).
