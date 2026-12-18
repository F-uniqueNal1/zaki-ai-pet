import { z } from "zod";
import type { Env } from "./env";

export const PROVIDER_IDS = ["gemini", "groq", "openrouter"] as const;
export type ProviderId = (typeof PROVIDER_IDS)[number];

export const REGISTRY_VERSION = 1;

export const DEFAULT_TIMEOUT_MS = 9_000;
export const DEFAULT_RATE_LIMIT_PER_MINUTE = 20;
export const DEFAULT_RATE_LIMIT_PER_DAY = 200;

interface ProviderSeed {
    readonly id: ProviderId;
    readonly label: string;
    /** OpenAI-compatible chat completions endpoint. */
    readonly url: string;
    readonly defaultModel: string;
    readonly priority: number;
    /** Whether the provider reliably supports `response_format: {"type":"json_object"}`. */
    readonly jsonMode: boolean;
}

const PROVIDER_SEEDS: readonly ProviderSeed[] = [
    {
        id: "gemini",
        label: "Google Gemini",
        url: "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions",
        defaultModel: "gemini-2.5-flash",
        priority: 10,
        jsonMode: true,
    },
    {
        id: "groq",
        label: "Groq",
        url: "https://api.groq.com/openai/v1/chat/completions",
        defaultModel: "llama-3.3-70b-versatile",
        priority: 20,
        jsonMode: true,
    },
    {
        id: "openrouter",
        label: "OpenRouter",
        url: "https://openrouter.ai/api/v1/chat/completions",
        defaultModel: "openrouter/free",
        priority: 30,
        jsonMode: false,
    },
];

export interface ResolvedProvider {
    readonly id: ProviderId;
    readonly label: string;
    readonly url: string;
    readonly apiKey: string;
    readonly model: string;
    readonly priority: number;
    readonly enabled: boolean;
    readonly configured: boolean;
    readonly jsonMode: boolean;
}

export interface RateLimitConfig {
    readonly perMinute: number;
    readonly perDay: number;
}

export interface WorkerConfig {
    readonly providers: readonly ResolvedProvider[];
    readonly timeoutMs: number;
    readonly rateLimits: RateLimitConfig;
}

export interface PublicProvider {
    readonly id: ProviderId;
    readonly label: string;
    readonly model: string;
    readonly priority: number;
    readonly enabled: boolean;
    readonly configured: boolean;
    readonly available: boolean;
    readonly jsonMode: boolean;
}

export interface PublicRegistry {
    readonly version: number;
    readonly providers: readonly PublicProvider[];
}

const providerOverrideSchema = z.strictObject({
    id: z.enum(PROVIDER_IDS),
    enabled: z.boolean().optional(),
    priority: z.number().int().min(0).max(1_000).optional(),
    model: z.string().trim().min(1).max(120).optional(),
    jsonMode: z.boolean().optional(),
});

const registryOverrideSchema = z.strictObject({
    providers: z.array(providerOverrideSchema).max(10),
});

type ProviderOverride = z.infer<typeof providerOverrideSchema>;

function parseJson(raw: string): unknown {
    try {
        return JSON.parse(raw) as unknown;
    } catch {
        return undefined;
    }
}

function readOverrides(rawRegistry: string | undefined): ReadonlyMap<ProviderId, ProviderOverride> {
    const overrides = new Map<ProviderId, ProviderOverride>();
    if (rawRegistry === undefined || rawRegistry.trim().length === 0) return overrides;

    const parsed = registryOverrideSchema.safeParse(parseJson(rawRegistry));
    if (!parsed.success) {
        console.warn(JSON.stringify({ event: "invalid_registry_override" }));
        return overrides;
    }
    parsed.data.providers.forEach((override) => {
        overrides.set(override.id, override);
    });
    return overrides;
}

function cleanSecret(value: string | undefined): string {
    return value?.trim() ?? "";
}

function cleanModelOverride(value: string | undefined): string | undefined {
    const trimmed = value?.trim() ?? "";
    return trimmed.length > 0 && trimmed.length <= 120 ? trimmed : undefined;
}

function providerEnv(env: Env, id: ProviderId): { apiKey: string; model: string | undefined } {
    switch (id) {
        case "gemini":
            return { apiKey: cleanSecret(env.GEMINI_API_KEY), model: cleanModelOverride(env.GEMINI_MODEL) };
        case "groq":
            return { apiKey: cleanSecret(env.GROQ_API_KEY), model: cleanModelOverride(env.GROQ_MODEL) };
        case "openrouter":
            return { apiKey: cleanSecret(env.OPENROUTER_API_KEY), model: cleanModelOverride(env.OPENROUTER_MODEL) };
    }
}

function parseInteger(
    raw: string | undefined,
    fallback: number,
    minimum: number,
    maximum: number
): number {
    if (raw === undefined) return fallback;
    const trimmed = raw.trim();
    if (trimmed.length === 0) return fallback;
    const parsed = Number(trimmed);
    if (!Number.isInteger(parsed)) return fallback;
    return Math.min(Math.max(parsed, minimum), maximum);
}

export function resolveConfig(env: Env): WorkerConfig {
    const overrides = readOverrides(env.PROVIDER_REGISTRY_JSON);
    const entries = PROVIDER_SEEDS.map((seed, index) => {
        const envValues = providerEnv(env, seed.id);
        const override = overrides.get(seed.id);
        const provider: ResolvedProvider = {
            id: seed.id,
            label: seed.label,
            url: seed.url,
            apiKey: envValues.apiKey,
            model: override?.model ?? envValues.model ?? seed.defaultModel,
            priority: override?.priority ?? seed.priority,
            enabled: override?.enabled ?? true,
            configured: envValues.apiKey.length > 0,
            jsonMode: override?.jsonMode ?? seed.jsonMode,
        };
        return { provider, index };
    });

    entries.sort((left, right) => {
        if (left.provider.priority !== right.provider.priority) {
            return left.provider.priority - right.provider.priority;
        }
        return left.index - right.index;
    });

    return {
        providers: entries.map((entry) => entry.provider),
        timeoutMs: parseInteger(env.PROVIDER_TIMEOUT_MS, DEFAULT_TIMEOUT_MS, 1_000, 25_000),
        rateLimits: {
            perMinute: parseInteger(
                env.RATE_LIMIT_PER_MINUTE,
                DEFAULT_RATE_LIMIT_PER_MINUTE,
                1,
                600
            ),
            perDay: parseInteger(env.RATE_LIMIT_PER_DAY, DEFAULT_RATE_LIMIT_PER_DAY, 1, 10_000),
        },
    };
}

/** A secret-free snapshot the Android app can read as a remote provider registry. */
export function publicRegistry(config: WorkerConfig): PublicRegistry {
    return {
        version: REGISTRY_VERSION,
        providers: config.providers.map((provider) => ({
            id: provider.id,
            label: provider.label,
            model: provider.model,
            priority: provider.priority,
            enabled: provider.enabled,
            configured: provider.configured,
            available: provider.enabled && provider.configured,
            jsonMode: provider.jsonMode,
        })),
    };
}
