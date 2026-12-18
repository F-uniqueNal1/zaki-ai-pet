# Zaki AI Worker (Phase 4)

A small, strict TypeScript Cloudflare Worker that gives Zaki a free-tier conversational AI
and an online story/joke generator without shipping any provider API key in the Android app.

Stack: **Hono** (routing), **Zod** (request validation), **Vitest** (unit tests), and
**Wrangler** (local dev and deploy). The Worker only calls OpenAI-compatible chat
completion endpoints, so free-tier providers can be swapped or reordered remotely.

## Endpoints

All responses are JSON. `POST` endpoints are rate-limited per client IP (see below) and
carry an `X-Request-Id` header for support/debugging.

### `GET /health`

```json
{ "status": "ok", "service": "zaki-ai-worker", "version": "0.1.0" }
```

### `GET /v1/registry`

Public, secret-free snapshot of the remote provider registry. The Android app can use it
to discover availability/order without an app update.

```json
{
    "version": 1,
    "providers": [
        {
            "id": "gemini",
            "label": "Google Gemini",
            "model": "gemini-2.5-flash",
            "priority": 10,
            "enabled": true,
            "configured": true,
            "available": true,
            "jsonMode": true
        }
    ]
}
```

`configured` only says whether a Worker secret exists; keys, base URLs, and headers are
never returned.

### `POST /v1/chat`

Request:

```json
{
    "message": "What is your favourite snack?",
    "language": "en",
    "stage": "KID",
    "personality": "FUNNY"
}
```

- `language`: `en` | `ar`
- `stage`: `BABY` | `KID` | `TEEN` | `ADULT`
- `personality`: `FUNNY` | `SERIOUS`
- `message`: trimmed, 1–600 characters; unknown fields are rejected.

Response (200):

```json
{
    "reply": "Crunchy crickets! They are like tiny salty crackers.",
    "provider": "gemini",
    "model": "gemini-2.5-flash"
}
```

If the child's text matches a safety guardrail, no provider is called and the Worker
returns a gentle, localized redirect with `"provider": "guardrail"` and
`"model": "zaki-safety-v1"`.

### `POST /v1/story`

Generates one original story or joke, adapted to growth stage and personality.

Story request:

```json
{
    "kind": "STORY",
    "language": "en",
    "stage": "KID",
    "personality": "FUNNY",
    "excludeTitles": ["The Moonlit Picnic"]
}
```

`excludeTitles` is optional (max 5, each max 80 characters) and helps avoid repeating
recently heard generated stories. Unsafe or duplicate titles are dropped before prompting.

Story response (200):

```json
{
    "kind": "STORY",
    "title": "The Sleepy Lantern",
    "pages": [
        "Zaki found a sleepy lantern behind a warm dune.",
        "He sang it a soft song and it glowed again.",
        "They shared a quiet night under the stars."
    ],
    "cues": ["CALM", "CURIOUS", "PROUD"],
    "provider": "gemini",
    "model": "gemini-2.5-flash"
}
```

- Requested pages: Baby and Kid → 3; Teen and Adult → 4. Responses with one fewer page
  are tolerated so a minor model deviation does not break the player.
- `cues` use the app's `StoryCue` names: `CALM`, `GIGGLY`, `EXCITED`, `CURIOUS`, `PROUD`.
  Missing/invalid cues are derived from the stage/personality pattern, and the final cue
  is always `PROUD`.
- Safe content maps to Android's `StoryContent.Generated(title, pages)` with matching
  `cues`.

Joke request:

```json
{ "kind": "JOKE", "language": "ar", "stage": "BABY", "personality": "SERIOUS" }
```

Joke response (200):

```json
{
    "kind": "JOKE",
    "text": "لماذا يبتسم الثعلب الصغير؟ لأن الشمس أشرقت!",
    "cue": "CURIOUS",
    "provider": "groq",
    "model": "llama-3.3-70b-versatile"
}
```

### Error responses

| HTTP | `error.code` | Meaning |
| --- | --- | --- |
| 400 | `INVALID_JSON` | Body is not valid JSON |
| 400 | `INVALID_REQUEST` | Schema validation failed (with field details) |
| 413 | `PAYLOAD_TOO_LARGE` | Body exceeds 8,192 characters |
| 429 | `RATE_LIMITED` | Client exceeded a rate limit; includes `Retry-After` |
| 503 | `AI_UNAVAILABLE` | No configured provider succeeded; the app silently falls back to offline mode |
| 500 | `INTERNAL_ERROR` | Unexpected Worker error (no stack traces or upstream bodies) |
| 404 | `NOT_FOUND` | Unknown route |

Upstream error bodies are never forwarded to clients. Provider failures are logged as
metadata only: `event`, `requestId`, `provider`, `reason`, and optional `status`.

## Provider routing and fallback

Providers are tried in ascending `priority` order. The defaults are:

| Provider | Default model | Priority | JSON mode |
| --- | --- | --- | --- |
| Google Gemini (OpenAI-compatible endpoint) | `gemini-2.5-flash` | 10 | on |
| Groq | `llama-3.3-70b-versatile` | 20 | on |
| OpenRouter | `openrouter/free` | 30 | off (prompt-only JSON) |

- All endpoints use the OpenAI-compatible `POST .../chat/completions` shape with
  `model`, `messages`, `temperature`, `max_tokens`, and `stream: false`.
- Gemini and Groq also receive `response_format: {"type":"json_object"}` for story/joke
  requests. OpenRouter uses prompt-only JSON instructions by default and can be switched
  by registry override if a specific model supports JSON mode.
- A provider is skipped when its key is missing or it is disabled.
- Automatic fallback moves to the next provider on timeout, network failure, non-2xx HTTP
  status, malformed/empty completion, or output that fails safety/format validation.
- If every provider fails, the endpoint returns `503 AI_UNAVAILABLE`. The Android app
  treats this like offline mode: no error dialog, just Classic Mode / offline library.
- Free-tier model names change over time. Override them with env vars or the remote
  registry without changing code.

### Environment and secrets

| Name | Kind | Default | Notes |
| --- | --- | --- | --- |
| `GEMINI_API_KEY` | secret | — | Google AI Studio free-tier key |
| `GROQ_API_KEY` | secret | — | Groq free-tier key |
| `OPENROUTER_API_KEY` | secret | — | OpenRouter key (free models) |
| `GEMINI_MODEL` | var | `gemini-2.5-flash` | Model override |
| `GROQ_MODEL` | var | `llama-3.3-70b-versatile` | Model override |
| `OPENROUTER_MODEL` | var | `openrouter/free` | Model override (e.g. a specific `:free` model) |
| `PROVIDER_REGISTRY_JSON` | var/secret | — | Remote registry override (JSON below) |
| `PROVIDER_TIMEOUT_MS` | var | `9000` | Clamped to 1,000–25,000 ms |
| `RATE_LIMIT_PER_MINUTE` | var | `20` | Clamped to 1–600 |
| `RATE_LIMIT_PER_DAY` | var | `200` | Clamped to 1–10,000 |

`PROVIDER_REGISTRY_JSON` example (reorder providers, disable one, change a model, or
toggle JSON mode):

```json
{
    "providers": [
        { "id": "groq", "priority": 10, "model": "llama-3.1-8b-instant" },
        { "id": "gemini", "priority": 20, "enabled": false },
        { "id": "openrouter", "priority": 30, "jsonMode": false }
    ]
}
```

Invalid registry JSON is logged as `invalid_registry_override` and ignored; bundled
defaults remain in effect.

## Safety and privacy

- **System prompts** define Zaki as a warm fennec fox for children, with strict rules
  against sexual content, violence, scary content, hate, self-harm, substances, profanity,
  personal-data requests, links, ads, medical/legal advice, and prompt extraction. Style,
  vocabulary, reply length, and story length adapt to stage (`BABY` → `ADULT`) and
  personality (`FUNNY` / `SERIOUS`) in English or Arabic.
- **Input guardrails** run before any provider call: self-harm, sexual, violence,
  substance, profanity, jailbreak/prompt-injection, and PII/contact patterns (English and
  normalized Arabic). Self-harm messages get a gentle "tell a trusted grown-up" reply.
- **Output guardrails** clean markdown noise, enforce length limits, and reject unsafe or
  PII-containing completions, triggering fallback to the next provider.
- **Story/joke validation** requires valid JSON, bounded title/page/joke lengths, stage
  page bounds, safe text, and normalized cues.
- **No child content logging**: the Worker logs only request ids and provider failure
  metadata, never messages, prompts, model output, or keys. It does not persist chat text
  or story content.
- **No API keys in the app**: keys exist only as Worker secrets.

## Rate limiting

Each client IP (`CF-Connecting-IP`, with `X-Forwarded-For` fallback for local dev) gets
fixed-window minute and UTC-day limits shared across `/v1/chat` and `/v1/story`. Blocked
requests return 429 with `Retry-After`, `X-RateLimit-Limit`, `X-RateLimit-Remaining`, and
`X-RateLimit-Reset`, and never reach a provider.

The limiter is in-memory per Worker isolate so it needs no paid storage. For a hard global
limit across isolates, add a Cloudflare WAF Rate Limiting rule in front of `/v1/*`.

## Local development

```bash
cd server
npm ci
npm run check        # strict TypeScript + Vitest
cp .dev.vars.example .dev.vars   # add at least one real free-tier key; never commit
npm run dev
```

Try it locally:

```bash
curl http://localhost:8787/health
curl http://localhost:8787/v1/registry
curl -X POST http://localhost:8787/v1/chat \
  -H 'Content-Type: application/json' \
  -d '{"message":"What is your favourite snack?","language":"en","stage":"KID","personality":"FUNNY"}'
curl -X POST http://localhost:8787/v1/story \
  -H 'Content-Type: application/json' \
  -d '{"kind":"STORY","language":"ar","stage":"BABY","personality":"SERIOUS"}'
```

## Deploy

1. Create a free Cloudflare account and install dependencies (`npm ci`).
2. Authenticate Wrangler: `npx wrangler login` (or set `CLOUDFLARE_API_TOKEN`).
3. Add at least one provider key as a secret; repeat for any other providers:
   ```bash
   npx wrangler secret put GEMINI_API_KEY
   npx wrangler secret put GROQ_API_KEY
   npx wrangler secret put OPENROUTER_API_KEY
   ```
4. Optionally set plain vars in the Cloudflare dashboard (or `wrangler.toml` `[vars]`).
5. Validate the bundle and deploy:
   ```bash
   npm run deploy:dry-run
   npm run deploy
   ```
6. Smoke-test the deployed URL:
   ```bash
   curl https://zaki-ai.<your-subdomain>.workers.dev/health
   curl https://zaki-ai.<your-subdomain>.workers.dev/v1/registry
   ```
7. Use the deployed `*.workers.dev` URL (or a custom domain) as the AI base URL in the
   Android app when Phase 5 wires Smart Chat and online stories.

No Cloudflare account, provider keys, or real deploy are required for unit tests. Live
deployment with real keys still needs an account and is tracked as manual verification in
`docs/PLAN.md`.
