package app.zaki.pet.feature.stories.domain

object StorySelectionRules {

    fun selectStory(stories: List<Story>, request: StoryRequest): Story? = bestCandidate(
        items = stories,
        isExcluded = { story -> story.id in request.excludeIds },
        isExactMatch = { story -> story.stage == request.stage && story.personality == request.personality },
        isSameStage = { story -> story.stage == request.stage },
        isSamePersonality = { story -> story.personality == request.personality }
    )

    fun selectJoke(jokes: List<Joke>, request: JokeRequest): Joke? = bestCandidate(
        items = jokes,
        isExcluded = { joke -> joke.id in request.excludeIds },
        isExactMatch = { joke -> joke.stage == request.stage && joke.personality == request.personality },
        isSameStage = { joke -> joke.stage == request.stage },
        isSamePersonality = { joke -> joke.personality == request.personality }
    )

    private fun <T> bestCandidate(
        items: List<T>,
        isExcluded: (T) -> Boolean,
        isExactMatch: (T) -> Boolean,
        isSameStage: (T) -> Boolean,
        isSamePersonality: (T) -> Boolean
    ): T? = items.firstOrNull { item -> isExactMatch(item) && !isExcluded(item) }
        ?: items.firstOrNull { item -> isSameStage(item) && !isExcluded(item) }
        ?: items.firstOrNull { item -> isSamePersonality(item) && !isExcluded(item) }
        ?: items.firstOrNull { item -> !isExcluded(item) }
        ?: items.firstOrNull { item -> isExactMatch(item) }
        ?: items.firstOrNull { item -> isSameStage(item) }
        ?: items.firstOrNull { item -> isSamePersonality(item) }
        ?: items.firstOrNull()
}
