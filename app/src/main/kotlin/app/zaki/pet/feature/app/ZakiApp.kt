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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.feature.chat.ChatScreen
import app.zaki.pet.feature.home.HomeScreen
import app.zaki.pet.feature.play.PlayScreen
import app.zaki.pet.feature.settings.SettingsScreen
import app.zaki.pet.feature.shop.ShopScreen

@Composable
fun ZakiApp(
    settings: UserSettings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onSoundEffectsChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TopLevelDestination.HOME.route
    val isTopLevel = TopLevelDestination.entries.any { destination -> destination.route == currentRoute }

    val navigateToTopLevel: (TopLevelDestination) -> Unit = { destination ->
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
                    onNavigate = navigateToTopLevel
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
                    onChatClick = { navigateToTopLevel(TopLevelDestination.CHAT) },
                    onPlayClick = { navigateToTopLevel(TopLevelDestination.PLAY) },
                    onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                )
            }
            composable(TopLevelDestination.CHAT.route) {
                ChatScreen()
            }
            composable(TopLevelDestination.PLAY.route) {
                PlayScreen()
            }
            composable(TopLevelDestination.SHOP.route) {
                ShopScreen()
            }
            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onLanguageChange = onLanguageChange,
                    onThemeChange = onThemeChange,
                    onSoundEffectsChange = onSoundEffectsChange,
                    onHapticsChange = onHapticsChange,
                    onBack = { navController.popBackStack() }
                )
            }
        }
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
