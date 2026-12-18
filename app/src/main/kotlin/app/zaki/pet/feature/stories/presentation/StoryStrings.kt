package app.zaki.pet.feature.stories.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiMascotPerformance
import app.zaki.pet.feature.stories.domain.Joke
import app.zaki.pet.feature.stories.domain.JokeContent
import app.zaki.pet.feature.stories.domain.OfflineStoryLibrary
import app.zaki.pet.feature.stories.domain.Story
import app.zaki.pet.feature.stories.domain.StoryContent
import app.zaki.pet.feature.stories.domain.StoryCue

@StringRes
fun storyTitleRes(storyId: String): Int? = when (storyId) {
    OfflineStoryLibrary.STORY_BABY_FUNNY_ID -> R.string.story_baby_funny_title
    OfflineStoryLibrary.STORY_BABY_SERIOUS_ID -> R.string.story_baby_serious_title
    OfflineStoryLibrary.STORY_KID_FUNNY_ID -> R.string.story_kid_funny_title
    OfflineStoryLibrary.STORY_KID_SERIOUS_ID -> R.string.story_kid_serious_title
    OfflineStoryLibrary.STORY_TEEN_FUNNY_ID -> R.string.story_teen_funny_title
    OfflineStoryLibrary.STORY_TEEN_SERIOUS_ID -> R.string.story_teen_serious_title
    OfflineStoryLibrary.STORY_ADULT_FUNNY_ID -> R.string.story_adult_funny_title
    OfflineStoryLibrary.STORY_ADULT_SERIOUS_ID -> R.string.story_adult_serious_title
    else -> null
}

@StringRes
fun storyPageRes(storyId: String, pageIndex: Int): Int? = when (storyId) {
    OfflineStoryLibrary.STORY_BABY_FUNNY_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_baby_funny_p1,
        p2 = R.string.story_baby_funny_p2,
        p3 = R.string.story_baby_funny_p3,
        p4 = null
    )
    OfflineStoryLibrary.STORY_BABY_SERIOUS_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_baby_serious_p1,
        p2 = R.string.story_baby_serious_p2,
        p3 = R.string.story_baby_serious_p3,
        p4 = null
    )
    OfflineStoryLibrary.STORY_KID_FUNNY_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_kid_funny_p1,
        p2 = R.string.story_kid_funny_p2,
        p3 = R.string.story_kid_funny_p3,
        p4 = null
    )
    OfflineStoryLibrary.STORY_KID_SERIOUS_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_kid_serious_p1,
        p2 = R.string.story_kid_serious_p2,
        p3 = R.string.story_kid_serious_p3,
        p4 = null
    )
    OfflineStoryLibrary.STORY_TEEN_FUNNY_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_teen_funny_p1,
        p2 = R.string.story_teen_funny_p2,
        p3 = R.string.story_teen_funny_p3,
        p4 = R.string.story_teen_funny_p4
    )
    OfflineStoryLibrary.STORY_TEEN_SERIOUS_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_teen_serious_p1,
        p2 = R.string.story_teen_serious_p2,
        p3 = R.string.story_teen_serious_p3,
        p4 = R.string.story_teen_serious_p4
    )
    OfflineStoryLibrary.STORY_ADULT_FUNNY_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_adult_funny_p1,
        p2 = R.string.story_adult_funny_p2,
        p3 = R.string.story_adult_funny_p3,
        p4 = R.string.story_adult_funny_p4
    )
    OfflineStoryLibrary.STORY_ADULT_SERIOUS_ID -> pageRes(
        pageIndex = pageIndex,
        p1 = R.string.story_adult_serious_p1,
        p2 = R.string.story_adult_serious_p2,
        p3 = R.string.story_adult_serious_p3,
        p4 = R.string.story_adult_serious_p4
    )
    else -> null
}

private fun pageRes(
    pageIndex: Int,
    @StringRes p1: Int,
    @StringRes p2: Int,
    @StringRes p3: Int,
    @StringRes p4: Int?
): Int? = when (pageIndex) {
    0 -> p1
    1 -> p2
    2 -> p3
    3 -> p4
    else -> null
}

private val jokeTextResById: Map<String, Int> = mapOf(
    OfflineStoryLibrary.JOKE_BABY_FUNNY_1_ID to R.string.joke_baby_funny_1,
    OfflineStoryLibrary.JOKE_BABY_FUNNY_2_ID to R.string.joke_baby_funny_2,
    OfflineStoryLibrary.JOKE_BABY_SERIOUS_1_ID to R.string.joke_baby_serious_1,
    OfflineStoryLibrary.JOKE_BABY_SERIOUS_2_ID to R.string.joke_baby_serious_2,
    OfflineStoryLibrary.JOKE_KID_FUNNY_1_ID to R.string.joke_kid_funny_1,
    OfflineStoryLibrary.JOKE_KID_FUNNY_2_ID to R.string.joke_kid_funny_2,
    OfflineStoryLibrary.JOKE_KID_SERIOUS_1_ID to R.string.joke_kid_serious_1,
    OfflineStoryLibrary.JOKE_KID_SERIOUS_2_ID to R.string.joke_kid_serious_2,
    OfflineStoryLibrary.JOKE_TEEN_FUNNY_1_ID to R.string.joke_teen_funny_1,
    OfflineStoryLibrary.JOKE_TEEN_FUNNY_2_ID to R.string.joke_teen_funny_2,
    OfflineStoryLibrary.JOKE_TEEN_SERIOUS_1_ID to R.string.joke_teen_serious_1,
    OfflineStoryLibrary.JOKE_TEEN_SERIOUS_2_ID to R.string.joke_teen_serious_2,
    OfflineStoryLibrary.JOKE_ADULT_FUNNY_1_ID to R.string.joke_adult_funny_1,
    OfflineStoryLibrary.JOKE_ADULT_FUNNY_2_ID to R.string.joke_adult_funny_2,
    OfflineStoryLibrary.JOKE_ADULT_SERIOUS_1_ID to R.string.joke_adult_serious_1,
    OfflineStoryLibrary.JOKE_ADULT_SERIOUS_2_ID to R.string.joke_adult_serious_2
)

@StringRes
fun jokeTextRes(jokeId: String): Int? = jokeTextResById[jokeId]

@Composable
fun storyTitleText(story: Story): String = when (val content = story.content) {
    StoryContent.BuiltIn -> stringResource(storyTitleRes(story.id) ?: R.string.story_fallback_title)
    is StoryContent.Generated -> content.title
}

@Composable
fun storyPageText(story: Story, pageIndex: Int): String = when (val content = story.content) {
    StoryContent.BuiltIn -> stringResource(storyPageRes(story.id, pageIndex) ?: R.string.story_fallback_page)
    is StoryContent.Generated -> content.pages.getOrNull(pageIndex) ?: stringResource(R.string.story_fallback_page)
}

@Composable
fun jokeText(joke: Joke): String = when (val content = joke.content) {
    JokeContent.BuiltIn -> stringResource(jokeTextRes(joke.id) ?: R.string.joke_fallback_text)
    is JokeContent.Generated -> content.text
}

fun StoryCue.toMascotPerformance(): ZakiMascotPerformance = when (this) {
    StoryCue.CALM -> ZakiMascotPerformance.CALM
    StoryCue.GIGGLY -> ZakiMascotPerformance.GIGGLE
    StoryCue.EXCITED -> ZakiMascotPerformance.BOUNCE
    StoryCue.CURIOUS -> ZakiMascotPerformance.THINK
    StoryCue.PROUD -> ZakiMascotPerformance.CHEER
}
