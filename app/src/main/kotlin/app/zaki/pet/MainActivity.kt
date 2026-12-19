package app.zaki.pet

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.designsystem.theme.ZakiTheme
import app.zaki.pet.core.i18n.applyAppLanguage
import app.zaki.pet.feature.app.MainViewModel
import app.zaki.pet.feature.app.ZakiApp
import app.zaki.pet.feature.game.data.billing.BillingActivityProvider
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    @Inject
    lateinit var billingActivityProvider: BillingActivityProvider

    override fun onResume() {
        super.onResume()
        billingActivityProvider.attach(this)
    }

    override fun onPause() {
        billingActivityProvider.detach(this)
        super.onPause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value.isLoading }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val aiWorkerUrlState by viewModel.aiWorkerUrlUiState.collectAsStateWithLifecycle()
            val settings = uiState.settings

            LaunchedEffect(settings.language) {
                applyAppLanguage(settings.language)
            }

            val darkTheme = when (settings.theme) {
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }

            ZakiTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!uiState.isLoading) {
                        ZakiApp(
                            settings = settings,
                            onLanguageChange = viewModel::setLanguage,
                            onThemeChange = viewModel::setTheme,
                            onSoundEffectsChange = viewModel::setSoundEffectsEnabled,
                            onHapticsChange = viewModel::setHapticsEnabled,
                            onPersonalityChange = viewModel::setPersonality,
                            aiWorkerUrlState = aiWorkerUrlState,
                            onSaveAiWorkerUrl = viewModel::saveCustomAiWorkerUrl,
                            onTestAiWorkerUrl = viewModel::testCustomAiWorkerUrl,
                            onResetAiWorkerUrl = viewModel::resetCustomAiWorkerUrl,
                            onAiWorkerUrlEdited = viewModel::clearAiWorkerUrlStatus,
                            onAiDisclosureChoice = viewModel::acceptAiDisclosure,
                            onSmartAiEnabledChange = viewModel::setSmartAiEnabled,
                            onVoiceEffectsEnabledChange = viewModel::setVoiceEffectsEnabled,
                            onReplySpeechEnabledChange = viewModel::setReplySpeechEnabled
                        )
                    }
                }
            }
        }
    }
}
