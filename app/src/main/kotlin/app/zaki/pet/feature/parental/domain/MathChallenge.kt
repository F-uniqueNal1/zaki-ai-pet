package app.zaki.pet.feature.parental.domain

import kotlin.random.Random

enum class MathOperation(val symbol: String) {
    ADDITION("+"),
    MULTIPLICATION("×")
}

data class MathChallenge(val left: Int, val right: Int, val operation: MathOperation) {
    val answer: Int
        get() = when (operation) {
            MathOperation.ADDITION -> left + right
            MathOperation.MULTIPLICATION -> left * right
        }

    val expression: String
        get() = "$left ${operation.symbol} $right"

    fun matches(input: String): Boolean = input.trim().toIntOrNull() == answer
}

class MathChallengeGenerator(private val random: Random = Random.Default) {

    fun nextChallenge(): MathChallenge = if (random.nextBoolean()) {
        MathChallenge(
            left = random.nextInt(ADDITION_MIN, ADDITION_MAX),
            right = random.nextInt(ADDITION_MIN, ADDITION_MAX),
            operation = MathOperation.ADDITION
        )
    } else {
        MathChallenge(
            left = random.nextInt(MULTIPLY_LEFT_MIN, MULTIPLY_LEFT_MAX),
            right = random.nextInt(MULTIPLY_RIGHT_MIN, MULTIPLY_RIGHT_MAX),
            operation = MathOperation.MULTIPLICATION
        )
    }

    private companion object {
        const val ADDITION_MIN = 11
        const val ADDITION_MAX = 50
        const val MULTIPLY_LEFT_MIN = 3
        const val MULTIPLY_LEFT_MAX = 10
        const val MULTIPLY_RIGHT_MIN = 6
        const val MULTIPLY_RIGHT_MAX = 13
    }
}
