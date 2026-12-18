package app.zaki.pet.feature.stories.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage

object OfflineStoryLibrary {

    const val STORY_BABY_FUNNY_ID = "story_baby_funny"
    const val STORY_BABY_SERIOUS_ID = "story_baby_serious"
    const val STORY_KID_FUNNY_ID = "story_kid_funny"
    const val STORY_KID_SERIOUS_ID = "story_kid_serious"
    const val STORY_TEEN_FUNNY_ID = "story_teen_funny"
    const val STORY_TEEN_SERIOUS_ID = "story_teen_serious"
    const val STORY_ADULT_FUNNY_ID = "story_adult_funny"
    const val STORY_ADULT_SERIOUS_ID = "story_adult_serious"

    const val JOKE_BABY_FUNNY_1_ID = "joke_baby_funny_1"
    const val JOKE_BABY_FUNNY_2_ID = "joke_baby_funny_2"
    const val JOKE_BABY_SERIOUS_1_ID = "joke_baby_serious_1"
    const val JOKE_BABY_SERIOUS_2_ID = "joke_baby_serious_2"
    const val JOKE_KID_FUNNY_1_ID = "joke_kid_funny_1"
    const val JOKE_KID_FUNNY_2_ID = "joke_kid_funny_2"
    const val JOKE_KID_SERIOUS_1_ID = "joke_kid_serious_1"
    const val JOKE_KID_SERIOUS_2_ID = "joke_kid_serious_2"
    const val JOKE_TEEN_FUNNY_1_ID = "joke_teen_funny_1"
    const val JOKE_TEEN_FUNNY_2_ID = "joke_teen_funny_2"
    const val JOKE_TEEN_SERIOUS_1_ID = "joke_teen_serious_1"
    const val JOKE_TEEN_SERIOUS_2_ID = "joke_teen_serious_2"
    const val JOKE_ADULT_FUNNY_1_ID = "joke_adult_funny_1"
    const val JOKE_ADULT_FUNNY_2_ID = "joke_adult_funny_2"
    const val JOKE_ADULT_SERIOUS_1_ID = "joke_adult_serious_1"
    const val JOKE_ADULT_SERIOUS_2_ID = "joke_adult_serious_2"

    val stories: List<Story> = listOf(
        Story(
            id = STORY_BABY_FUNNY_ID,
            stage = GrowthStage.BABY,
            personality = PetPersonality.FUNNY,
            cues = listOf(StoryCue.EXCITED, StoryCue.GIGGLY, StoryCue.PROUD)
        ),
        Story(
            id = STORY_BABY_SERIOUS_ID,
            stage = GrowthStage.BABY,
            personality = PetPersonality.SERIOUS,
            cues = listOf(StoryCue.CALM, StoryCue.CURIOUS, StoryCue.PROUD)
        ),
        Story(
            id = STORY_KID_FUNNY_ID,
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY,
            cues = listOf(StoryCue.EXCITED, StoryCue.GIGGLY, StoryCue.PROUD)
        ),
        Story(
            id = STORY_KID_SERIOUS_ID,
            stage = GrowthStage.KID,
            personality = PetPersonality.SERIOUS,
            cues = listOf(StoryCue.CALM, StoryCue.CURIOUS, StoryCue.PROUD)
        ),
        Story(
            id = STORY_TEEN_FUNNY_ID,
            stage = GrowthStage.TEEN,
            personality = PetPersonality.FUNNY,
            cues = listOf(StoryCue.GIGGLY, StoryCue.EXCITED, StoryCue.CURIOUS, StoryCue.PROUD)
        ),
        Story(
            id = STORY_TEEN_SERIOUS_ID,
            stage = GrowthStage.TEEN,
            personality = PetPersonality.SERIOUS,
            cues = listOf(StoryCue.CALM, StoryCue.CURIOUS, StoryCue.EXCITED, StoryCue.PROUD)
        ),
        Story(
            id = STORY_ADULT_FUNNY_ID,
            stage = GrowthStage.ADULT,
            personality = PetPersonality.FUNNY,
            cues = listOf(StoryCue.EXCITED, StoryCue.GIGGLY, StoryCue.CURIOUS, StoryCue.PROUD)
        ),
        Story(
            id = STORY_ADULT_SERIOUS_ID,
            stage = GrowthStage.ADULT,
            personality = PetPersonality.SERIOUS,
            cues = listOf(StoryCue.CALM, StoryCue.CURIOUS, StoryCue.GIGGLY, StoryCue.PROUD)
        )
    )

    val jokes: List<Joke> = listOf(
        joke(JOKE_BABY_FUNNY_1_ID, GrowthStage.BABY, PetPersonality.FUNNY),
        joke(JOKE_BABY_FUNNY_2_ID, GrowthStage.BABY, PetPersonality.FUNNY),
        joke(JOKE_BABY_SERIOUS_1_ID, GrowthStage.BABY, PetPersonality.SERIOUS),
        joke(JOKE_BABY_SERIOUS_2_ID, GrowthStage.BABY, PetPersonality.SERIOUS),
        joke(JOKE_KID_FUNNY_1_ID, GrowthStage.KID, PetPersonality.FUNNY),
        joke(JOKE_KID_FUNNY_2_ID, GrowthStage.KID, PetPersonality.FUNNY),
        joke(JOKE_KID_SERIOUS_1_ID, GrowthStage.KID, PetPersonality.SERIOUS),
        joke(JOKE_KID_SERIOUS_2_ID, GrowthStage.KID, PetPersonality.SERIOUS),
        joke(JOKE_TEEN_FUNNY_1_ID, GrowthStage.TEEN, PetPersonality.FUNNY),
        joke(JOKE_TEEN_FUNNY_2_ID, GrowthStage.TEEN, PetPersonality.FUNNY),
        joke(JOKE_TEEN_SERIOUS_1_ID, GrowthStage.TEEN, PetPersonality.SERIOUS),
        joke(JOKE_TEEN_SERIOUS_2_ID, GrowthStage.TEEN, PetPersonality.SERIOUS),
        joke(JOKE_ADULT_FUNNY_1_ID, GrowthStage.ADULT, PetPersonality.FUNNY),
        joke(JOKE_ADULT_FUNNY_2_ID, GrowthStage.ADULT, PetPersonality.FUNNY),
        joke(JOKE_ADULT_SERIOUS_1_ID, GrowthStage.ADULT, PetPersonality.SERIOUS),
        joke(JOKE_ADULT_SERIOUS_2_ID, GrowthStage.ADULT, PetPersonality.SERIOUS)
    )

    fun storyById(storyId: String): Story? = stories.firstOrNull { story -> story.id == storyId }

    fun jokeById(jokeId: String): Joke? = jokes.firstOrNull { joke -> joke.id == jokeId }

    private fun joke(jokeId: String, stage: GrowthStage, personality: PetPersonality): Joke = Joke(
        id = jokeId,
        stage = stage,
        personality = personality,
        cue = if (personality == PetPersonality.FUNNY) StoryCue.GIGGLY else StoryCue.CURIOUS
    )
}
