package app.zaki.pet.core.data.settings

import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality

enum class ThemePreference(val storageValue: String) {
    SYSTEM(storageValue = "system"),
    LIGHT(storageValue = "light"),
    DARK(storageValue = "dark")
    ;

    companion object {
        fun fromStored(value: String?): ThemePreference = entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val soundEffectsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val personality: PetPersonality = PetPersonality.FUNNY
)
