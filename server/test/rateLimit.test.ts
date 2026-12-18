import { afterEach, describe, expect, it, vi } from "vitest";
import { createApp } from "../src/app";
import { CHAT_BODY, completionResponse, mockFetch, postJson } from "./helpers";

const START = Date.UTC(2026, 11, 18, 12, 0, 10);
const DAY_MILLIS = 86_400_000;

describe("per-client rate limiting", () => {
    afterEach(() => {
        vi.restoreAllMocks();
    });

    it("limits each client per minute, skips fetch when blocked, and resets on the next window", async () => {
        let now = START;
        const { fetchImpl, calls } = mockFetch(() => completionResponse("A cheerful reply!"));
        const app = createApp({ fetchImpl, now: () => now });
        const env = {
            GEMINI_API_KEY: "k",
            RATE_LIMIT_PER_MINUTE: "2",
            RATE_LIMIT_PER_DAY: "100",
        };
        const ipA = postJson(CHAT_BODY, { "CF-Connecting-IP": "203.0.113.10" });
        const ipB = postJson(CHAT_BODY, { "CF-Connecting-IP": "203.0.113.11" });
        const nextMinuteStartSeconds = Math.floor((START + 50_000) / 1_000);

        const first = await app.request("/v1/chat", ipA, env);
        expect(first.status).toBe(200);
        expect(first.headers.get("X-RateLimit-Limit")).toBe("2");
        expect(first.headers.get("X-RateLimit-Remaining")).toBe("1");
        expect(first.headers.get("X-RateLimit-Reset")).toBe(String(nextMinuteStartSeconds));

        const second = await app.request("/v1/chat", ipA, env);
        expect(second.status).toBe(200);
        expect(second.headers.get("X-RateLimit-Remaining")).toBe("0");

        const blocked = await app.request("/v1/chat", ipA, env);
        expect(blocked.status).toBe(429);
        expect(blocked.headers.get("Retry-After")).toBe("50");
        expect(blocked.headers.get("X-RateLimit-Remaining")).toBe("0");
        await expect(blocked.json()).resolves.toEqual({
            error: {
                code: "RATE_LIMITED",
                message: "Too many requests. Please try again soon.",
            },
        });
        expect(calls).toHaveLength(2);

        const otherClient = await app.request("/v1/chat", ipB, env);
        expect(otherClient.status).toBe(200);
        expect(otherClient.headers.get("X-RateLimit-Remaining")).toBe("1");
        expect(calls).toHaveLength(3);

        now = START + 50_000;
        const reset = await app.request("/v1/chat", ipA, env);
        expect(reset.status).toBe(200);
        expect(reset.headers.get("X-RateLimit-Remaining")).toBe("1");
        expect(reset.headers.get("X-RateLimit-Reset")).toBe(String(nextMinuteStartSeconds + 60));
        expect(calls).toHaveLength(4);
    });

    it("enforces a daily limit with Retry-After set to the next UTC day and resets afterward", async () => {
        let now = START;
        const { fetchImpl, calls } = mockFetch(() => completionResponse("A cheerful reply!"));
        const app = createApp({ fetchImpl, now: () => now });
        const env = {
            GEMINI_API_KEY: "k",
            RATE_LIMIT_PER_MINUTE: "10",
            RATE_LIMIT_PER_DAY: "2",
        };
        const init = postJson(CHAT_BODY, { "CF-Connecting-IP": "203.0.113.20" });
        const nextDayStartMillis = (Math.floor(START / DAY_MILLIS) + 1) * DAY_MILLIS;
        const nextDayStartSeconds = Math.floor(nextDayStartMillis / 1_000);
        const expectedRetryAfter = Math.ceil((nextDayStartMillis - START) / 1_000);

        expect((await app.request("/v1/chat", init, env)).status).toBe(200);
        expect((await app.request("/v1/chat", init, env)).status).toBe(200);

        const blocked = await app.request("/v1/chat", init, env);
        expect(blocked.status).toBe(429);
        expect(blocked.headers.get("X-RateLimit-Limit")).toBe("2");
        expect(blocked.headers.get("X-RateLimit-Reset")).toBe(String(nextDayStartSeconds));
        expect(blocked.headers.get("Retry-After")).toBe(String(expectedRetryAfter));
        expect(calls).toHaveLength(2);

        const other = await app.request(
            "/v1/chat",
            postJson(CHAT_BODY, { "CF-Connecting-IP": "203.0.113.21" }),
            env
        );
        expect(other.status).toBe(200);

        now = nextDayStartMillis + 1_000;
        const reset = await app.request("/v1/chat", init, env);
        expect(reset.status).toBe(200);
        expect(calls).toHaveLength(4);
    });

    it("applies shared limits across chat and story and falls back to X-Forwarded-For/local", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse("unused"));
        const app = createApp({ fetchImpl, now: () => START });
        const env = {
            GEMINI_API_KEY: "k",
            RATE_LIMIT_PER_MINUTE: "1",
            RATE_LIMIT_PER_DAY: "10",
        };
        const forwarded = {
            "X-Forwarded-For": "198.51.100.7, 10.0.0.1",
        };
        const chat = await app.request("/v1/chat", postJson(CHAT_BODY, forwarded), env);
        expect(chat.status).toBe(200);
        const story = await app.request(
            "/v1/story",
            postJson(
                { kind: "STORY", language: "en", stage: "KID", personality: "FUNNY" },
                forwarded
            ),
            env
        );
        expect(story.status).toBe(429);
        expect(calls).toHaveLength(1);

        const local = postJson(CHAT_BODY);
        expect((await app.request("/v1/chat", local, env)).status).toBe(200);
        expect((await app.request("/v1/chat", local, env)).status).toBe(429);
        expect(calls).toHaveLength(2);
    });
});
