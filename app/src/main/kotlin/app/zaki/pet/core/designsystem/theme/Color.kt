package app.zaki.pet.core.designsystem.theme

import androidx.compose.ui.graphics.Color

internal val ZakiOrange = Color(0xFFF28C28)
internal val ZakiCream = Color(0xFFFFF1D6)
internal val ZakiBrown = Color(0xFF3B2A20)
internal val ZakiTeal = Color(0xFF2F9E8F)
internal val ZakiBerry = Color(0xFFE4572E)
internal val ZakiBlush = Color(0xFFF7A399)
internal val ZakiSand = Color(0xFFFFF9F0)
internal val ZakiNight = Color(0xFF140F0B)

internal val ZakiLightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFFB85C0E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE0BD),
    onPrimaryContainer = Color(0xFF3E1F00),
    secondary = Color(0xFF2F7F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFB8EFE3),
    onSecondaryContainer = Color(0xFF00201B),
    tertiary = Color(0xFFB3402E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9D2),
    onTertiaryContainer = Color(0xFF3F0500),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = ZakiSand,
    onBackground = Color(0xFF2A1D12),
    surface = ZakiSand,
    onSurface = Color(0xFF2A1D12),
    surfaceVariant = Color(0xFFF3E2CD),
    onSurfaceVariant = Color(0xFF54432F),
    surfaceTint = Color(0xFFB85C0E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF6EA),
    surfaceContainer = Color(0xFFFFF3E4),
    surfaceContainerHigh = Color(0xFFFBEBD7),
    surfaceContainerHighest = Color(0xFFF5E2CB),
    inverseSurface = ZakiBrown,
    inverseOnSurface = ZakiCream,
    inversePrimary = Color(0xFFFFB86B),
    outline = Color(0xFF86735C),
    outlineVariant = Color(0xFFD8C4AB),
    scrim = Color(0xFF000000)
)

internal val ZakiDarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = Color(0xFFFFB86B),
    onPrimary = Color(0xFF4A2400),
    primaryContainer = Color(0xFF6E3800),
    onPrimaryContainer = Color(0xFFFFE0BD),
    secondary = Color(0xFF8FD8CA),
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF14564B),
    onSecondaryContainer = Color(0xFFB8EFE3),
    tertiary = Color(0xFFFFB4A6),
    onTertiary = Color(0xFF5F150A),
    tertiaryContainer = Color(0xFF8C2A1C),
    onTertiaryContainer = Color(0xFFFFDAD3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = ZakiNight,
    onBackground = Color(0xFFF1E0CE),
    surface = ZakiNight,
    onSurface = Color(0xFFF1E0CE),
    surfaceVariant = Color(0xFF4F4234),
    onSurfaceVariant = Color(0xFFD8C4AE),
    surfaceTint = Color(0xFFFFB86B),
    surfaceContainerLowest = Color(0xFF0F0A07),
    surfaceContainerLow = Color(0xFF1D1610),
    surfaceContainer = Color(0xFF221A13),
    surfaceContainerHigh = Color(0xFF2C231A),
    surfaceContainerHighest = Color(0xFF372D22),
    inverseSurface = Color(0xFFF1E0CE),
    inverseOnSurface = ZakiBrown,
    inversePrimary = Color(0xFFB85C0E),
    outline = Color(0xFFA08D77),
    outlineVariant = Color(0xFF514436),
    scrim = Color(0xFF000000)
)
