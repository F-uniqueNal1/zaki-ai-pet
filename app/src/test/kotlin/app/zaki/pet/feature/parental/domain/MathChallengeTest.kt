package app.zaki.pet.feature.parental.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathChallengeTest {

    @Test
    fun additionChallengeComputesAnswerAndValidatesInput() {
        val challenge = MathChallenge(left = 14, right = 9, operation = MathOperation.ADDITION)
        assertEquals(23, challenge.answer)
        assertEquals("14 + 9", challenge.expression)
        assertTrue(challenge.matches("23"))
        assertTrue(challenge.matches(" 23 "))
        assertFalse(challenge.matches("24"))
        assertFalse(challenge.matches(""))
        assertFalse(challenge.matches("abc"))
    }

    @Test
    fun multiplicationChallengeComputesAnswerAndValidatesInput() {
        val challenge = MathChallenge(left = 6, right = 8, operation = MathOperation.MULTIPLICATION)
        assertEquals(48, challenge.answer)
        assertEquals("6 × 8", challenge.expression)
        assertTrue(challenge.matches("48"))
        assertFalse(challenge.matches("46"))
    }

    @Test
    fun generatorProducesValidSumsAndProducts() {
        val generator = MathChallengeGenerator(random = Random(42))
        repeat(200) {
            val challenge = generator.nextChallenge()
            assertTrue(challenge.matches(challenge.answer.toString()))
            assertFalse(challenge.matches((challenge.answer + 1).toString()))
            when (challenge.operation) {
                MathOperation.ADDITION -> {
                    assertTrue(challenge.left in 11..49)
                    assertTrue(challenge.right in 11..49)
                }
                MathOperation.MULTIPLICATION -> {
                    assertTrue(challenge.left in 3..9)
                    assertTrue(challenge.right in 6..12)
                }
            }
        }
    }

    @Test
    fun generatorIsDeterministicForSameSeed() {
        val first = MathChallengeGenerator(random = Random(7)).nextChallenge()
        val second = MathChallengeGenerator(random = Random(7)).nextChallenge()
        assertEquals(first, second)
    }
}
