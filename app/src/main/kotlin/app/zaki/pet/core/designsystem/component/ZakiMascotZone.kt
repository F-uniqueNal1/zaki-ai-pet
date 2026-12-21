package app.zaki.pet.core.designsystem.component

enum class ZakiMascotZone {
    EARS,
    HEAD,
    BELLY,
    FEET
}

private const val EAR_BAND_MAX_Y = 0.42f
private const val HEAD_BAND_MAX_Y = 0.55f
private const val BELLY_BAND_MAX_Y = 0.80f
private const val EAR_SIDE_LEFT_MAX_X = 0.40f
private const val EAR_SIDE_RIGHT_MIN_X = 0.60f

/**
 * Maps a normalized touch position inside the mascot canvas (0..1 on both axes) to the
 * anatomical hit zone used for multi-zone reactions.
 */
fun mascotZoneAt(normalizedX: Float, normalizedY: Float): ZakiMascotZone {
    val x = normalizedX.coerceIn(0f, 1f)
    val y = normalizedY.coerceIn(0f, 1f)
    return when {
        y <= EAR_BAND_MAX_Y && (x <= EAR_SIDE_LEFT_MAX_X || x >= EAR_SIDE_RIGHT_MIN_X) -> ZakiMascotZone.EARS
        y <= HEAD_BAND_MAX_Y -> ZakiMascotZone.HEAD
        y <= BELLY_BAND_MAX_Y -> ZakiMascotZone.BELLY
        else -> ZakiMascotZone.FEET
    }
}

fun resolveMascotTapInteraction(zone: ZakiMascotZone, heldLong: Boolean): ZakiMascotInteraction {
    if (heldLong) return ZakiMascotInteraction.PET
    return when (zone) {
        ZakiMascotZone.EARS -> ZakiMascotInteraction.EAR_TAP
        ZakiMascotZone.HEAD -> ZakiMascotInteraction.HEAD_TAP
        ZakiMascotZone.BELLY -> ZakiMascotInteraction.BELLY_RUB
        ZakiMascotZone.FEET -> ZakiMascotInteraction.FOOT_TAP
    }
}

fun resolveMascotDragInteraction(zone: ZakiMascotZone): ZakiMascotInteraction = when (zone) {
    ZakiMascotZone.EARS,
    ZakiMascotZone.HEAD,
    ZakiMascotZone.BELLY,
    ZakiMascotZone.FEET -> ZakiMascotInteraction.SWING
}
