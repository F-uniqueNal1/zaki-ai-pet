package app.zaki.pet.core.i18n

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

fun applyAppLanguage(language: AppLanguage) {
    val requestedTags = language.languageTag.orEmpty()
    if (AppCompatDelegate.getApplicationLocales().toLanguageTags() == requestedTags) {
        return
    }

    val locales = language.languageTag
        ?.let { LocaleListCompat.forLanguageTags(it) }
        ?: LocaleListCompat.getEmptyLocaleList()
    AppCompatDelegate.setApplicationLocales(locales)
}
