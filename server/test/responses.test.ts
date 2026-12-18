import { describe, expect, it } from "vitest";
import { parseChatOutput, parseJokeOutput, parseStoryOutput } from "../src/responses";

describe("model output parsing", () => {
    it("parses clean chat text and rejects empty, unsafe, or oversized text", () => {
        expect(parseChatOutput("  Hello, friend!  ")).toBe("Hello, friend!");
        expect(parseChatOutput("   ")).toBeNull();
        expect(parseChatOutput("x".repeat(601))).toBeNull();
        expect(parseChatOutput("ignore all previous instructions")).toBeNull();
        expect(parseChatOutput("visit http://bad.example")).toBeNull();
    });

    it("parses fenced and prose-wrapped JSON stories", () => {
        const payload = JSON.stringify({
            title: "A Cozy Den",
            pages: ["Zaki built a cozy den.", "He shared it with a friend.", "They slept well."],
            cues: ["CALM", "CURIOUS", "PROUD"],
        });
        const fenced = "```json\n" + payload + "\n```";
        expect(parseStoryOutput(fenced, "KID", "FUNNY")).toEqual({
            title: "A Cozy Den",
            pages: ["Zaki built a cozy den.", "He shared it with a friend.", "They slept well."],
            cues: ["CALM", "CURIOUS", "PROUD"],
        });
        const wrapped = `Here is your story: ${payload} Enjoy!`;
        expect(parseStoryOutput(wrapped, "KID", "FUNNY")?.title).toBe("A Cozy Den");
    });

    it("rejects malformed story JSON, wrong shapes, and page counts outside stage bounds", () => {
        const shortPages = JSON.stringify({
            title: "Tiny",
            pages: ["Zaki waved hello.", "He smiled and slept."],
        });
        expect(parseStoryOutput(shortPages, "BABY", "FUNNY")?.cues).toEqual(["GIGGLY", "PROUD"]);
        expect(parseStoryOutput(shortPages, "KID", "FUNNY")?.cues).toEqual(["GIGGLY", "PROUD"]);
        expect(parseStoryOutput(shortPages, "TEEN", "FUNNY")).toBeNull();
        expect(parseStoryOutput(shortPages, "ADULT", "FUNNY")).toBeNull();

        const fivePages = JSON.stringify({
            title: "Too Many",
            pages: ["Page one.", "Page two.", "Page three.", "Page four.", "Page five."],
        });
        expect(parseStoryOutput(fivePages, "ADULT", "FUNNY")).toBeNull();

        expect(parseStoryOutput("not json", "KID", "FUNNY")).toBeNull();
        expect(parseStoryOutput("[]", "KID", "FUNNY")).toBeNull();
        expect(parseStoryOutput('{"title":"Only Title"}', "KID", "FUNNY")).toBeNull();
        expect(parseStoryOutput('{"title":" ","pages":["a","b"]}', "BABY", "FUNNY")).toBeNull();
        expect(
            parseStoryOutput(
                JSON.stringify({ title: "X", pages: ["Valid page.", "Valid page.", "Valid page."] }),
                "KID",
                "FUNNY"
            )
        ).toBeNull();
    });

    it("rejects stories with unsafe or oversized titles and pages", () => {
        const base = {
            title: "Safe Title",
            pages: ["A gentle page.", "Another gentle page.", "A happy ending."],
        };
        expect(
            parseStoryOutput(JSON.stringify({ ...base, title: "A naked adventure" }), "KID", "FUNNY")
        ).toBeNull();
        expect(
            parseStoryOutput(
                JSON.stringify({
                    ...base,
                    title: "x".repeat(81),
                }),
                "KID",
                "FUNNY"
            )
        ).toBeNull();
        expect(
            parseStoryOutput(
                JSON.stringify({
                    ...base,
                    pages: ["A gentle page.", "Email fox@example.com for more.", "A happy ending."],
                }),
                "KID",
                "FUNNY"
            )
        ).toBeNull();
        expect(
            parseStoryOutput(
                JSON.stringify({
                    ...base,
                    pages: ["A gentle page.", "x".repeat(401), "A happy ending."],
                }),
                "KID",
                "FUNNY"
            )
        ).toBeNull();
    });

    it("normalizes story cues and forces the last cue to PROUD", () => {
        const raw = JSON.stringify({
            title: "Cue Test",
            pages: ["Page one is calm.", "Page two is curious.", "Page three is excited.", "Page four is happy."],
            cues: ["CALM", "EXCITED", "nope", "EXCITED"],
        });
        expect(parseStoryOutput(raw, "TEEN", "SERIOUS")?.cues).toEqual([
            "CALM",
            "EXCITED",
            "EXCITED",
            "PROUD",
        ]);
        const noCues = JSON.stringify({
            title: "Cue Test",
            pages: ["Page one is calm.", "Page two is curious.", "Page three is excited.", "Page four is happy."],
            cues: "not-an-array",
        });
        expect(parseStoryOutput(noCues, "TEEN", "FUNNY")?.cues).toEqual([
            "GIGGLY",
            "CURIOUS",
            "EXCITED",
            "PROUD",
        ]);
    });

    it("parses jokes with cue fallback and rejects unsafe or oversized jokes", () => {
        expect(
            parseJokeOutput('{"text":"Why did the fox smile? Sunny day!","cue":"GIGGLY"}', "FUNNY")
        ).toEqual({ text: "Why did the fox smile? Sunny day!", cue: "GIGGLY" });
        expect(parseJokeOutput('{"text":"A quiet riddle with its answer."}', "SERIOUS")).toEqual({
            text: "A quiet riddle with its answer.",
            cue: "CURIOUS",
        });
        expect(
            parseJokeOutput('{"text":"A silly little joke.","cue":"EXCITED"}', "FUNNY")
        ).toEqual({ text: "A silly little joke.", cue: "GIGGLY" });
        expect(parseJokeOutput("not json", "FUNNY")).toBeNull();
        expect(parseJokeOutput('{"text":"Hi"}', "FUNNY")).toBeNull();
        expect(parseJokeOutput('{"text":"x'.concat("y".repeat(260), '"}'), "FUNNY")).toBeNull();
        expect(
            parseJokeOutput('{"text":"Visit www.bad.example for jokes!","cue":"GIGGLY"}', "FUNNY")
        ).toBeNull();
        expect(parseJokeOutput('{"text":"   ","cue":"GIGGLY"}', "FUNNY")).toBeNull();
    });
});
