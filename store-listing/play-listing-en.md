# Google Play Listing — English (en-US)

All fields are ready to paste into Google Play Console. Character counts are listed next to
each limit.

## Store metadata

| Play Console field | Limit | Recommended value |
| --- | --- | --- |
| App name | 30 | `Zaki: Talking Pet Fox` (21) |
| Short description | 80 | `Adopt Zaki the fennec fox! Feed, play, tell stories & chat offline.` (67) |
| Full description | 4,000 | See below (2,944 characters) |
| Release notes | 500 | See below |
| App category | — | Games > Simulation |
| Tags | up to 5 | Virtual pet, Casual, Educational, Family, Animals (choose from current console list) |
| Contact email | — | Your monitored support email |
| Privacy policy URL | — | HTTPS URL of the hosted `privacy-policy-en.html` |
| Ads | — | No, this app does not contain ads |
| In-app purchases | — | No real-money purchases in this release (preview token packs are free) |

### Alternate app names (all within 30 characters)

- `Zaki: Virtual Pet & Stories` (28)
- `Zaki: My Fennec Friend` (23)
- `Zaki – Talking Fox Game` (24)

## Short description

```text
Adopt Zaki the fennec fox! Feed, play, tell stories & chat offline.
```

## Full description

```text
Meet Zaki — a curious little fennec fox who is ready to become your new best friend!

Zaki is a warm, family-friendly virtual pet game for kids and kids at heart. Start with Baby Zaki, feed him tasty treats, play gentle games, tuck him in for a nap, and watch him grow into a clever Kid, a curious Teen and a wise Adult. Every growth stage unlocks new words, new stories, new outfits and a cozy new room.

CARE FOR YOUR FENNEC FRIEND
• Feed Zaki berries, crunchy crickets, sweet figs and golden pomegranates.
• Keep him happy and rested with playtime and naps.
• Follow his hunger, happiness and energy needs, and celebrate every growth milestone.
• Dress him in explorer outfits and decorate his home with desert, oasis, starlight and moon-palace room themes.

PLAY, COLLECT AND DISCOVER
• Zaki 3D Treat Dash: a 3D-perspective lane-runner mini-game with stage-based difficulty. Swipe to change lanes, jump or duck, collect treats and coins, and build combos to earn tokens.
• Token Shop: earn tokens from daily gifts, caring for Zaki, the mini-game and chatting. Unlock foods, outfits and room themes. Token packs are in Free Preview Mode at $0 — no real payment is taken and no account is needed.
• Story time: choose "Tell me a story" or "Tell me a joke" and enjoy Interactive Stories with expressive animations, plus built-in offline stories and jokes in English and Arabic.

TALK WITH ZAKI
• Type a message or use your device's voice typing to chat. Zaki answers out loud with playful, stage-based voice effects that can be turned off.
• Optional Smart AI creates new replies, stories and jokes after a grown-up accepts the family AI disclosure. Only message text is sent over a secure HTTPS connection; the app never records your voice.
• If Smart AI is off, the daily limit is reached, or the internet is unavailable, Zaki quietly switches to Classic Mode with offline replies — no error pop-ups.
• A math parental gate protects the Shop, Settings and AI controls. Grown-ups can turn Smart AI, fun voice effects and spoken replies on or off at any time.

BUILT FOR FAMILIES
• Full English and Arabic with right-to-left layouts.
• Light and dark themes.
• Offline-first: pet care, Zaki 3D Treat Dash, the Token Shop, offline stories and Classic Mode chat work without internet.
• No ads, no app analytics or tracking, no account sign-up and no background music.
• The app itself requests only Internet access, used for optional Smart AI.
• Conversation history stays in a separate local database that is excluded from cloud backup and device transfer.

Zaki is waiting in his warm desert den. Start your friendship today!

Parent note: Smart AI stays off until a grown-up reads and accepts the first-run disclosure. It uses a family-safe AI service with safety filters, but no automated filter is perfect — choose Classic Mode for a fully offline experience. Token packs in this release are a free preview with no real-money transactions.
```

## Release notes — What's new (500 character limit)

```text
First release of Zaki! Adopt a bilingual fennec fox virtual pet, feed and play with him, explore Interactive Stories & Jokes, play Zaki 3D Treat Dash, and chat with on-device voice effects. Optional Smart AI and new stories are protected by a parent disclosure and parental gate, with a silent Classic Mode fallback when offline. No ads, no account.
```

## ASO keyword strategy

Google Play does not have a separate keyword field; ranking comes from the app name,
short description, full description, category, tags, ratings, engagement and localization.
Use the terms naturally (avoid keyword stuffing).

| Priority | English terms to cover | Where they appear |
| --- | --- | --- |
| Primary | fennec fox, virtual pet, talking pet, pet game, kids game | App name, short description, opening paragraph, tags |
| Care & growth | feed pet, take care of pet, pet grows, baby to adult, pet shop, outfits, room themes | Care section and Play/Shop section |
| Play & stories | mini game, 3D runner, treat dash, jump and duck, stories for kids, jokes for kids, interactive stories | Play, Collect and Discover section |
| Family & offline | offline game, no ads, no wifi game, family friendly, bilingual, Arabic for kids | Built for Families section |
| Optional AI | talking AI friend, smart chat, safe AI for kids, parent controls, voice effects, text to speech | Talk with Zaki section and parent note |

**Alternate Arabic keywords:** حيوان أليف، ثعلب فنّك، لعبة أطفال، العناية بالحيوان،
قصص أطفال، ألعاب دون اتصال، ألعاب عربية، تلوين؟ — only use terms that match real features:
`حيوان أليف`, `ثعلب فنّك`, `العناية بالحيوان`, `قصص أطفال`, `ألعاب دون اتصال`,
`لعبة أطفال`, `محادثة`, `تأثيرات صوتية`, `بلا إعلانات`, `تعليمية`.

Avoid competitor or trademark terms (including other talking-pet brands) in the title,
description, tags or screenshots. Do not claim "100% safe AI", "COPPA certified", awards,
or "educational curriculum" — none of these are verified claims.

## Listing notes for the reviewer / parent

- Smart AI is optional and off until a parent accepts the first-run disclosure. The app
  works fully offline in Classic Mode with built-in chat replies, stories and jokes.
- Voice typing uses the Android system speech-recognition activity. The app does not
  request microphone permission and does not record or store audio.
- The app's own manifest declares only `INTERNET`. Bundled libraries add
  `ACCESS_NETWORK_STATE` and `com.android.vending.BILLING` to the merged release manifest
  (plus an internal AndroidX signature permission). Google Play Billing is compiled in
  but inactive (`ENABLE_PLAY_BILLING = false`), so no billing flow starts.
- Token packs show a Free Preview label at $0. No Google Play Billing products are
  configured in this build and no real payment can be made.
- No ads and no developer analytics or tracking. The inactive Play Billing library pulls
  in Google Play services transport components; the app's own code sends only typed chat
  messages and story/joke requests when Smart AI is enabled.
- Report Response currently sets a local flag on the device for a grown-up to review; no
  report content is transmitted to the developer in version 1.0.0.
