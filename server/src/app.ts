import { Hono } from "hono";
import { createMiddleware } from "hono/factory";
import type { Context } from "hono";
import { z } from "zod";
import type { Env } from "./env";
import { buildChatSystemPrompt, buildJokePrompt, buildRiddlePrompt, buildStoryPrompt } from "./prompts";
import { generateWithFallback } from "./providers";
import type { FetchLike } from "./providers";
import { FixedWindowRateLimiter } from "./rateLimit";
import type { RateLimitPolicy } from "./rateLimit";
import { publicRegistry, resolveConfig } from "./registry";
import { parseChatOutput, parseJokeOutput, parseRiddleOutput, parseStoryOutput } from "./responses";
import {
    GUARDRAIL_MODEL,
    GUARDRAIL_PROVIDER,
    detectUnsafe,
    safeChatReply,
    sanitizeExcludedTitles,
} from "./safety";
import {
    chatRequestSchema,
    riddleRequestSchema,
    storyRequestSchema,
} from "./schemas";
import type {
    ChatResponse,
    GeneratedJokeResponse,
    GeneratedRiddleResponse,
    GeneratedStoryResponse,
} from "./schemas";

export const SERVICE_NAME = "zaki-ai-worker";
export const SERVICE_VERSION = "0.1.0";

const MAX_BODY_CHARS = 8_192;
const AI_UNAVAILABLE_MESSAGE = "Smart AI is resting right now. Please try again soon.";
const CHAT_MAX_TOKENS = 450;
const CHAT_TEMPERATURE = 0.75;
const STORY_MAX_TOKENS = 900;
const STORY_TEMPERATURE = 0.85;
const JOKE_MAX_TOKENS = 220;
const JOKE_TEMPERATURE = 0.85;
const RIDDLE_MAX_TOKENS = 320;
const RIDDLE_TEMPERATURE = 0.8;
const MAX_RIDDLE_ATTEMPTS = 2;

type ErrorCode =
    | "INVALID_JSON"
    | "INVALID_REQUEST"
    | "PAYLOAD_TOO_LARGE"
    | "RATE_LIMITED"
    | "NOT_FOUND"
    | "AI_UNAVAILABLE"
    | "INTERNAL_ERROR";

interface ErrorBody {
    readonly error: {
        readonly code: ErrorCode;
        readonly message: string;
        readonly details?: readonly { readonly path: string; readonly message: string }[];
    };
}

interface AppEnv {
    Bindings: Env;
    Variables: {
        requestId: string;
    };
}

export interface AppDependencies {
    /** Override for unit tests; defaults to global fetch. */
    readonly fetchImpl?: FetchLike;
    /** Injectable clock for deterministic rate-limit tests. */
    readonly now?: () => number;
}

type ValidatedBody<T> =
    | { readonly ok: true; readonly data: T }
    | { readonly ok: false; readonly response: Response };

function errorBody(
    code: ErrorCode,
    message: string,
    details?: readonly { readonly path: string; readonly message: string }[]
): ErrorBody {
    return {
        error: {
            code,
            message,
            ...(details !== undefined && details.length > 0 ? { details } : {}),
        },
    };
}

export function createApp(deps: AppDependencies = {}): Hono<AppEnv> {
    const app = new Hono<AppEnv>();
    const fetchImpl: FetchLike = deps.fetchImpl ?? ((url, init) => fetch(url, init));
    const now = deps.now ?? (() => Date.now());
    const limiters = new Map<string, FixedWindowRateLimiter>();

    const limiterFor = (policy: RateLimitPolicy): FixedWindowRateLimiter => {
        const key = `${policy.perMinute}:${policy.perDay}`;
        let limiter = limiters.get(key);
        if (limiter === undefined) {
            limiter = new FixedWindowRateLimiter(policy, now);
            limiters.set(key, limiter);
        }
        return limiter;
    };

    app.use("*", async (c, next) => {
        const requestId = crypto.randomUUID();
        c.set("requestId", requestId);
        c.header("X-Request-Id", requestId);
        c.header("X-Content-Type-Options", "nosniff");
        c.header("Referrer-Policy", "no-referrer");
        c.header("Cache-Control", "no-store");
        await next();
    });

    const rateLimit = createMiddleware<AppEnv>(async (c, next) => {
        const config = resolveConfig(c.env);
        const decision = limiterFor(config.rateLimits).check(clientId(c.req.raw));
        c.header("X-RateLimit-Limit", String(decision.limit));
        c.header("X-RateLimit-Remaining", String(decision.remaining));
        c.header("X-RateLimit-Reset", String(decision.resetAtEpochSeconds));
        if (!decision.allowed) {
            c.header("Retry-After", String(decision.retryAfterSeconds));
            return c.json(
                errorBody("RATE_LIMITED", "Too many requests. Please try again soon."),
                429
            );
        }
        await next();
    });

    app.get("/health", (c) =>
        c.json({ status: "ok", service: SERVICE_NAME, version: SERVICE_VERSION })
    );

    app.get("/v1/registry", (c) => {
        const config = resolveConfig(c.env);
        c.header("Cache-Control", "public, max-age=60");
        return c.json(publicRegistry(config));
    });

    app.post("/v1/chat", rateLimit, async (c) => {
        const parsed = await readValidated(c, chatRequestSchema);
        if (!parsed.ok) return parsed.response;
        const request = parsed.data;

        const guardrail = detectUnsafe(request.message);
        if (guardrail !== null) {
            const body: ChatResponse = {
                reply: safeChatReply(guardrail, request.language),
                provider: GUARDRAIL_PROVIDER,
                model: GUARDRAIL_MODEL,
            };
            return c.json(body, 200);
        }

        const config = resolveConfig(c.env);
        const generated = await generateWithFallback(
            config,
            {
                systemPrompt: buildChatSystemPrompt(request),
                userPrompt: request.message,
                maxTokens: CHAT_MAX_TOKENS,
                temperature: CHAT_TEMPERATURE,
                jsonMode: false,
            },
            parseChatOutput,
            fetchImpl,
            c.get("requestId")
        );
        if (generated === null) {
            return c.json(errorBody("AI_UNAVAILABLE", AI_UNAVAILABLE_MESSAGE), 503);
        }
        const body: ChatResponse = {
            reply: generated.value,
            provider: generated.provider,
            model: generated.model,
        };
        return c.json(body, 200);
    });

    app.post("/v1/story", rateLimit, async (c) => {
        const parsed = await readValidated(c, storyRequestSchema);
        if (!parsed.ok) return parsed.response;
        const request = parsed.data;
        const config = resolveConfig(c.env);
        const requestId = c.get("requestId");

        if (request.kind === "JOKE") {
            const prompt = buildJokePrompt(request);
            const generated = await generateWithFallback(
                config,
                {
                    systemPrompt: prompt.systemPrompt,
                    userPrompt: prompt.userPrompt,
                    maxTokens: JOKE_MAX_TOKENS,
                    temperature: JOKE_TEMPERATURE,
                    jsonMode: true,
                },
                (raw) => parseJokeOutput(raw, request.personality),
                fetchImpl,
                requestId
            );
            if (generated === null) {
                return c.json(errorBody("AI_UNAVAILABLE", AI_UNAVAILABLE_MESSAGE), 503);
            }
            const body: GeneratedJokeResponse = {
                kind: "JOKE",
                text: generated.value.text,
                cue: generated.value.cue,
                provider: generated.provider,
                model: generated.model,
            };
            return c.json(body, 200);
        }

        const excludeTitles = sanitizeExcludedTitles(request.excludeTitles);
        const prompt = buildStoryPrompt(request, excludeTitles);
        const generated = await generateWithFallback(
            config,
            {
                systemPrompt: prompt.systemPrompt,
                userPrompt: prompt.userPrompt,
                maxTokens: STORY_MAX_TOKENS,
                temperature: STORY_TEMPERATURE,
                jsonMode: true,
            },
            (raw) => parseStoryOutput(raw, request.stage, request.personality),
            fetchImpl,
            requestId
        );
        if (generated === null) {
            return c.json(errorBody("AI_UNAVAILABLE", AI_UNAVAILABLE_MESSAGE), 503);
        }
        const body: GeneratedStoryResponse = {
            kind: "STORY",
            title: generated.value.title,
            pages: generated.value.pages,
            cues: generated.value.cues,
            provider: generated.provider,
            model: generated.model,
        };
        return c.json(body, 200);
    });

    app.post("/v1/riddle", rateLimit, async (c) => {
        const parsed = await readValidated(c, riddleRequestSchema);
        if (!parsed.ok) return parsed.response;
        const request = parsed.data;
        const config = resolveConfig(c.env);
        const requestId = c.get("requestId");
        const prompt = buildRiddlePrompt(request);

        for (let attempt = 0; attempt < MAX_RIDDLE_ATTEMPTS; attempt += 1) {
            const generated = await generateWithFallback(
                config,
                {
                    systemPrompt: prompt.systemPrompt,
                    userPrompt: prompt.userPrompt,
                    maxTokens: RIDDLE_MAX_TOKENS,
                    temperature: RIDDLE_TEMPERATURE,
                    jsonMode: true,
                },
                (raw) => parseRiddleOutput(raw, request.category),
                fetchImpl,
                requestId
            );
            if (generated === null) {
                return c.json(errorBody("AI_UNAVAILABLE", AI_UNAVAILABLE_MESSAGE), 503);
            }
            const body: GeneratedRiddleResponse = {
                kind: "RIDDLE",
                question: generated.value.question,
                options: generated.value.options,
                answerIndex: generated.value.answerIndex,
                provider: generated.provider,
                model: generated.model,
            };
            return c.json(body, 200);
        }
        return c.json(errorBody("AI_UNAVAILABLE", AI_UNAVAILABLE_MESSAGE), 503);
    });

    app.notFound((c) => c.json(errorBody("NOT_FOUND", "Route not found."), 404));

    app.onError((error, c) => {
        console.error(
            JSON.stringify({
                event: "unhandled_error",
                requestId: c.get("requestId"),
                name: error instanceof Error ? error.name : "unknown",
            })
        );
        return c.json(errorBody("INTERNAL_ERROR", "Something went wrong."), 500);
    });

    return app;
}

function clientId(request: Request): string {
    const connectingIp = request.headers.get("CF-Connecting-IP")?.trim();
    if (connectingIp !== undefined && connectingIp.length > 0) {
        return connectingIp.slice(0, 64);
    }
    const forwarded = request.headers.get("X-Forwarded-For")?.split(",")[0]?.trim();
    if (forwarded !== undefined && forwarded.length > 0) {
        return forwarded.slice(0, 64);
    }
    return "local";
}

async function readValidated<T>(
    c: Context<AppEnv>,
    schema: z.ZodType<T>
): Promise<ValidatedBody<T>> {
    let raw: string;
    try {
        raw = await c.req.text();
    } catch {
        return {
            ok: false,
            response: c.json(errorBody("INVALID_REQUEST", "Request body could not be read."), 400),
        };
    }
    if (raw.length > MAX_BODY_CHARS) {
        return {
            ok: false,
            response: c.json(errorBody("PAYLOAD_TOO_LARGE", "Request body is too large."), 413),
        };
    }
    let parsedJson: unknown;
    try {
        parsedJson = JSON.parse(raw);
    } catch {
        return {
            ok: false,
            response: c.json(errorBody("INVALID_JSON", "Request body must be valid JSON."), 400),
        };
    }
    const parsed = schema.safeParse(parsedJson);
    if (!parsed.success) {
        const details = parsed.error.issues.slice(0, 5).map((issue) => ({
            path: issue.path.map((part) => String(part)).join("."),
            message: issue.message,
        }));
        return {
            ok: false,
            response: c.json(
                errorBody("INVALID_REQUEST", "Request validation failed.", details),
                400
            ),
        };
    }
    return { ok: true, data: parsed.data };
}
