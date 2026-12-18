import type { Env } from "../src/env";
import type { FetchLike } from "../src/providers";

export interface RecordedCall {
    readonly url: string;
    readonly init: RequestInit | undefined;
    readonly body: Record<string, unknown> | null;
    readonly headers: Headers;
}

export function completionResponse(content: string, status = 200): Response {
    return new Response(
        JSON.stringify({
            choices: [{ message: { role: "assistant", content } }],
        }),
        { status, headers: { "Content-Type": "application/json" } }
    );
}

export function mockFetch(
    handler: (call: RecordedCall) => Response | Promise<Response>
): { readonly fetchImpl: FetchLike; readonly calls: RecordedCall[] } {
    const calls: RecordedCall[] = [];
    const fetchImpl: FetchLike = async (url, init) => {
        const headers = new Headers(init?.headers);
        let body: Record<string, unknown> | null = null;
        if (typeof init?.body === "string") {
            try {
                const parsed: unknown = JSON.parse(init.body);
                if (typeof parsed === "object" && parsed !== null) {
                    body = parsed as Record<string, unknown>;
                }
            } catch {
                body = null;
            }
        }
        const call: RecordedCall = { url, init, body, headers };
        calls.push(call);
        return handler(call);
    };
    return { fetchImpl, calls };
}

export function postJson(body: unknown, headers: Record<string, string> = {}): RequestInit {
    return {
        method: "POST",
        headers: { "Content-Type": "application/json", ...headers },
        body: JSON.stringify(body),
    };
}

export const ALL_KEYS_ENV: Env = {
    GEMINI_API_KEY: "test-gemini-key",
    GROQ_API_KEY: "test-groq-key",
    OPENROUTER_API_KEY: "test-openrouter-key",
};

export const CHAT_BODY = {
    message: "What is your favourite snack?",
    language: "en",
    stage: "KID",
    personality: "FUNNY",
} as const;

export const STORY_BODY = {
    kind: "STORY",
    language: "en",
    stage: "KID",
    personality: "FUNNY",
} as const;

export const JOKE_BODY = {
    kind: "JOKE",
    language: "en",
    stage: "KID",
    personality: "FUNNY",
} as const;

export function storyContent(
    title = "The Moonlit Picnic",
    pages: readonly string[] = [
        "Zaki packed three sweet berries for a picnic under the bright moon.",
        "A gentle breeze lifted the blanket, and a tiny beetle giggled nearby.",
        "They shared the berries and smiled all the way home.",
    ],
    cues: readonly string[] = ["CALM", "CURIOUS", "PROUD"]
): string {
    return JSON.stringify({ title, pages, cues });
}

export function jokeContent(
    text = "Why did the little fox bring a map? To find the best snack spots!",
    cue: unknown = "GIGGLY"
): string {
    return JSON.stringify({ text, cue });
}
