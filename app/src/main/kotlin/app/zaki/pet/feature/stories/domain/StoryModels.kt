package app.zaki.pet.feature.stories.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage

enum class StoryCue {
    CALM,
    GIGGLY,
    EXCITED,
    CURIOUS,
    PROUD
}

sealed interface StoryContent {
    data object BuiltIn : StoryContent

    data class Generated(val title: String, val pages: List<String>) : StoryContent
}

data class Story(
    val id: String,
    val stage: GrowthStage,
    val personality: PetPersonality,
    val cues: List<StoryCue>,
    val content: StoryContent = StoryContent.BuiltIn
) {
    val pageCount: Int
        get() = when (content) {
            StoryContent.BuiltIn -> cues.size
            is StoryContent.Generated -> content.pages.size
        }

    fun cueAt(pageIndex: Int): StoryCue = cues.getOrElse(pageIndex) { StoryCue.CALM }
}

sealed interface JokeContent {
    data object BuiltIn : JokeContent

    data class Generated(val text: String) : JokeContent
}

data class Joke(
    val id: String,
    val stage: GrowthStage,
    val personality: PetPersonality,
    val cue: StoryCue,
    val content: JokeContent = JokeContent.BuiltIn
)

data class StoryRequest(
    val stage: GrowthStage,
    val personality: PetPersonality,
    val excludeIds: Set<String> = emptySet()
)

data class JokeRequest(
    val stage: GrowthStage,
    val personality: PetPersonality,
    val excludeIds: Set<String> = emptySet()
)
