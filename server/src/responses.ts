import { z } from "zod";
import { cleanPlainText, detectUnsafe } from "./safety";
import { STORY_CUES } from "./schemas";
import type { Personality, RiddleCategory, Stage, StoryCue } from "./schemas";
import { CONTENT_LIMITS, STORY_PAGE_SPECS, defaultStoryCues } from "./storySpec";

export interface ParsedStory {
    readonly title: string;
    readonly pages: readonly string[];
    readonly cues: readonly StoryCue[];
}

export interface ParsedJoke {
    readonly text: string;
    readonly cue: StoryCue;
}

export interface ParsedRiddle {
    readonly question: string;
    readonly options: readonly string[];
    readonly answerIndex: number;
}

const RIDDLE_OPTION_COUNT = 4;
const RIDDLE_MIN_QUESTION_CHARS = 8;
const RIDDLE_MIN_OPTION_CHARS = 1;

const modelRiddleSchema = z.object({
    question: z.string(),
    options: z.array(z.string()),
    answerIndex: z.number().int(),
});

const modelStorySchema = z.object({
    title: z.string(),
    pages: z.array(z.string()),
    cues: z.unknown().optional(),
});

const modelJokeSchema = z.object({
    text: z.string(),
    cue: z.unknown().optional(),
});

export function parseChatOutput(raw: string): string | null {
    const cleaned = cleanPlainText(raw);
    if (cleaned.length === 0 || cleaned.length > CONTENT_LIMITS.chatChars) return null;
    if (detectUnsafe(cleaned) !== null) return null;
    return cleaned;
}

export function parseStoryOutput(
    raw: string,
    stage: Stage,
    personality: Personality
): ParsedStory | null {
    const json = extractJsonObject(raw);
    if (json === null) return null;
    const parsed = modelStorySchema.safeParse(json);
    if (!parsed.success) return null;

    const bounds = STORY_PAGE_SPECS[stage];
    if (parsed.data.pages.length < bounds.min || parsed.data.pages.length > bounds.max) {
        return null;
    }

    const pages: string[] = [];
    let totalLength = 0;
    for (const rawPage of parsed.data.pages) {
        const page = cleanPlainText(rawPage);
        if (page.length < 4 || page.length > CONTENT_LIMITS.pageChars) return null;
        if (detectUnsafe(page) !== null) return null;
        totalLength += page.length;
        pages.push(page);
    }
    if (totalLength > CONTENT_LIMITS.storyTotalChars) return null;

    const title = cleanPlainText(parsed.data.title);
    if (title.length < 2 || title.length > CONTENT_LIMITS.titleChars) return null;
    if (detectUnsafe(title) !== null) return null;

    const cues = normalizeCues(parsed.data.cues, pages.length, personality);
    return { title, pages, cues };
}

export function parseJokeOutput(raw: string, personality: Personality): ParsedJoke | null {
    const json = extractJsonObject(raw);
    if (json === null) return null;
    const parsed = modelJokeSchema.safeParse(json);
    if (!parsed.success) return null;

    const text = cleanPlainText(parsed.data.text);
    if (text.length < 3 || text.length > CONTENT_LIMITS.jokeChars) return null;
    if (detectUnsafe(text) !== null) return null;

    const defaultCue: StoryCue = personality === "FUNNY" ? "GIGGLY" : "CURIOUS";
    const cue: StoryCue = parsed.data.cue === "GIGGLY" || parsed.data.cue === "CURIOUS"
        ? parsed.data.cue
        : defaultCue;
    return { text, cue };
}

export function parseRiddleOutput(raw: string, category: RiddleCategory): ParsedRiddle | null {
    const json = extractJsonObject(raw);
    if (json === null) return null;
    const parsed = modelRiddleSchema.safeParse(json);
    if (!parsed.success) return null;
    if (parsed.data.options.length !== RIDDLE_OPTION_COUNT) return null;
    if (parsed.data.answerIndex < 0 || parsed.data.answerIndex >= RIDDLE_OPTION_COUNT) return null;

    const question = cleanPlainText(parsed.data.question);
    if (question.length < RIDDLE_MIN_QUESTION_CHARS || question.length > CONTENT_LIMITS.riddleQuestionChars) {
        return null;
    }
    if (detectUnsafe(question) !== null) return null;
    if (category === "RIDDLE" && /\?\s*$/.test(question) === false) return null;

    const options: string[] = [];
    for (const rawOption of parsed.data.options) {
        const option = cleanPlainText(rawOption);
        if (option.length < RIDDLE_MIN_OPTION_CHARS || option.length > CONTENT_LIMITS.riddleOptionChars) {
            return null;
        }
        if (detectUnsafe(option) !== null) return null;
        options.push(option);
    }
    const uniqueOptions = new Set(options.map((option) => option.toLowerCase()));
    if (uniqueOptions.size !== RIDDLE_OPTION_COUNT) return null;

    return { question, options, answerIndex: parsed.data.answerIndex };
}

function extractJsonObject(raw: string): unknown | null {
    const fenced = raw.trim().match(/^```(?:json)?\s*([\s\S]*?)\s*```$/i);
    const body = (fenced?.[1] ?? raw).trim();
    const start = body.indexOf("{");
    const end = body.lastIndexOf("}");
    if (start < 0 || end <= start) return null;
    try {
        const parsed: unknown = JSON.parse(body.slice(start, end + 1));
        return parsed;
    } catch {
        return null;
    }
}

function normalizeCues(rawCues: unknown, pageCount: number, personality: Personality): StoryCue[] {
    const fallback = defaultStoryCues(pageCount, personality);
    const provided: readonly unknown[] = Array.isArray(rawCues) ? rawCues : [];
    return fallback.map((defaultCue, index) => {
        if (index === pageCount - 1) return "PROUD";
        const candidate = provided[index];
        return isStoryCue(candidate) ? candidate : defaultCue;
    });
}

function isStoryCue(value: unknown): value is StoryCue {
    return typeof value === "string" && STORY_CUES.some((cue) => cue === value);
}
