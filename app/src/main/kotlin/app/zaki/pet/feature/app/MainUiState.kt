package app.zaki.pet.feature.app

import app.zaki.pet.core.data.settings.UserSettings

data class MainUiState(val settings: UserSettings = UserSettings(), val isLoading: Boolean = true)

enum class AiWorkerUrlStatus {
    IDLE,
    SAVED,
    RESET,
    INVALID,
    TESTING,
    SUCCESS,
    FAILURE
}

data class AiWorkerUrlUiState(
    val status: AiWorkerUrlStatus = AiWorkerUrlStatus.IDLE,
    val provider: String = "",
    val model: String = ""
)
