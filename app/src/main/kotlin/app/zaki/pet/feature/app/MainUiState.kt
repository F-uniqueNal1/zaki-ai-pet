package app.zaki.pet.feature.app

import app.zaki.pet.core.data.settings.UserSettings

data class MainUiState(val settings: UserSettings = UserSettings(), val isLoading: Boolean = true)
