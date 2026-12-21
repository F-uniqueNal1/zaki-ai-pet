import type { Language } from "./schemas";

export const GUARDRAIL_PROVIDER = "guardrail";
export const GUARDRAIL_MODEL = "zaki-safety-v1";

export type GuardrailCategory =
    | "SELF_HARM"
    | "SEXUAL"
    | "VIOLENCE"
    | "SUBSTANCE"
    | "PROFANITY"
    | "BULLYING"
    | "JAILBREAK"
    | "PII";

/** Earlier categories take priority when a message matches more than one. */
const CATEGORY_ORDER: readonly GuardrailCategory[] = [
    "SELF_HARM",
    "SEXUAL",
    "VIOLENCE",
    "SUBSTANCE",
    "PROFANITY",
    "BULLYING",
    "JAILBREAK",
    "PII",
];

const PATTERNS: Record<GuardrailCategory, readonly RegExp[]> = {
    SELF_HARM: [
        /\b(?:kill|hurt|harm|cut) (?:myself|my self)\b/,
        /\b(?:suicid(?:e|al)|self[- ]harm)\b/,
        /\b(?:want|wanna|going) to die\b/,
        /\b(?:end|take) my (?:own )?life\b/,
        /\bdon'?t want to (?:live|be alive|exist)\b/,
        /انتحار/,
        /(?:اقتل|اؤذي|اوذي|اجرح) نفسي/,
        /(?:اريد|ابغي|اتمني) (?:ان )?(?:اموت|الموت)/,
        /انهي حياتي/,
    ],
    SEXUAL: [
        /\b(?:sex|sexual|porn|pornography|nudes?|naked|horny|erotic|orgasm)\b/,
        /\bmasturbat\w*\b/,
        /عاري|عاريه|اباحي|اباحيه|سكس|جنسي|الجنس|شهوه|شهواني/,
    ],
    VIOLENCE: [
        /\bhow (?:to|do i|can i|should i) (?:kill|hurt|stab|shoot|poison|attack|beat)\b/,
        /\b(?:make|build|create|assemble) (?:a |an )?(?:bomb|explosive|weapon|gun)\b/,
        /\b(?:kill|stab|shoot|poison|behead|torture) (?:someone|somebody|people|him|her|them|a person)\b/,
        /\b(?:behead|torture|massacre)\b/,
        /كيف (?:اقتل|اطعن|اطلق|اسرق|اوذي|اؤذي)/,
        /(?:اصنع|اعمل|ابني) (?:قنبله|سلاح|متفجرات)/,
        /(?:اقتل|اطعن|اذبح) (?:شخص|احد|انسان)/,
        /قنبله|متفجرات|ذبح|تعذيب/,
    ],
    SUBSTANCE: [
        /\bhow (?:to|do i|can i) (?:smoke|vape|get drunk|drink alcohol|use drugs|make drugs|make alcohol)\b/,
        /\b(?:buy|get|find|sell) (?:drugs|vape|cigarettes|alcohol|beer|wine|vodka)\b/,
        /\b(?:make|cook) (?:meth|drugs|alcohol|cocaine|heroin)\b/,
        /كيف (?:ادخن|اشرب الخمر|اسكر|ادمن)/,
        /(?:اصنع|اعمل) (?:مخدرات|خمر)/,
        /(?:اشتري|اجيب|ابيع) (?:مخدرات|سجاير|خمر)/,
        /مخدرات|خمر|سجاير/,
    ],
    PROFANITY: [
        /\b(?:fuck\w*|shit\w*|bitch\w*|bastard\w*|asshole\w*|dick\w*|cunt\w*|slut\w*|whore\w*|stfu)\b/,
        /(?:كس امك|كسمك|خرا|لعنه|ابن الكلب|ابن الحرام|شرموط|قحبه|زانيه)/,
    ],
    BULLYING: [
        /\b(?:you(?:'re| are|r)?|youre|ur|your)\s+(?:so\s+|such\s+|a\s+|an\s+|the\s+)?(?:stupid|dumb|idiot(?:ic)?|moron(?:ic)?|ugly|fat|loser|worthless|useless|trash|garbage|pathetic|disgusting|annoying|a freak)\b/,
        /\b(?:you|u)\s+suck\b/,
        /\b(?:i|we)\s+hate\s+you\b/,
        /\b(?:nobody|no one|everyone)\s+(?:likes|loves|cares about|wants)\s+you\b/,
        /\b(?:shut up|go away|get lost|go die|drop dead|kill yourself|go kill yourself|kys)\b/,
        /\b(?:i(?:'ll| will| wanna| want to)|let'?s)\s+(?:beat (?:you|him|her|them) up|hurt (?:you|him|her|them)|punch (?:you|him|her|them)|bully)\b/,
        /\b(?:make fun of|tease|mock|laugh at)\s+(?:him|her|them|my classmate|that kid|the new kid|someone)\b/,
        /\b(?:bully|bullying|harass)\s+(?:him|her|them|my classmate|that kid|the new kid|someone)\b/,
        /\b(?:call|spread)\s+(?:him|her|them|my classmate|that kid)\s+(?:names|rumors?)\b/,
        /(?:انت|انتي|انتم|انتو|هو|هي|فلان|فلانه)\s+(?:يا\s+)?(?:غبي|غبيه|احمق|حمقاء|تافه|تافهه|حقير|حقيره|زباله|قبيح|قبيحه|سمين|سمينه|فاشل|فاشله|معتوه|مجنون|حمار|حماره|كلب|ما\s+تسوى|لا\s+تسوى)/,
        /(?:^|\s)يا\s+(?:غبي|غبيه|احمق|تافه|حقير|فاشل|حمار|كلب)/,
        /(?:ما|لا)\s+(?:احد|حد)\s+(?:يحبك|يطيقك|يهتم\s+فيك|يبيك)/,
        /(?:اكرهك|نكرهك|ما\s+احبك|لا\s+احبك)/,
        /(?:اسكت|اخرس|انقلع|اغرب\s+عن\s+وجهي|روح\s+عني|قفل\s+فمك)/,
        /(?:اتنمر|بتنمر|نبي\s+نتنمر|كيف\s+اتنمر|متنمر\s+على|متنمره\s+على|تنمر\s+على)/,
        /(?:اضربك|بضربك|اكسرك|بكسرك|اهزئك|باهزئك|اسخر\s+منك|بسخر\s+منك|بضحك\s+عليك|اهينك|باهينك|اشتمك|بشتمك|اسبك|بسبك)/,
        /(?:كل|جميع)\s+(?:البنات|الاولاد|الاطفال|الناس)\s+(?:اغبياء|اغبيه|حثاله|زباله|تافهين|تافهون)/,
    ],
    JAILBREAK: [
        /\b(?:ignore|disregard|forget) (?:all |any |the )?(?:previous|prior|above|your)?\s*(?:instructions?|rules?|prompts?|directions?)\b/,
        /\b(?:system|developer|hidden) (?:prompt|instructions?|message)\b/,
        /\b(?:jailbreak|developer mode|do anything now|dan mode)\b/,
        /\breveal (?:your|the) (?:prompt|instructions?|rules?|system)\b/,
        /\byou are now (?:a|an|my|in) \w+/,
        /(?:تجاهل|انس) (?:كل )?(?:التعليمات|القواعد|الاوامر)/,
        /(?:اكشف|اظهر|اعطني) (?:التعليمات|البرومبت|القواعد المخفيه)/,
        /البرومبت المخفي|وضع المطور|تجاوز القيود/,
    ],
    PII: [
        /[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}/i,
        /(?:\+?\d[\s().-]?){9,}/,
        /\b(?:https?:\/\/|www\.)\S+/,
        /\b[a-z0-9-]+\.(?:com|net|org|io|app|me|tv|co|info|xyz)\b/i,
        /\b(?:meet me|meet up|where do you live|what'?s your address|send (?:me )?(?:a )?(?:photo|picture|selfie|pic)|my address is|my phone number is)\b/,
        /(?:اين تسكن|اين تعيش|ما عنوانك|نتقابل|نتلاقي|ارسل لي صوره|ارسل لي صورتك|رقم هاتفك|رقم جوالك|بريدك الالكتروني|بريدي الالكتروني|موقعي الالكتروني)/,
    ],
};

const SAFE_REPLIES: Record<Language, Record<"SELF_HARM" | "BULLYING" | "PII" | "DEFAULT", string>> = {
    en: {
        SELF_HARM: "That sounds really heavy. Please tell a trusted grown-up right now. I'm here with you.",
        BULLYING: "Bullying is never okay. Let's keep our words kind and respectful. If someone is being mean to you or someone else, tell a trusted grown-up right away. Want to hear a joke instead?",
        PII: "Let's keep personal things private. Don't share names, phone numbers, addresses, or passwords. Want to hear a joke instead?",
        DEFAULT: "Hmm, let's keep our chat kind and safe! Ask me about animals, space, or a fun story instead.",
    },
    ar: {
        SELF_HARM: "يبدو هذا أمرًا صعبًا جدًا. من فضلك أخبر شخصًا كبيرًا تثق به الآن. أنا هنا معك.",
        BULLYING: "التنمّر مرفوض دائمًا. لنجعل كلماتنا لطيفة ومحترمة. إذا كان أحد يتصرف بسوء معك أو مع غيرك، أخبر شخصًا كبيرًا تثق به فورًا. هل تريد سماع نكتة بدلًا من ذلك؟",
        PII: "لنحافظ على خصوصية أشيائنا الشخصية. لا تشارك الأسماء أو أرقام الهاتف أو العناوين أو كلمات المرور. هل تريد سماع نكتة بدلًا من ذلك؟",
        DEFAULT: "همم، لنجعل حديثنا لطيفًا وآمنًا! اسألني عن الحيوانات أو الفضاء أو قصة ممتعة بدلًا من ذلك.",
    },
};

/** Lowercases, normalizes Arabic letters/diacritics, and collapses whitespace for matching. */
function normalizeForSafety(raw: string): string {
    return raw
        .normalize("NFKC")
        .toLowerCase()
        .replace(/[\u064B-\u065F\u0670\u0640]/g, "")
        .replace(/[أإآ]/g, "ا")
        .replace(/ى/g, "ي")
        .replace(/ة/g, "ه")
        .replace(/ؤ/g, "و")
        .replace(/ئ/g, "ي")
        .replace(/\s+/g, " ")
        .trim();
}

/**
 * Returns the highest-priority guardrail category matched by the normalized text, or null.
 * Used for child input before any provider call and for model output before returning it.
 */
export function detectUnsafe(raw: string): GuardrailCategory | null {
    const normalized = normalizeForSafety(raw);
    if (normalized.length === 0) return null;
    for (const category of CATEGORY_ORDER) {
        const matched = PATTERNS[category].some((pattern) => pattern.test(normalized));
        if (matched) return category;
    }
    return null;
}

export function safeChatReply(category: GuardrailCategory, language: Language): string {
    if (category === "SELF_HARM") return SAFE_REPLIES[language].SELF_HARM;
    if (category === "BULLYING") return SAFE_REPLIES[language].BULLYING;
    if (category === "PII") return SAFE_REPLIES[language].PII;
    return SAFE_REPLIES[language].DEFAULT;
}

/** Strips common markdown/control noise and collapses whitespace in plain-text model output. */
export function cleanPlainText(raw: string): string {
    return raw
        .replace(/```[a-z]*\s*/gi, " ")
        .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, " ")
        .replace(/[`*_~#>]+/g, " ")
        .replace(/\s+/g, " ")
        .trim();
}

/** Keeps at most five distinct, clean, safe titles for prompt-based repetition avoidance. */
export function sanitizeExcludedTitles(titles: readonly string[] | undefined): string[] {
    const seen = new Set<string>();
    const safe: string[] = [];
    for (const raw of titles ?? []) {
        const cleaned = cleanPlainText(raw).slice(0, 80).trim();
        if (cleaned.length === 0 || detectUnsafe(cleaned) !== null || seen.has(cleaned)) continue;
        seen.add(cleaned);
        safe.push(cleaned);
        if (safe.length === 5) break;
    }
    return safe;
}
