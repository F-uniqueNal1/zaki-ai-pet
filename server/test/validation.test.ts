import { afterEach, describe, expect, it, vi } from "vitest";
import { createApp } from "../src/app";
import { ALL_KEYS_ENV, CHAT_BODY, STORY_BODY, completionResponse, mockFetch, postJson } from "./helpers";

async function expectError(
    response: Response,
    status: number,
    code: string
): Promise<{ error: { code: string; message: string; details?: { path: string }[] } }> {
    expect(response.status).toBe(status);
    const body = (await response.json()) as {
        error: { code: string; message: string; details?: { path: string }[] };
    };
    expect(body.error.code).toBe(code);
    return body;
}

describe("request validation", () => {
    afterEach(() => {
        vi.restoreAllMocks();
    });

    it("rejects malformed JSON and empty bodies without calling providers", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse("unused"));
        const app = createApp({ fetchImpl });

        const malformed = await app.request(
            "/v1/chat",
            { method: "POST", headers: { "Content-Type": "application/json" }, body: "{bad json" },
            ALL_KEYS_ENV
        );
        await expectError(malformed, 400, "INVALID_JSON");

        const empty = await app.request(
            "/v1/chat",
            { method: "POST", body: "" },
            ALL_KEYS_ENV
        );
        await expectError(empty, 400, "INVALID_JSON");
        expect(calls).toHaveLength(0);
    });

    it("rejects oversized payloads before parsing", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse("unused"));
        const app = createApp({ fetchImpl });
        const body = JSON.stringify({ ...CHAT_BODY, message: "x".repeat(9_000) });
        const response = await app.request(
            "/v1/chat",
            { method: "POST", headers: { "Content-Type": "application/json" }, body },
            ALL_KEYS_ENV
        );
        await expectError(response, 413, "PAYLOAD_TOO_LARGE");
        expect(calls).toHaveLength(0);
    });

    it("validates chat fields strictly and reports issue paths", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse("unused"));
        const app = createApp({ fetchImpl });
        const invalidBodies: readonly { body: unknown; path: string }[] = [
            { body: [], path: "" },
            { body: { ...CHAT_BODY, message: "   " }, path: "message" },
            { body: { ...CHAT_BODY, message: "x".repeat(601) }, path: "message" },
            { body: { ...CHAT_BODY, language: "fr" }, path: "language" },
            { body: { ...CHAT_BODY, stage: "baby" }, path: "stage" },
            { body: { ...CHAT_BODY, personality: "CALM" }, path: "personality" },
            { body: { ...CHAT_BODY, extra: "nope" }, path: "" },
            {
                body: { message: "hello", language: "en", stage: "KID" },
                path: "personality",
            },
        ];
        for (const testCase of invalidBodies) {
            const response = await app.request(
                "/v1/chat",
                postJson(testCase.body),
                ALL_KEYS_ENV
            );
            const body = await expectError(response, 400, "INVALID_REQUEST");
            if (testCase.path.length > 0) {
                expect(body.error.details?.map((detail) => detail.path)).toContain(testCase.path);
            }
        }
        expect(calls).toHaveLength(0);
    });

    it("validates story and joke fields strictly", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse("unused"));
        const app = createApp({ fetchImpl });
        const invalidBodies: readonly unknown[] = [
            { ...STORY_BODY, kind: "TALE" },
            { ...STORY_BODY, language: "de" },
            { ...STORY_BODY, stage: "ELDER" },
            { ...STORY_BODY, personality: "GRUMPY" },
            { ...STORY_BODY, excludeTitles: ["a", "b", "c", "d", "e", "f"] },
            { ...STORY_BODY, excludeTitles: ["x".repeat(81)] },
            { ...STORY_BODY, excludeTitles: ["   "] },
            { ...STORY_BODY, topic: "space" },
            { kind: "JOKE", language: "en", stage: "KID" },
        ];
        for (const body of invalidBodies) {
            const response = await app.request("/v1/story", postJson(body), ALL_KEYS_ENV);
            await expectError(response, 400, "INVALID_REQUEST");
        }
        expect(calls).toHaveLength(0);
    });

    it("accepts trimmed valid messages and preserves their trimmed content", async () => {
        const { fetchImpl, calls } = mockFetch(() => completionResponse("Hello friend!"));
        const app = createApp({ fetchImpl });
        const response = await app.request(
            "/v1/chat",
            postJson({ ...CHAT_BODY, message: "   Hello Zaki!   " }),
            { GEMINI_API_KEY: "k" }
        );
        expect(response.status).toBe(200);
        const messages = calls[0]?.body?.messages as { role: string; content: string }[];
        expect(messages[1]?.content).toBe("Hello Zaki!");
    });
});
