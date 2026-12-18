import { afterEach, describe, expect, it, vi } from "vitest";
import { createApp } from "../src/app";
import { resolveConfig } from "../src/registry";
import { ALL_KEYS_ENV } from "./helpers";

describe("health and remote registry", () => {
    afterEach(() => {
        vi.restoreAllMocks();
    });

    it("reports health with request id and security headers", async () => {
        const app = createApp();
        const response = await app.request("/health", undefined, {});
        expect(response.status).toBe(200);
        await expect(response.json()).resolves.toEqual({
            status: "ok",
            service: "zaki-ai-worker",
            version: "0.1.0",
        });
        expect(response.headers.get("X-Request-Id")).toMatch(/^[0-9a-f-]{36}$/);
        expect(response.headers.get("X-Content-Type-Options")).toBe("nosniff");
        expect(response.headers.get("Referrer-Policy")).toBe("no-referrer");
        expect(response.headers.get("Cache-Control")).toBe("no-store");
    });

    it("exposes a secret-free provider registry in priority order", async () => {
        const app = createApp();
        const response = await app.request("/v1/registry", undefined, ALL_KEYS_ENV);
        expect(response.status).toBe(200);
        expect(response.headers.get("Cache-Control")).toBe("public, max-age=60");
        const text = await response.text();
        expect(text).not.toContain("test-gemini-key");
        expect(text).not.toContain("test-groq-key");
        expect(text).not.toContain("test-openrouter-key");
        expect(text).not.toContain("apiKey");
        expect(text).not.toContain("Authorization");
        expect(text).not.toContain("generativelanguage");

        const body = JSON.parse(text) as {
            version: number;
            providers: {
                id: string;
                label: string;
                model: string;
                priority: number;
                enabled: boolean;
                configured: boolean;
                available: boolean;
                jsonMode: boolean;
            }[];
        };
        expect(body.version).toBe(1);
        expect(body.providers.map((provider) => provider.id)).toEqual([
            "gemini",
            "groq",
            "openrouter",
        ]);
        expect(body.providers.map((provider) => provider.priority)).toEqual([10, 20, 30]);
        expect(body.providers.map((provider) => provider.model)).toEqual([
            "gemini-2.5-flash",
            "llama-3.3-70b-versatile",
            "openrouter/free",
        ]);
        expect(body.providers.map((provider) => provider.jsonMode)).toEqual([true, true, false]);
        body.providers.forEach((provider) => {
            expect(provider.enabled).toBe(true);
            expect(provider.configured).toBe(true);
            expect(provider.available).toBe(true);
        });
        expect(Object.keys(body.providers[0] ?? {}).sort()).toEqual([
            "available",
            "configured",
            "enabled",
            "id",
            "jsonMode",
            "label",
            "model",
            "priority",
        ]);
    });

    it("marks missing provider keys as unconfigured without failing", async () => {
        const app = createApp();
        const response = await app.request("/v1/registry", undefined, {
            GROQ_API_KEY: "  test-groq-key  ",
        });
        const body = (await response.json()) as {
            providers: { id: string; configured: boolean; available: boolean }[];
        };
        const byId = new Map(body.providers.map((provider) => [provider.id, provider]));
        expect(byId.get("gemini")?.configured).toBe(false);
        expect(byId.get("gemini")?.available).toBe(false);
        expect(byId.get("groq")?.configured).toBe(true);
        expect(byId.get("groq")?.available).toBe(true);
        expect(byId.get("openrouter")?.configured).toBe(false);
    });

    it("applies env model overrides and ignores blank ones", async () => {
        const app = createApp();
        const response = await app.request("/v1/registry", undefined, {
            ...ALL_KEYS_ENV,
            GEMINI_MODEL: "  gemini-custom  ",
            GROQ_MODEL: "   ",
            OPENROUTER_MODEL: "x".repeat(200),
        });
        const body = (await response.json()) as { providers: { id: string; model: string }[] };
        const models = new Map(body.providers.map((provider) => [provider.id, provider.model]));
        expect(models.get("gemini")).toBe("gemini-custom");
        expect(models.get("groq")).toBe("llama-3.3-70b-versatile");
        expect(models.get("openrouter")).toBe("openrouter/free");
    });

    it("applies remote registry overrides for priority, model, enabled, and jsonMode", async () => {
        const app = createApp();
        const registryJson = JSON.stringify({
            providers: [
                { id: "openrouter", priority: 1, model: "openrouter/custom-free" },
                { id: "gemini", enabled: false },
                { id: "groq", priority: 5, model: "my-groq", jsonMode: false },
            ],
        });
        const response = await app.request("/v1/registry", undefined, {
            ...ALL_KEYS_ENV,
            PROVIDER_REGISTRY_JSON: registryJson,
        });
        const body = (await response.json()) as {
            providers: {
                id: string;
                model: string;
                priority: number;
                enabled: boolean;
                available: boolean;
                jsonMode: boolean;
            }[];
        };
        expect(body.providers.map((provider) => provider.id)).toEqual([
            "openrouter",
            "groq",
            "gemini",
        ]);
        expect(body.providers[0]).toMatchObject({
            id: "openrouter",
            priority: 1,
            model: "openrouter/custom-free",
            enabled: true,
            available: true,
        });
        expect(body.providers[1]).toMatchObject({
            id: "groq",
            priority: 5,
            model: "my-groq",
            jsonMode: false,
        });
        expect(body.providers[2]).toMatchObject({
            id: "gemini",
            enabled: false,
            configured: true,
            available: false,
        });
    });

    it("falls back to defaults when the remote registry override is invalid", async () => {
        const warn = vi.spyOn(console, "warn").mockImplementation(() => undefined);
        const app = createApp();
        const response = await app.request("/v1/registry", undefined, {
            ...ALL_KEYS_ENV,
            PROVIDER_REGISTRY_JSON: '{"providers":[{"id":"unknown-provider"}]}',
        });
        expect(response.status).toBe(200);
        const body = (await response.json()) as { providers: { id: string }[] };
        expect(body.providers.map((provider) => provider.id)).toEqual([
            "gemini",
            "groq",
            "openrouter",
        ]);
        expect(warn).toHaveBeenCalledTimes(1);
        expect(String(warn.mock.calls[0]?.[0])).toBe(
            JSON.stringify({ event: "invalid_registry_override" })
        );
    });

    it("returns a JSON 404 for unknown routes", async () => {
        const app = createApp();
        const response = await app.request("/v1/unknown", undefined, {});
        expect(response.status).toBe(404);
        await expect(response.json()).resolves.toEqual({
            error: { code: "NOT_FOUND", message: "Route not found." },
        });
    });
});

describe("resolveConfig", () => {
    it("uses safe defaults when optional env values are missing or invalid", () => {
        const config = resolveConfig({});
        expect(config.timeoutMs).toBe(9_000);
        expect(config.rateLimits).toEqual({ perMinute: 20, perDay: 200 });
        expect(config.providers.every((provider) => !provider.configured)).toBe(true);

        const invalid = resolveConfig({
            PROVIDER_TIMEOUT_MS: "soon",
            RATE_LIMIT_PER_MINUTE: "3.5",
            RATE_LIMIT_PER_DAY: "many",
        });
        expect(invalid.timeoutMs).toBe(9_000);
        expect(invalid.rateLimits).toEqual({ perMinute: 20, perDay: 200 });
    });

    it("clamps numeric env values into safe ranges", () => {
        const low = resolveConfig({
            PROVIDER_TIMEOUT_MS: "10",
            RATE_LIMIT_PER_MINUTE: "0",
            RATE_LIMIT_PER_DAY: "-5",
        });
        expect(low.timeoutMs).toBe(1_000);
        expect(low.rateLimits).toEqual({ perMinute: 1, perDay: 1 });

        const high = resolveConfig({
            PROVIDER_TIMEOUT_MS: "999999",
            RATE_LIMIT_PER_MINUTE: "9999",
            RATE_LIMIT_PER_DAY: "99999999",
        });
        expect(high.timeoutMs).toBe(25_000);
        expect(high.rateLimits).toEqual({ perMinute: 600, perDay: 10_000 });
    });
});
