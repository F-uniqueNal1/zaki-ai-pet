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
    val personality: PetPersonality = PetPersonality.FUNNY,
    val aiDisclosureAccepted: Boolean = false,
    val smartAiEnabled: Boolean = true,
    val voiceEffectsEnabled: Boolean = true,
    val replySpeechEnabled: Boolean = true,
    val customAiWorkerUrl: String? = null
) {
    /** Smart AI only runs after the family disclosure is accepted and the parent keeps it on. */
    val smartAiActive: Boolean
        get() = aiDisclosureAccepted && smartAiEnabled
}
