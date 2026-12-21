import { z } from "zod";

export const LANGUAGES = ["en", "ar"] as const;
export type Language = (typeof LANGUAGES)[number];

export const STAGES = ["BABY", "KID", "TEEN", "ADULT"] as const;
export type Stage = (typeof STAGES)[number];

export const PERSONALITIES = ["FUNNY", "SERIOUS"] as const;
export type Personality = (typeof PERSONALITIES)[number];

export const STORY_KINDS = ["STORY", "JOKE"] as const;
export type StoryKind = (typeof STORY_KINDS)[number];

export const RIDDLE_CATEGORIES = ["RIDDLE", "TRIVIA"] as const;
export type RiddleCategory = (typeof RIDDLE_CATEGORIES)[number];

export const STORY_CUES = ["CALM", "GIGGLY", "EXCITED", "CURIOUS", "PROUD"] as const;
export type StoryCue = (typeof STORY_CUES)[number];

const languageSchema = z.enum(LANGUAGES);
const stageSchema = z.enum(STAGES);
const personalitySchema = z.enum(PERSONALITIES);
const storyKindSchema = z.enum(STORY_KINDS);

export const chatRequestSchema = z.strictObject({
    message: z.string().trim().min(1).max(600),
    language: languageSchema,
    stage: stageSchema,
    personality: personalitySchema,
});

export type ChatRequest = z.infer<typeof chatRequestSchema>;

export const storyRequestSchema = z.strictObject({
    kind: storyKindSchema,
    language: languageSchema,
    stage: stageSchema,
    personality: personalitySchema,
    excludeTitles: z.array(z.string().trim().min(1).max(80)).max(5).optional(),
});

export type StoryRequest = z.infer<typeof storyRequestSchema>;

export const riddleRequestSchema = z.strictObject({
    category: z.enum(RIDDLE_CATEGORIES),
    language: languageSchema,
    stage: stageSchema,
    personality: personalitySchema,
});

export type RiddleRequest = z.infer<typeof riddleRequestSchema>;

export interface ChatResponse {
    readonly reply: string;
    readonly provider: string;
    readonly model: string;
}

export interface GeneratedStoryResponse {
    readonly kind: "STORY";
    readonly title: string;
    readonly pages: readonly string[];
    readonly cues: readonly StoryCue[];
    readonly provider: ProviderName;
    readonly model: string;
}

export interface GeneratedRiddleResponse {
    readonly kind: "RIDDLE";
    readonly question: string;
    readonly options: readonly string[];
    readonly answerIndex: number;
    readonly provider: ProviderName;
    readonly model: string;
}

export interface GeneratedJokeResponse {
    readonly kind: "JOKE";
    readonly text: string;
    readonly cue: StoryCue;
    readonly provider: ProviderName;
    readonly model: string;
}

/** Provider ids are defined in registry.ts; keeping this structural avoids a circular import. */
export type ProviderName = string;
