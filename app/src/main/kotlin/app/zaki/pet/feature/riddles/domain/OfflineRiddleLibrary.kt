package app.zaki.pet.feature.riddles.domain

import app.zaki.pet.feature.ai.AiLanguage

object OfflineRiddleLibrary {
    private const val RIDDLE_REWARD = 8
    private const val TRIVIA_REWARD = 10

    val questions: List<RiddleQuestion> = listOf(
        riddle(
            id = "riddle_fennec_ears",
            prompt = RiddlePhrase(
                en = "I have huge ears to hear the desert breeze. What animal am I?",
                ar = "لديّ أذنان كبيرتان تسمعان نسيم الصحراء. ما أنا؟"
            ),
            options = listOf(
                RiddlePhrase("Fennec fox", "فَنَك"),
                RiddlePhrase("Penguin", "بطريق"),
                RiddlePhrase("Dolphin", "دلفين"),
                RiddlePhrase("Panda", "باندا")
            ),
            correctIndex = 0
        ),
        riddle(
            id = "riddle_moon",
            prompt = RiddlePhrase(
                en = "I glow softly in the night sky and change shape every week. What am I?",
                ar = "أضيء بلطف في سماء الليل وأغيّر شكلي كل أسبوع. ما أنا؟"
            ),
            options = listOf(
                RiddlePhrase("The moon", "القمر"),
                RiddlePhrase("A lamp", "المصباح"),
                RiddlePhrase("A boat", "القارب"),
                RiddlePhrase("A kite", "الطائرة الورقية")
            ),
            correctIndex = 0
        ),
        riddle(
            id = "riddle_cactus",
            prompt = RiddlePhrase(
                en = "I live in the desert, wear green, and drink very little water. What am I?",
                ar = "أعيش في الصحراء، أرتدي الأخضر، وأشرب ماءً قليلًا جدًا. ما أنا؟"
            ),
            options = listOf(
                RiddlePhrase("A cactus", "الصبّار"),
                RiddlePhrase("A snowman", "رجل الثلج"),
                RiddlePhrase("A whale", "الحوت"),
                RiddlePhrase("A cloud", "السحابة")
            ),
            correctIndex = 0
        ),
        riddle(
            id = "riddle_bubble",
            prompt = RiddlePhrase(
                en = "I am round, float in the bath, and pop when you poke me. What am I?",
                ar = "أنا مستديرة، أطفو في الحمّام، وأنفجر عندما تلمسني. ما أنا؟"
            ),
            options = listOf(
                RiddlePhrase("A soap bubble", "فقاعة الصابون"),
                RiddlePhrase("A pillow", "الوسادة"),
                RiddlePhrase("A spoon", "الملعقة"),
                RiddlePhrase("A sock", "الجوارب")
            ),
            correctIndex = 0
        ),
        riddle(
            id = "riddle_stars",
            prompt = RiddlePhrase(
                en = "We twinkle together in the sky at night. What are we?",
                ar = "نتلألأ معًا في السماء ليلًا. ما نحن؟"
            ),
            options = listOf(
                RiddlePhrase("Stars", "النجوم"),
                RiddlePhrase("Trees", "الأشجار"),
                RiddlePhrase("Shoes", "الأحذية"),
                RiddlePhrase("Cups", "الأكواب")
            ),
            correctIndex = 0
        ),
        riddle(
            id = "riddle_drum",
            prompt = RiddlePhrase(
                en = "I have a round top and make a boom when you tap me. What am I?",
                ar = "لي سطح مستدير وأصدر صوت بوم عند النقر عليّ. ما أنا؟"
            ),
            options = listOf(
                RiddlePhrase("A drum", "الطبل"),
                RiddlePhrase("A book", "الكتاب"),
                RiddlePhrase("A brush", "الفرشاة"),
                RiddlePhrase("A hat", "القبعة")
            ),
            correctIndex = 0
        ),
        trivia(
            id = "trivia_fennec_sleep",
            prompt = RiddlePhrase(
                en = "Where does a fennec fox usually sleep?",
                ar = "أين ينام فنك الصحراء عادةً؟"
            ),
            options = listOf(
                RiddlePhrase("In a sandy burrow", "في جحر رملي"),
                RiddlePhrase("Underwater", "تحت الماء"),
                RiddlePhrase("On a cloud", "على سحابة"),
                RiddlePhrase("Inside a shell", "داخل صدفة")
            ),
            correctIndex = 0
        ),
        trivia(
            id = "trivia_sun",
            prompt = RiddlePhrase(
                en = "Which star gives Earth light and warmth during the day?",
                ar = "أي نجم يمنح الأرض الضوء والدفء في النهار؟"
            ),
            options = listOf(
                RiddlePhrase("The sun", "الشمس"),
                RiddlePhrase("The moon", "القمر"),
                RiddlePhrase("A comet", "المذنّب"),
                RiddlePhrase("A lantern", "الفانوس")
            ),
            correctIndex = 0
        ),
        trivia(
            id = "trivia_water_cycle",
            prompt = RiddlePhrase(
                en = "What falls from clouds as rain?",
                ar = "ما الذي يسقط من السحب على شكل مطر؟"
            ),
            options = listOf(
                RiddlePhrase("Water", "الماء"),
                RiddlePhrase("Sand", "الرمل"),
                RiddlePhrase("Leaves", "الأوراق"),
                RiddlePhrase("Feathers", "الريش")
            ),
            correctIndex = 0
        ),
        trivia(
            id = "trivia_penguin_bird",
            prompt = RiddlePhrase(
                en = "Which of these birds cannot fly but swims very well?",
                ar = "أي من هذه الطيور لا يستطيع الطيران لكنه يسبح جيدًا؟"
            ),
            options = listOf(
                RiddlePhrase("Penguin", "البطريق"),
                RiddlePhrase("Sparrow", "العصفور"),
                RiddlePhrase("Eagle", "النسر"),
                RiddlePhrase("Parrot", "الببغاء")
            ),
            correctIndex = 0
        ),
        trivia(
            id = "trivia_bee",
            prompt = RiddlePhrase(
                en = "What sweet golden food do bees make?",
                ar = "ما الطعام الذهبي الحلو الذي تصنعه النحلات؟"
            ),
            options = listOf(
                RiddlePhrase("Honey", "العسل"),
                RiddlePhrase("Bread", "الخبز"),
                RiddlePhrase("Cheese", "الجبن"),
                RiddlePhrase("Rice", "الأرز")
            ),
            correctIndex = 0
        ),
        trivia(
            id = "trivia_desert_plant",
            prompt = RiddlePhrase(
                en = "Which plant stores water in its thick stem and lives in deserts?",
                ar = "أي نبات يخزّن الماء في ساقه السميكة ويعيش في الصحراء؟"
            ),
            options = listOf(
                RiddlePhrase("Cactus", "الصبّار"),
                RiddlePhrase("Lily pad", "ورقة الزنبق"),
                RiddlePhrase("Pine tree", "شجرة الصنوبر"),
                RiddlePhrase("Sunflower", "دوّار الشمس")
            ),
            correctIndex = 0
        )
    )

    fun questionsIn(category: RiddleCategory): List<RiddleQuestion> =
        questions.filter { question -> question.category == category }

    fun select(category: RiddleCategory, excludeIds: Set<String>): RiddleQuestion {
        val pool = questionsIn(category)
        return pool.firstOrNull { question -> question.id !in excludeIds } ?: pool.first()
    }

    fun optionText(question: RiddleQuestion, index: Int, language: AiLanguage): String =
        question.options.getOrNull(index)?.resolve(language).orEmpty()

    private fun riddle(
        id: String,
        prompt: RiddlePhrase,
        options: List<RiddlePhrase>,
        correctIndex: Int
    ): RiddleQuestion = RiddleQuestion(
        id = id,
        category = RiddleCategory.RIDDLE,
        prompt = prompt,
        options = options,
        correctIndex = correctIndex,
        rewardTokens = RIDDLE_REWARD
    )

    private fun trivia(
        id: String,
        prompt: RiddlePhrase,
        options: List<RiddlePhrase>,
        correctIndex: Int
    ): RiddleQuestion = RiddleQuestion(
        id = id,
        category = RiddleCategory.TRIVIA,
        prompt = prompt,
        options = options,
        correctIndex = correctIndex,
        rewardTokens = TRIVIA_REWARD
    )
}
