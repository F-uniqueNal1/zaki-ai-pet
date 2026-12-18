package app.zaki.pet.core.i18n

import androidx.annotation.StringRes
import app.zaki.pet.R

private const val MORNING_FIRST_HOUR = 5
private const val MORNING_LAST_HOUR = 11
private const val AFTERNOON_FIRST_HOUR = 12
private const val AFTERNOON_LAST_HOUR = 16

@StringRes
fun greetingForHour(hour: Int): Int = when (hour) {
    in MORNING_FIRST_HOUR..MORNING_LAST_HOUR -> R.string.home_greeting_morning
    in AFTERNOON_FIRST_HOUR..AFTERNOON_LAST_HOUR -> R.string.home_greeting_afternoon
    else -> R.string.home_greeting_evening
}
