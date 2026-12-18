package app.zaki.pet.feature.stories.domain

/**
 * Supplies stories and jokes for the Interactive Stories player.
 *
 * Phase 3 ships [OfflineStoryLibrary] behind this interface. Later phases can replace the
 * binding with an online provider that generates content and silently falls back to the
 * offline library in Classic Mode.
 */
interface StoryProvider {
    suspend fun story(request: StoryRequest): Story?

    suspend fun joke(request: JokeRequest): Joke?
}
