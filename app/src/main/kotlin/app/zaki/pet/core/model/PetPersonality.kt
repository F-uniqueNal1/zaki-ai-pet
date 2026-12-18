package app.zaki.pet.core.model

enum class PetPersonality(val storageValue: String) {
    FUNNY(storageValue = "funny"),
    SERIOUS(storageValue = "serious")
    ;

    companion object {
        fun fromStored(value: String?): PetPersonality =
            entries.firstOrNull { personality -> personality.storageValue == value } ?: FUNNY
    }
}
