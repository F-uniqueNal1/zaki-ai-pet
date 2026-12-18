package app.zaki.pet.core.i18n

enum class AppLanguage(val storageValue: String, val languageTag: String?) {
    SYSTEM(storageValue = "system", languageTag = null),
    ENGLISH(storageValue = "en", languageTag = "en"),
    ARABIC(storageValue = "ar", languageTag = "ar")
    ;

    val isRtl: Boolean
        get() = this == ARABIC

    companion object {
        fun fromStored(value: String?): AppLanguage = entries.firstOrNull { it.storageValue == value } ?: SYSTEM

        fun isRtlLanguageTag(tag: String?): Boolean {
            val normalized = tag?.replace('_', '-')?.substringBefore('-')?.lowercase()
            return normalized == "ar"
        }
    }
}
