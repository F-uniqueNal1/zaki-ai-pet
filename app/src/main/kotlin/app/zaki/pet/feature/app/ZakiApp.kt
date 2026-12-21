package app.zaki.pet.feature.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiDisclosureDialog
import app.zaki.pet.feature.chat.ChatScreen
import app.zaki.pet.feature.chat.presentation.ChatViewModel
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.toMascotOutfit
import app.zaki.pet.feature.game.presentation.toRoomStyle
import app.zaki.pet.feature.home.HomeScreen
import app.zaki.pet.feature.parental.presentation.ParentalGateDialog
import app.zaki.pet.feature.photo.PhotoBoothScreen
import app.zaki.pet.feature.play.PlayScreen
import app.zaki.pet.feature.privacy.PrivacyPolicyScreen
import app.zaki.pet.feature.riddles.presentation.RiddlesScreen
import app.zaki.pet.feature.riddles.presentation.RiddlesViewModel
import app.zaki.pet.feature.settings.SettingsScreen
import app.zaki.pet.feature.shop.ShopScreen
import app.zaki.pet.feature.spin.SpinScreen
import app.zaki.pet.feature.stories.presentation.StoriesViewModel
import app.zaki.pet.feature.stories.presentation.StoryPlayerDialog
import app.zaki.pet.feature.trophies.TrophiesScreen

private enum class GatedDestination {
    SHOP,
    SETTINGS
}

@Composable
fun ZakiApp(
    settings: UserSettings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onSoundEffectsChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onPersonalityChange: (PetPersonality) -> Unit,
    aiWorkerUrlState: AiWorkerUrlUiState,
    onSaveAiWorkerUrl: (String) -> Unit,
    onTestAiWorkerUrl: (String) -> Unit,
    onResetAiWorkerUrl: () -> Unit,
    onAiWorkerUrlEdited: () -> Unit,
    onAiDisclosureChoice: (Boolean) -> Unit,
    onSmartAiEnabledChange: (Boolean) -> Unit,
    onVoiceEffectsEnabledChange: (Boolean) -> Unit,
    onReplySpeechEnabledChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val gameViewModel: GameViewModel = hiltViewModel()
    val storiesViewModel: StoriesViewModel = hiltViewModel()
    var pendingGate by remember { mutableStateOf<GatedDestination?>(null) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TopLevelDestination.HOME.route
    val isTopLevel = TopLevelDestination.entries.any { destination -> destination.route == currentRoute }
    val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val storiesState by storiesViewModel.uiState.collectAsStateWithLifecycle()
    val openStory: () -> Unit = {
        storiesViewModel.openStory(stage = gameUiState.stage, personality = settings.personality)
    }
    val openJoke: () -> Unit = {
        storiesViewModel.openJoke(stage = gameUiState.stage, personality = settings.personality)
    }
    val navigateToFeature: (String) -> Unit = { route ->
        gameViewModel.clearMessage()
        navController.navigate(route)
    }

    val navigateToTopLevel: (TopLevelDestination) -> Unit = { destination ->
        gameViewModel.clearMessage()
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isTopLevel) {
                ZakiBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        if (destination == TopLevelDestination.SHOP &&
                            currentRoute != TopLevelDestination.SHOP.route
                        ) {
                            pendingGate = GatedDestination.SHOP
                        } else {
                            navigateToTopLevel(destination)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopLevelDestination.HOME.route) {
                HomeScreen(
                    personality = settings.personality,
                    viewModel = gameViewModel,
                    soundEffectsEnabled = settings.soundEffectsEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onChatClick = { navigateToTopLevel(TopLevelDestination.CHAT) },
                    onPlayClick = { navigateToTopLevel(TopLevelDestination.PLAY) },
                    onTellStory = openStory,
                    onTellJoke = openJoke,
                    onSettingsClick = { pendingGate = GatedDestination.SETTINGS },
                    onPhotoBoothClick = { navigateToFeature(AppRoutes.PHOTO_BOOTH) },
                    onTrophiesClick = { navigateToFeature(AppRoutes.TROPHIES) },
                    onRiddlesClick = { navigateToFeature(AppRoutes.RIDDLES) },
                    onSpinClick = { navigateToFeature(AppRoutes.SPIN) }
                )
            }
            composable(TopLevelDestination.CHAT.route) {
                val chatViewModel: ChatViewModel = hiltViewModel()
                ChatScreen(
                    settings = settings,
                    stage = gameUiState.stage,
                    roomStyle = gameUiState.activeRoomThemeId.toRoomStyle(),
                    outfit = gameUiState.activeOutfitId.toMascotOutfit(),
                    viewModel = chatViewModel,
                    onSmartAiEnabledChange = onSmartAiEnabledChange,
                    onVoiceEffectsEnabledChange = onVoiceEffectsEnabledChange,
                    onReplySpeechEnabledChange = onReplySpeechEnabledChange
                )
            }
            composable(TopLevelDestination.PLAY.route) {
                PlayScreen(
                    viewModel = gameViewModel,
                    soundEffectsEnabled = settings.soundEffectsEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onTellStory = openStory,
                    onTellJoke = openJoke,
                    onRiddlesClick = { navigateToFeature(AppRoutes.RIDDLES) },
                    onSpinClick = { navigateToFeature(AppRoutes.SPIN) },
                    onPhotoBoothClick = { navigateToFeature(AppRoutes.PHOTO_BOOTH) },
                    onTrophiesClick = { navigateToFeature(AppRoutes.TROPHIES) },
                    isPaused = storiesState.isOpen
                )
            }
            composable(TopLevelDestination.SHOP.route) {
                ShopScreen(viewModel = gameViewModel)
            }
            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onLanguageChange = onLanguageChange,
                    onThemeChange = onThemeChange,
                    onSoundEffectsChange = onSoundEffectsChange,
                    onHapticsChange = onHapticsChange,
                    onPersonalityChange = onPersonalityChange,
                    aiWorkerUrlState = aiWorkerUrlState,
                    onSaveAiWorkerUrl = onSaveAiWorkerUrl,
                    onTestAiWorkerUrl = onTestAiWorkerUrl,
                    onResetAiWorkerUrl = onResetAiWorkerUrl,
                    onAiWorkerUrlEdited = onAiWorkerUrlEdited,
                    onPrivacyClick = { navigateToFeature(AppRoutes.PRIVACY) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.RIDDLES) {
                val riddlesViewModel: RiddlesViewModel = hiltViewModel()
                RiddlesScreen(
                    viewModel = riddlesViewModel,
                    gameViewModel = gameViewModel,
                    personality = settings.personality,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.SPIN) {
                SpinScreen(
                    viewModel = gameViewModel,
                    soundEffectsEnabled = settings.soundEffectsEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.PHOTO_BOOTH) {
                PhotoBoothScreen(
                    viewModel = gameViewModel,
                    soundEffectsEnabled = settings.soundEffectsEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.TROPHIES) {
                TrophiesScreen(
                    viewModel = gameViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.PRIVACY) {
                PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }
        }
    }

    pendingGate?.let { destination ->
        ParentalGateDialog(
            onSuccess = {
                pendingGate = null
                when (destination) {
                    GatedDestination.SHOP -> navigateToTopLevel(TopLevelDestination.SHOP)
                    GatedDestination.SETTINGS -> {
                        gameViewModel.clearMessage()
                        navController.navigate(AppRoutes.SETTINGS)
                    }
                }
            },
            onDismiss = { pendingGate = null }
        )
    }

    if (!settings.aiDisclosureAccepted) {
        AiDisclosureDialog(
            onEnableSmartAi = { onAiDisclosureChoice(true) },
            onUseClassicMode = { onAiDisclosureChoice(false) }
        )
    }

    if (storiesState.isOpen) {
        StoryPlayerDialog(
            state = storiesState,
            roomStyle = gameUiState.activeRoomThemeId.toRoomStyle(),
            outfit = gameUiState.activeOutfitId.toMascotOutfit(),
            soundEffectsEnabled = settings.soundEffectsEnabled,
            hapticsEnabled = settings.hapticsEnabled,
            onClose = storiesViewModel::close,
            onNextPage = storiesViewModel::nextPage,
            onReplay = storiesViewModel::replay,
            onNextStory = storiesViewModel::nextStory,
            onNextJoke = storiesViewModel::nextJoke
        )
    }
}

@Composable
private fun ZakiBottomBar(currentRoute: String, onNavigate: (TopLevelDestination) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
