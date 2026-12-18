/**
 * Cloudflare Worker bindings.
 *
 * Provider API keys are secrets (`wrangler secret put ...`) and must never be shipped in the
 * Android app or committed to the repository. Every other value is an optional plain var.
 */
export interface Env {
    GEMINI_API_KEY?: string;
    GROQ_API_KEY?: string;
    OPENROUTER_API_KEY?: string;

    GEMINI_MODEL?: string;
    GROQ_MODEL?: string;
    OPENROUTER_MODEL?: string;

    /**
     * Optional remote registry override, as JSON:
     * {"providers":[{"id":"groq","priority":10,"model":"...","enabled":true,"jsonMode":false}]}
     */
    PROVIDER_REGISTRY_JSON?: string;

    PROVIDER_TIMEOUT_MS?: string;
    RATE_LIMIT_PER_MINUTE?: string;
    RATE_LIMIT_PER_DAY?: string;
}
