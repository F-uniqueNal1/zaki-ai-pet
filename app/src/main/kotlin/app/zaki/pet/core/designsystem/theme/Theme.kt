package app.zaki.pet.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ZakiTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) ZakiDarkColorScheme else ZakiLightColorScheme
    val extendedColors = if (darkTheme) ZakiDarkExtendedColors else ZakiLightExtendedColors
    CompositionLocalProvider(LocalZakiExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ZakiTypography,
            shapes = ZakiShapes,
            content = content
        )
    }
}

object ZakiSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 16.dp
    val lg: Dp = 24.dp
    val xl: Dp = 32.dp
    val xxl: Dp = 48.dp
}

val MaterialTheme.extendedColors: ZakiExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalZakiExtendedColors.current
