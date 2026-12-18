package app.zaki.pet.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ZakiRoomStyle {
    COZY_DUNE,
    OASIS_GARDEN,
    STARLIGHT_DEN,
    MOON_PALACE
}

@Immutable
data class ZakiRoomPalette(val gradientStart: Color, val gradientEnd: Color)

internal val ZakiLightRoomPalettes: Map<ZakiRoomStyle, ZakiRoomPalette> = mapOf(
    ZakiRoomStyle.COZY_DUNE to ZakiRoomPalette(
        gradientStart = Color(0xFFFFE3C2),
        gradientEnd = Color(0xFFFFD9CC)
    ),
    ZakiRoomStyle.OASIS_GARDEN to ZakiRoomPalette(
        gradientStart = Color(0xFFBFEFE0),
        gradientEnd = Color(0xFFFFF0C9)
    ),
    ZakiRoomStyle.STARLIGHT_DEN to ZakiRoomPalette(
        gradientStart = Color(0xFFC9C8F4),
        gradientEnd = Color(0xFFE8D8F7)
    ),
    ZakiRoomStyle.MOON_PALACE to ZakiRoomPalette(
        gradientStart = Color(0xFFF8DFA0),
        gradientEnd = Color(0xFFFFD3C0)
    )
)

internal val ZakiDarkRoomPalettes: Map<ZakiRoomStyle, ZakiRoomPalette> = mapOf(
    ZakiRoomStyle.COZY_DUNE to ZakiRoomPalette(
        gradientStart = Color(0xFF4A2E12),
        gradientEnd = Color(0xFF4A2220)
    ),
    ZakiRoomStyle.OASIS_GARDEN to ZakiRoomPalette(
        gradientStart = Color(0xFF123F36),
        gradientEnd = Color(0xFF3D3115)
    ),
    ZakiRoomStyle.STARLIGHT_DEN to ZakiRoomPalette(
        gradientStart = Color(0xFF2A2757),
        gradientEnd = Color(0xFF3C2B52)
    ),
    ZakiRoomStyle.MOON_PALACE to ZakiRoomPalette(
        gradientStart = Color(0xFF4A3710),
        gradientEnd = Color(0xFF472329)
    )
)
