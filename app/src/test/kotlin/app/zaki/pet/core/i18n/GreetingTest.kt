package app.zaki.pet.core.i18n

import app.zaki.pet.R
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {

    @Test
    fun morningHoursUseMorningGreeting() {
        assertEquals(R.string.home_greeting_morning, greetingForHour(5))
        assertEquals(R.string.home_greeting_morning, greetingForHour(11))
    }

    @Test
    fun afternoonHoursUseAfternoonGreeting() {
        assertEquals(R.string.home_greeting_afternoon, greetingForHour(12))
        assertEquals(R.string.home_greeting_afternoon, greetingForHour(16))
    }

    @Test
    fun eveningAndNightHoursUseEveningGreeting() {
        assertEquals(R.string.home_greeting_evening, greetingForHour(4))
        assertEquals(R.string.home_greeting_evening, greetingForHour(17))
        assertEquals(R.string.home_greeting_evening, greetingForHour(23))
        assertEquals(R.string.home_greeting_evening, greetingForHour(0))
    }
}
