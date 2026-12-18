import { z } from "zod";
import type { ProviderId, ResolvedProvider, WorkerConfig } from "./registry";

export type FetchLike = (url: string, init?: RequestInit) => Promise<Response>;

export interface GenerationRequest {
    readonly systemPrompt: string;
    readonly userPrompt: string;
    readonly maxTokens: number;
    readonly temperature: number;
    /** Whether the operation expects a JSON object response. */
    readonly jsonMode: boolean;
}

export interface GeneratedValue<T> {
    readonly value: T;
    readonly provider: ProviderId;
    readonly model: string;
}

type ProviderFailureReason =
    | "HTTP_ERROR"
    | "NETWORK_ERROR"
    | "TIMEOUT"
    | "INVALID_RESPONSE"
    | "UNSAFE_OR_INVALID_OUTPUT";

interface UpstreamSuccess {
    readonly ok: true;
    readonly text: string;
}

interface UpstreamFailure {
    readonly ok: false;
    readonly reason: ProviderFailureReason;
    readonly status?: number;
}

type UpstreamResult = UpstreamSuccess | UpstreamFailure;

const completionSchema = z.object({
    choices: z
        .array(
            z.object({
                message: z.object({
                    content: z.string(),
                }),
            })
        )
        .min(1),
});

/**
 * Tries providers in registry priority order. A disabled/unconfigured provider is skipped;
 * transport errors, HTTP errors, malformed responses, and unsafe/unparseable output move on
 * to the next provider. Returns null only when every provider fails.
 */
export async function generateWithFallback<T>(
    config: WorkerConfig,
    request: GenerationRequest,
    parseOutput: (raw: string) => T | null,
    fetchImpl: FetchLike,
    requestId: string
): Promise<GeneratedValue<T> | null> {
    for (const provider of config.providers) {
        if (!provider.enabled || !provider.configured) continue;
        const upstream = await callProvider(provider, request, config.timeoutMs, fetchImpl);
        if (upstream.ok) {
            const value = parseOutput(upstream.text);
            if (value !== null) {
                return { value, provider: provider.id, model: provider.model };
            }
            logFailure(requestId, provider.id, "UNSAFE_OR_INVALID_OUTPUT");
        } else {
            logFailure(requestId, provider.id, upstream.reason, upstream.status);
        }
    }
    return null;
}

async function callProvider(
    provider: ResolvedProvider,
    request: GenerationRequest,
    timeoutMs: number,
    fetchImpl: FetchLike
): Promise<UpstreamResult> {
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), timeoutMs);
    const body: Record<string, unknown> = {
        model: provider.model,
        messages: [
            { role: "system", content: request.systemPrompt },
            { role: "user", content: request.userPrompt },
        ],
        temperature: request.temperature,
        max_tokens: request.maxTokens,
        stream: false,
    };
    if (request.jsonMode && provider.jsonMode) {
        body.response_format = { type: "json_object" };
    }

    const headers: Record<string, string> = {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${provider.apiKey}`,
    };
    if (provider.id === "openrouter") {
        headers["X-Title"] = "Zaki AI";
    }

    try {
        const response = await fetchImpl(provider.url, {
            method: "POST",
            headers,
            body: JSON.stringify(body),
            signal: controller.signal,
        });
        if (!response.ok) {
            return { ok: false, reason: "HTTP_ERROR", status: response.status };
        }
        let payload: unknown;
        try {
            payload = await response.json();
        } catch (error) {
            if (controller.signal.aborted || (error instanceof Error && error.name === "AbortError")) {
                return { ok: false, reason: "TIMEOUT" };
            }
            return { ok: false, reason: "INVALID_RESPONSE" };
        }
        const parsed = completionSchema.safeParse(payload);
        if (!parsed.success) return { ok: false, reason: "INVALID_RESPONSE" };
        const text = parsed.data.choices[0]?.message.content;
        if (text === undefined || text.trim().length === 0) {
            return { ok: false, reason: "INVALID_RESPONSE" };
        }
        return { ok: true, text };
    } catch (error) {
        if (controller.signal.aborted || (error instanceof Error && error.name === "AbortError")) {
            return { ok: false, reason: "TIMEOUT" };
        }
        return { ok: false, reason: "NETWORK_ERROR" };
    } finally {
        clearTimeout(timeoutId);
    }
}

function logFailure(
    requestId: string,
    provider: ProviderId,
    reason: ProviderFailureReason,
    status?: number
): void {
    // Metadata only: never log child messages, prompts, model output, or API keys.
    console.warn(
        JSON.stringify({
            event: "provider_failed",
            requestId,
            provider,
            reason,
            ...(status === undefined ? {} : { status }),
        })
    );
}
