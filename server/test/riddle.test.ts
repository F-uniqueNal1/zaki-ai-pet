import { afterEach, describe, expect, it, vi } from "vitest";
import { createApp } from "../src/app";
import { completionResponse, mockFetch, postJson } from "./helpers";

const RIDDLE_BODY = {
    category: "RIDDLE",
    language: "en",
    stage: "KID",
    personality: "FUNNY",
} as const;

function riddleContent(
    question = "I have a fluffy tail and love warm sand. What animal am I?",
    options: readonly string[] = ["Fennec fox", "Penguin", "Dolphin", "Panda"],
    answerIndex = 0
): string {
    return JSON.stringify({ question, options, answerIndex });
}

describe("POST /v1/riddle", () => {
    afterEach(() => {
        vi.restoreAllMocks();
    });

    it("generates a validated multiple-choice riddle with metadata", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse(riddleContent()));
        const app = createApp({ fetchImpl });
        const response = await app.request("/v1/riddle", postJson(RIDDLE_BODY), { GEMINI_API_KEY: "k" });

        expect(response.status).toBe(200);
        await expect(response.json()).resolves.toEqual({
            kind: "RIDDLE",
            question: "I have a fluffy tail and love warm sand. What animal am I?",
            options: ["Fennec fox", "Penguin", "Dolphin", "Panda"],
            answerIndex: 0,
            provider: "gemini",
            model: "gemini-2.5-flash",
        });
        expect(calls).toHaveLength(1);
        const messages = calls[0]?.body?.messages as { role: string; content: string }[];
        expect(messages[0]?.content).toContain("riddle");
        expect(messages[1]?.content).toContain("exactly 4 short, distinct answer choices");
    });

    it("supports Arabic trivia requests", async () => {
        const raw = riddleContent(
            "ما هو الحيوان الذي يعيش في الصحراء ويحب الحرارة؟",
            ["الجمل", "البطريق", "الدلفين", "الباندا"],
            0
        );
        const { fetchImpl } = mockFetch(() => completionResponse(raw));
        const app = createApp({ fetchImpl });
        const response = await app.request(
            "/v1/riddle",
            postJson({ category: "TRIVIA", language: "ar", stage: "BABY", personality: "SERIOUS" }),
            { GEMINI_API_KEY: "k" }
        );
        expect(response.status).toBe(200);
        const body = (await response.json()) as { options: string[]; category?: string };
        expect(body.options[0]).toBe("الجمل");
        expect(body.category).toBeUndefined();
    });

    it("rejects duplicate options and returns 503 when the model output stays invalid", async () => {
        const invalid = riddleContent(
            "What shines in the sky at night?",
            ["Moon", "Moon", "Sun", "Star"],
            0
        );
        const { fetchImpl, calls } = mockFetch(() => completionResponse(invalid));
        const app = createApp({ fetchImpl });
        const response = await app.request("/v1/riddle", postJson(RIDDLE_BODY), { GEMINI_API_KEY: "k" });
        expect(response.status).toBe(503);
        expect(calls.length).toBeGreaterThanOrEqual(1);
    });

    it("rejects a riddle question that does not end with a question mark", async () => {
        const { fetchImpl } = mockFetch(() => completionResponse(riddleContent("A fluffy desert fox.")));
        const app = createApp({ fetchImpl });
        const response = await app.request("/v1/riddle", postJson(RIDDLE_BODY), { GEMINI_API_KEY: "k" });
        expect(response.status).toBe(503);
    });
});
