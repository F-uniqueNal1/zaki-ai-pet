const MILLIS_PER_SECOND = 1_000;
const MILLIS_PER_MINUTE = 60 * MILLIS_PER_SECOND;
const MILLIS_PER_DAY = 86_400 * MILLIS_PER_SECOND;
const MAX_TRACKED_CLIENTS = 5_000;

export interface ClientCounter {
    minuteWindow: number;
    minuteCount: number;
    dayWindow: number;
    dayCount: number;
}

export interface RateLimitDecision {
    readonly allowed: boolean;
    readonly limit: number;
    readonly remaining: number;
    readonly resetAtEpochSeconds: number;
    readonly retryAfterSeconds: number;
}

export interface RateLimitPolicy {
    readonly perMinute: number;
    readonly perDay: number;
}

/**
 * Best-effort fixed-window limiter. State lives in the Worker isolate's memory, so it limits
 * bursts per isolate without any paid storage. Add a Cloudflare WAF rate-limiting rule for a
 * hard global limit across isolates.
 */
export class FixedWindowRateLimiter {
    private readonly clients = new Map<string, ClientCounter>();

    constructor(
        private readonly policy: RateLimitPolicy,
        private readonly now: () => number
    ) {}

    check(clientId: string): RateLimitDecision {
        const nowMillis = this.now();
        const minuteWindow = Math.floor(nowMillis / MILLIS_PER_MINUTE);
        const dayWindow = Math.floor(nowMillis / MILLIS_PER_DAY);
        const existing = this.clients.get(clientId);
        const counter: ClientCounter = existing ?? {
            minuteWindow,
            minuteCount: 0,
            dayWindow,
            dayCount: 0,
        };

        if (counter.minuteWindow !== minuteWindow) {
            counter.minuteWindow = minuteWindow;
            counter.minuteCount = 0;
        }
        if (counter.dayWindow !== dayWindow) {
            counter.dayWindow = dayWindow;
            counter.dayCount = 0;
        }

        const nextMinuteStart = (minuteWindow + 1) * MILLIS_PER_MINUTE;
        const nextDayStart = (dayWindow + 1) * MILLIS_PER_DAY;

        if (counter.dayCount >= this.policy.perDay) {
            return {
                allowed: false,
                limit: this.policy.perDay,
                remaining: 0,
                resetAtEpochSeconds: Math.floor(nextDayStart / MILLIS_PER_SECOND),
                retryAfterSeconds: retryAfter(nowMillis, nextDayStart),
            };
        }

        if (counter.minuteCount >= this.policy.perMinute) {
            return {
                allowed: false,
                limit: this.policy.perMinute,
                remaining: 0,
                resetAtEpochSeconds: Math.floor(nextMinuteStart / MILLIS_PER_SECOND),
                retryAfterSeconds: retryAfter(nowMillis, nextMinuteStart),
            };
        }

        counter.minuteCount += 1;
        counter.dayCount += 1;
        if (existing === undefined) {
            this.trackNewClient(clientId, counter, minuteWindow);
        }

        return {
            allowed: true,
            limit: this.policy.perMinute,
            remaining: Math.max(0, this.policy.perMinute - counter.minuteCount),
            resetAtEpochSeconds: Math.floor(nextMinuteStart / MILLIS_PER_SECOND),
            retryAfterSeconds: 0,
        };
    }

    private trackNewClient(
        clientId: string,
        counter: ClientCounter,
        currentMinuteWindow: number
    ): void {
        if (this.clients.size >= MAX_TRACKED_CLIENTS) {
            // Drop entries whose minute window has expired first.
            for (const [key, value] of this.clients) {
                if (value.minuteWindow < currentMinuteWindow) {
                    this.clients.delete(key);
                }
            }
            // Still full: evict the oldest tracked entries to keep memory bounded.
            for (const key of this.clients.keys()) {
                if (this.clients.size < MAX_TRACKED_CLIENTS) break;
                this.clients.delete(key);
            }
        }
        this.clients.set(clientId, counter);
    }
}

function retryAfter(nowMillis: number, resetAtMillis: number): number {
    return Math.max(1, Math.ceil((resetAtMillis - nowMillis) / MILLIS_PER_SECOND));
}
