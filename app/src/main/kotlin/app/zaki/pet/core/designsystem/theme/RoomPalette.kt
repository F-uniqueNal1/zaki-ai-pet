package app.zaki.pet.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ZakiRoomStyle {
    LIVING_ROOM,
    KITCHEN,
    BATHROOM,
    BEDROOM
}

@Immutable
data class ZakiRoomPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val floor: Color,
    val trim: Color,
    val furniture: Color,
    val accent: Color,
    val wood: Color,
    val glow: Color,
    val water: Color,
    val shade: Color
)

internal val ZakiLightRoomPalettes: Map<ZakiRoomStyle, ZakiRoomPalette> = mapOf(
    ZakiRoomStyle.LIVING_ROOM to ZakiRoomPalette(
        gradientStart = Color(0xFFFFE8C7),
        gradientEnd = Color(0xFFFFD4B2),
        floor = Color(0xFFD6A36B),
        trim = Color(0xFFFFF7EA),
        furniture = Color(0xFF2F8C7E),
        accent = Color(0xFFF3B64B),
        wood = Color(0xFF8A5A32),
        glow = Color(0xFFFFE3A1),
        water = Color(0xFFA8DDE6),
        shade = Color(0xFF4A2B18)
    ),
    ZakiRoomStyle.KITCHEN to ZakiRoomPalette(
        gradientStart = Color(0xFFFFF4D0),
        gradientEnd = Color(0xFFFFE0A9),
        floor = Color(0xFFE9D7BE),
        trim = Color(0xFFFFFCF3),
        furniture = Color(0xFF3F8C80),
        accent = Color(0xFFE45B34),
        wood = Color(0xFFB37A42),
        glow = Color(0xFFFFE8A5),
        water = Color(0xFFA8DDE6),
        shade = Color(0xFF4A2B18)
    ),
    ZakiRoomStyle.BATHROOM to ZakiRoomPalette(
        gradientStart = Color(0xFFD9F4F0),
        gradientEnd = Color(0xFFB7E3E8),
        floor = Color(0xFFE8F4F2),
        trim = Color(0xFFFFFFFF),
        furniture = Color(0xFFF8FCFA),
        accent = Color(0xFFF2A49D),
        wood = Color(0xFFB98A62),
        glow = Color(0xFFFFF1C9),
        water = Color(0xFF7FD3E8),
        shade = Color(0xFF1E4B57)
    ),
    ZakiRoomStyle.BEDROOM to ZakiRoomPalette(
        gradientStart = Color(0xFFD8D2F5),
        gradientEnd = Color(0xFFBEB3E7),
        floor = Color(0xFF8A6A4A),
        trim = Color(0xFFF7EBDD),
        furniture = Color(0xFF6B4E9B),
        accent = Color(0xFFF4C44A),
        wood = Color(0xFF5A3824),
        glow = Color(0xFFFFEDB2),
        water = Color(0xFFA8DDE6),
        shade = Color(0xFF211C44)
    )
)

internal val ZakiDarkRoomPalettes: Map<ZakiRoomStyle, ZakiRoomPalette> = mapOf(
    ZakiRoomStyle.LIVING_ROOM to ZakiRoomPalette(
        gradientStart = Color(0xFF4A2F17),
        gradientEnd = Color(0xFF4A2620),
        floor = Color(0xFF3A2412),
        trim = Color(0xFF6B4A2B),
        furniture = Color(0xFF1F5F56),
        accent = Color(0xFFB98224),
        wood = Color(0xFF2B1A0D),
        glow = Color(0xFF7A5A22),
        water = Color(0xFF1D4A52),
        shade = Color(0xFF0B0704)
    ),
    ZakiRoomStyle.KITCHEN to ZakiRoomPalette(
        gradientStart = Color(0xFF4A3A14),
        gradientEnd = Color(0xFF402812),
        floor = Color(0xFF3D2C18),
        trim = Color(0xFF5A4426),
        furniture = Color(0xFF1F5F56),
        accent = Color(0xFFA84924),
        wood = Color(0xFF4A2E17),
        glow = Color(0xFF7A5A22),
        water = Color(0xFF1D4A52),
        shade = Color(0xFF0B0704)
    ),
    ZakiRoomStyle.BATHROOM to ZakiRoomPalette(
        gradientStart = Color(0xFF163F45),
        gradientEnd = Color(0xFF1C2F44),
        floor = Color(0xFF1E3438),
        trim = Color(0xFF2D555B),
        furniture = Color(0xFF3A5A5E),
        accent = Color(0xFF8F4D4A),
        wood = Color(0xFF4A3222),
        glow = Color(0xFF6B5522),
        water = Color(0xFF256A80),
        shade = Color(0xFF071B22)
    ),
    ZakiRoomStyle.BEDROOM to ZakiRoomPalette(
        gradientStart = Color(0xFF2A2757),
        gradientEnd = Color(0xFF1B1838),
        floor = Color(0xFF2A1E12),
        trim = Color(0xFF4A3A2A),
        furniture = Color(0xFF3C2B52),
        accent = Color(0xFF7A5E22),
        wood = Color(0xFF1F130B),
        glow = Color(0xFF6B5522),
        water = Color(0xFF1D4A52),
        shade = Color(0xFF07050F)
    )
)
