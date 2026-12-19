package app.zaki.pet.feature.chat.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.game.domain.GrowthStage
import javax.inject.Inject

/**
 * Fully offline Classic Mode replies. Stage picks the vocabulary level, personality shifts
 * the choice, and the language is always the app language. No network is used here.
 */
class ClassicChatResponder @Inject constructor() {

    fun reply(
        text: String,
        language: AiLanguage,
        stage: GrowthStage,
        personality: PetPersonality,
        turnIndex: Int
    ): String {
        val input = text.trim().lowercase()
        val pool = selectPool(input = input, language = language, stage = stage)
        val offset = if (personality == PetPersonality.SERIOUS) SERIOUS_OFFSET else FUNNY_OFFSET
        return pool[(turnIndex + offset).mod(pool.size)]
    }

    private fun selectPool(input: String, language: AiLanguage, stage: GrowthStage): List<String> = when {
        containsAny(input, JOKE_WORDS) -> jokePools.getValue(language).getValue(stage)
        containsAny(input, STORY_WORDS) -> storyPools.getValue(language).getValue(stage)
        containsAny(input, GREETING_WORDS) -> greetingPools.getValue(language).getValue(stage)
        containsAny(input, NAME_WORDS) -> namePools.getValue(language).getValue(stage)
        containsAny(input, SNACK_WORDS) -> snackPools.getValue(language).getValue(stage)
        else -> chatPools.getValue(language).getValue(stage)
    }

    private fun containsAny(input: String, words: List<String>): Boolean = words.any { word -> input.contains(word) }

    private companion object {
        const val SERIOUS_OFFSET = 1
        const val FUNNY_OFFSET = 0

        val JOKE_WORDS = listOf("joke", "funny", "laugh", "نكتة", "نكته", "مضحك", "اضحك", "ضحك")
        val STORY_WORDS = listOf("story", "tale", "حكاية", "حكايه", "قصة", "قصه")
        val GREETING_WORDS = listOf("hi", "hello", "hey", "salam", "سلام", "مرحبا", "مرحباً", "اهلا", "أهلا", "هلا")
        val NAME_WORDS = listOf("your name", "who are you", "اسمك", "من انت", "من أنت")
        val SNACK_WORDS = listOf("snack", "food", "eat", "favorite", "favourite", "وجبة", "طعام", "أكل", "اكل", "مفضل")

        val chatPools: Map<AiLanguage, Map<GrowthStage, List<String>>> = mapOf(
            AiLanguage.EN to mapOf(
                GrowthStage.BABY to listOf(
                    "Want to play a clap game? Clap, clap, giggle!",
                    "I like sunny naps and berry snacks!"
                ),
                GrowthStage.KID to listOf(
                    "Did you know fennec foxes have big ears for hearing tiny desert sounds?",
                    "Let's invent a silly creature together! Mine has three fluffy tails."
                ),
                GrowthStage.TEEN to listOf(
                    "Here's a desert riddle: what has a bed but never sleeps? A river!",
                    "I keep a map of stars in my pocket. What would you name a new one?"
                ),
                GrowthStage.ADULT to listOf(
                    "Every dune has a story. What would yours be about?",
                    "A calm evening is perfect for a good question. What makes you curious today?"
                )
            ),
            AiLanguage.AR to mapOf(
                GrowthStage.BABY to listOf(
                    "هل نلعب لعبة التصفيق؟ صفّق، صفّق، ثم اضحك!",
                    "أحب القيلولة تحت الشمس وتناول التوت!"
                ),
                GrowthStage.KID to listOf(
                    "هل تعلم أن للثعلب الفنّك أذنين كبيرتين تسمعان أصغر أصوات الصحراء؟",
                    "لنخترع مخلوقًا مضحكًا معًا! مخلوقي له ثلاثة ذيول ناعمة."
                ),
                GrowthStage.TEEN to listOf(
                    "لغز صحراوي: ما الشيء الذي له سرير ولا ينام أبدًا؟ النهر!",
                    "أحمل خريطة نجوم في جيبي. ماذا تسمي نجمًا جديدًا؟"
                ),
                GrowthStage.ADULT to listOf(
                    "لكل كثيب رملي حكاية. عن ماذا ستكون حكايتك؟",
                    "المساء الهادئ مثالي لسؤال جميل. ما الذي يثير فضولك اليوم؟"
                )
            )
        )

        val jokePools: Map<AiLanguage, Map<GrowthStage, List<String>>> = mapOf(
            AiLanguage.EN to mapOf(
                GrowthStage.BABY to listOf(
                    "Why did Zaki hop? The sand was too hot for his toes!",
                    "What do you call a sleepy sun? A yawn-star!"
                ),
                GrowthStage.KID to listOf(
                    "Why did the cactus laugh? Zaki told it a prickly pun!",
                    "What did the lizard say? “See you later, alligator—oops, I'm a lizard!”"
                ),
                GrowthStage.TEEN to listOf(
                    "I told my camel a joke about oats. It said, “That's a lot of chaff.”",
                    "Why did the falcon fail math? It kept winging the answers!"
                ),
                GrowthStage.ADULT to listOf(
                    "The teapot started a poetry club. The kettle was too steamed to join.",
                    "Why did Zaki bring a ladder to the library? Stories on the higher shelf!"
                )
            ),
            AiLanguage.AR to mapOf(
                GrowthStage.BABY to listOf(
                    "لماذا قفز زكي؟ لأن الرمل كان حارًا على أصابعه الصغيرة!",
                    "ماذا نسمي الشمس النعسانة؟ نجمة التثاؤب!"
                ),
                GrowthStage.KID to listOf(
                    "لماذا ضحك الصبار؟ لأن زكي أخبره بنكتة شوكية!",
                    "ماذا قالت السحلية؟ «إلى اللقاء قريبًا يا صديقي!»"
                ),
                GrowthStage.TEEN to listOf(
                    "أخبرت جملي نكتة عن الشوفان، فقال: «هذا كثير من القش!»",
                    "لماذا رسب الصقر في الرياضيات؟ لأنه كان يجنح دائمًا إلى الإجابات!"
                ),
                GrowthStage.ADULT to listOf(
                    "أسّس إبريق الشاي ناديًا للشعر، لكن الغلاية كانت مشتعلة أكثر من اللازم!",
                    "لماذا أحضر زكي سلّمًا إلى المكتبة؟ لأن أجمل الحكايات على الرفوف العليا!"
                )
            )
        )

        val storyPools: Map<AiLanguage, Map<GrowthStage, List<String>>> = mapOf(
            AiLanguage.EN to mapOf(
                GrowthStage.BABY to listOf(
                    "Once upon a time, Zaki found a tiny glowing pebble. It hummed a sleepy song!",
                    "Little Zaki met a cloud that dropped one cool raindrop on his nose. Plip!"
                ),
                GrowthStage.KID to listOf(
                    "Long ago, Zaki followed a trail of cool footprints across the warm sand. Where did they lead?",
                    "One morning, a palm tree sneezed and scattered shiny dates everywhere. Zaki had an idea!"
                ),
                GrowthStage.TEEN to listOf(
                    "There was once a lantern that only lit up when someone told the truth " +
                        "kindly. Zaki decided to test it.",
                    "In an oasis hidden by mist, Zaki found a map with one missing corner and a riddle on the back."
                ),
                GrowthStage.ADULT to listOf(
                    "A quiet caravan once traded stories instead of spices. Zaki brought the " +
                        "first tale—and the whole desert listened.",
                    "Old books in the starlight den whispered when nobody read them. " +
                        "Zaki opened the dustiest cover first."
                )
            ),
            AiLanguage.AR to mapOf(
                GrowthStage.BABY to listOf(
                    "في قديم الزمان، وجد زكي حصاة صغيرة متوهجة كانت تدندن أغنية هادئة!",
                    "قابل زكي الصغير سحابةً أسقطت قطرة ماء باردة على أنفه. طق!"
                ),
                GrowthStage.KID to listOf(
                    "منذ زمن بعيد، تبع زكي آثار أقدام باردة على الرمل الدافئ. إلى أين كانت تقود؟",
                    "في صباح يوم، عطست نخلة وتناثرت التمرات اللامعة في كل مكان. وكان لزكي فكرة!"
                ),
                GrowthStage.TEEN to listOf(
                    "كان هناك فانوس لا يضيء إلا عندما يقول أحدهم الحقيقة بلطف. فقرر زكي أن يجربه.",
                    "في واحة تحجبها الضباب، وجد زكي خريطة ناقصة الزاوية وعليها لغز في ظهرها."
                ),
                GrowthStage.ADULT to listOf(
                    "كانت قافلة هادئة تتاجر بالحكايات بدل التوابل. روى زكي الحكاية الأولى، فأنصتت الصحراء كلها.",
                    "كانت الكتب القديمة في عرين النجوم تهمس إذا لم يقرأها أحد. ففتح زكي أغبر الأغلفة أولًا."
                )
            )
        )

        val greetingPools: Map<AiLanguage, Map<GrowthStage, List<String>>> = mapOf(
            AiLanguage.EN to mapOf(
                GrowthStage.BABY to listOf(
                    "Hi! I'm Zaki. I'm so happy you're here!",
                    "Hello, friend! Zaki loves seeing you!"
                ),
                GrowthStage.KID to listOf(
                    "Hello! Zaki the fennec is ready for a chat.",
                    "Hi there! My big ears heard you coming!"
                ),
                GrowthStage.TEEN to listOf(
                    "Hey! Zaki here—ready to trade riddles and stories.",
                    "Hello! The desert breeze brought you just in time."
                ),
                GrowthStage.ADULT to listOf(
                    "Hello! It's a calm desert evening—perfect for a good talk.",
                    "Welcome! Pull up a warm patch of sand and tell me about your day."
                )
            ),
            AiLanguage.AR to mapOf(
                GrowthStage.BABY to listOf(
                    "مرحبًا! أنا زكي، وأنا سعيد جدًا بوجودك!",
                    "أهلًا يا صديقي! زكي يحب رؤيتك!"
                ),
                GrowthStage.KID to listOf(
                    "أهلًا! زكي الثعلب الفنّك جاهز للحديث معك.",
                    "مرحبًا! أذناي الكبيرتان سمعتا خطواتك!"
                ),
                GrowthStage.TEEN to listOf(
                    "مرحبًا! أنا زكي، جاهز لتبادل الألغاز والحكايات.",
                    "أهلًا! نسيم الصحراء جاء بك في الوقت المناسب."
                ),
                GrowthStage.ADULT to listOf(
                    "أهلًا بك! مساء هادئ في الصحراء، مثالي لحديث جميل.",
                    "أهلًا! اجلس على رمل دافئ وأخبرني عن يومك."
                )
            )
        )

        val namePools: Map<AiLanguage, Map<GrowthStage, List<String>>> = mapOf(
            AiLanguage.EN to mapOf(
                GrowthStage.BABY to
                    listOf("My name is Zaki! I'm a little fennec fox.", "I'm Zaki! I have big ears and a fluffy tail."),
                GrowthStage.KID to
                    listOf(
                        "I'm Zaki, a curious fennec fox from the sunny desert.",
                        "My name is Zaki! I love giggles and starry nights."
                    ),
                GrowthStage.TEEN to
                    listOf(
                        "I'm Zaki, your fennec friend and collector of desert riddles.",
                        "Zaki here! Explorer, storyteller and snack fan."
                    ),
                GrowthStage.ADULT to
                    listOf(
                        "I'm Zaki, a fennec fox who has wandered many dunes and brought their stories home.",
                        "My name is Zaki. I've grown up listening to the desert's quiet tales."
                    )
            ),
            AiLanguage.AR to mapOf(
                GrowthStage.BABY to listOf("اسمي زكي! أنا ثعلب فنّك صغير.", "أنا زكي! أذناي كبيرتان وذيلی ناعم."),
                GrowthStage.KID to
                    listOf("أنا زكي، ثعلب فنّك فضولي من الصحراء المشمسة.", "اسمي زكي! أحب الضحك وليالي النجوم."),
                GrowthStage.TEEN to
                    listOf(
                        "أنا زكي، صديقك الفنّك ومجمع ألغاز الصحراء.",
                        "معك زكي! مستكشف وراوي حكايات ومحب للوجبات الخفيفة."
                    ),
                GrowthStage.ADULT to
                    listOf(
                        "أنا زكي، ثعلب فنّك جاب كثبانًا كثيرة وعاد بحكاياتها.",
                        "اسمي زكي. كبرت وأنا أستمع إلى همسات الصحراء."
                    )
            )
        )

        val snackPools: Map<AiLanguage, Map<GrowthStage, List<String>>> = mapOf(
            AiLanguage.EN to mapOf(
                GrowthStage.BABY to listOf("I love sweet berries! Nom nom.", "Berries are my favorite little snack!"),
                GrowthStage.KID to
                    listOf("Crunchy crickets are my favorite!", "Sweet berries and crunchy crickets—yum!"),
                GrowthStage.TEEN to
                    listOf("Fig feast! Sweet and crunchy.", "I'd pick sweet figs after a long dune walk."),
                GrowthStage.ADULT to
                    listOf("Golden pomegranate—a royal treat!", "A ripe pomegranate is worth the climb.")
            ),
            AiLanguage.AR to mapOf(
                GrowthStage.BABY to listOf("أحب التوت الحلو! نم نم.", "التوت هو وجبتي المفضلة الصغيرة!"),
                GrowthStage.KID to listOf("الصراصير المقرمشة هي المفضلة لدي!", "التوت الحلو والصراصير المقرمشة—يم يم!"),
                GrowthStage.TEEN to listOf("وليمة التين! حلوة ومقرمشة.", "أختار التين الحلو بعد مشي طويل على الكثبان."),
                GrowthStage.ADULT to listOf("الرمان الذهبي—مكافأة ملكية!", "الرمان الناضج يستحق عناء التسلق.")
            )
        )
    }
}
