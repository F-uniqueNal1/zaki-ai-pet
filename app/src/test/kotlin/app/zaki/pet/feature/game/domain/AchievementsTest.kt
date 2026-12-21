package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementsTest {

    @Test
    fun trophyShelfContainsTwelveUniqueAchievements() {
        assertEquals(12, Achievement.entries.size)
        val ids = Achievement.entries.map { achievement -> achievement.id }
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { id ->
            assertTrue(id, id.matches(Regex("[a-z]+(?:_[a-z]+)*")))
        }
    }

    @Test
    fun fromIdResolvesEveryAchievementAndRejectsUnknownIds() {
        Achievement.entries.forEach { achievement ->
            assertEquals(achievement, Achievement.fromId(achievement.id))
        }
        assertNull(Achievement.fromId("not_a_trophy"))
        assertNull(Achievement.fromId(""))
    }
}
