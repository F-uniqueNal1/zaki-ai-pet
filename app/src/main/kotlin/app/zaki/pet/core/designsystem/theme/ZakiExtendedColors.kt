package app.zaki.pet.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ZakiExtendedColors(
    val hunger: Color,
    val happiness: Color,
    val energy: Color,
    val needTrack: Color,
    val success: Color,
    val coin: Color,
    val onCoin: Color,
    val star: Color,
    val treatBerry: Color,
    val treatCricket: Color,
    val treatFig: Color,
    val treatPomegranate: Color,
    val roomPalettes: Map<ZakiRoomStyle, ZakiRoomPalette>
)

internal val ZakiLightExtendedColors = ZakiExtendedColors(
    hunger = Color(0xFFE5862B),
    happiness = Color(0xFFE85D75),
    energy = Color(0xFF2F9E8F),
    needTrack = Color(0xFFEADBC8),
    success = Color(0xFF2E7D4F),
    coin = Color(0xFFD9A21B),
    onCoin = Color(0xFF3B2A20),
    star = Color(0xFFF6C445),
    treatBerry = Color(0xFFE85D75),
    treatCricket = Color(0xFF5E9A56),
    treatFig = Color(0xFF8A5BB5),
    treatPomegranate = Color(0xFFC0392B),
    roomPalettes = ZakiLightRoomPalettes
)

internal val ZakiDarkExtendedColors = ZakiExtendedColors(
    hunger = Color(0xFFFFAD5C),
    happiness = Color(0xFFFF8FA3),
    energy = Color(0xFF5BC8B8),
    needTrack = Color(0xFF3A2F24),
    success = Color(0xFF7CD6A4),
    coin = Color(0xFFFFD166),
    onCoin = Color(0xFF3B2A20),
    star = Color(0xFFFFD97A),
    treatBerry = Color(0xFFFF8FA3),
    treatCricket = Color(0xFF8FD08A),
    treatFig = Color(0xFFD2A8F0),
    treatPomegranate = Color(0xFFFF8A7A),
    roomPalettes = ZakiDarkRoomPalettes
)

internal val LocalZakiExtendedColors = staticCompositionLocalOf { ZakiLightExtendedColors }
