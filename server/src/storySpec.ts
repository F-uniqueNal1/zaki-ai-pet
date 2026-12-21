import type { Personality, Stage, StoryCue } from "./schemas";

export interface StoryPageSpec {
    /** Number of pages requested from the AI. */
    readonly expected: number;
    /** Accepted range so a slightly short or long model response can still be used. */
    readonly min: number;
    readonly max: number;
}

export const STORY_PAGE_SPECS: Record<Stage, StoryPageSpec> = {
    BABY: { expected: 3, min: 2, max: 3 },
    KID: { expected: 3, min: 2, max: 3 },
    TEEN: { expected: 4, min: 3, max: 4 },
    ADULT: { expected: 4, min: 3, max: 4 },
};

export const CONTENT_LIMITS = {
    chatChars: 600,
    titleChars: 80,
    pageChars: 400,
    storyTotalChars: 1_500,
    jokeChars: 260,
    riddleQuestionChars: 220,
    riddleOptionChars: 80,
} as const;

/** Deterministic animation cues used when the model omits or mistypes its cues. */
export function defaultStoryCues(pageCount: number, personality: Personality): StoryCue[] {
    const cues: StoryCue[] = [];
    for (let index = 0; index < pageCount; index += 1) {
        if (index === pageCount - 1) {
            cues.push("PROUD");
        } else if (index === 0) {
            cues.push(personality === "FUNNY" ? "GIGGLY" : "CALM");
        } else {
            cues.push(index % 2 === 0 ? "EXCITED" : "CURIOUS");
        }
    }
    return cues;
}
