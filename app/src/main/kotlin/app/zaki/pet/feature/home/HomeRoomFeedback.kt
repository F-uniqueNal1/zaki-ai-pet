package app.zaki.pet.feature.home

import app.zaki.pet.core.designsystem.component.ZakiRoomEffect
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.feature.game.domain.CareAction

internal const val FEED_CRUNCH_DELAY_MILLIS = 950L
internal const val PLAY_SPLASH_DELAY_MILLIS = 480L

internal data class HomeCareFeedback(
    val effect: ZakiRoomEffect,
    val sound: ZakiSoundEffect,
    val followUpSound: ZakiSoundEffect? = null,
    val followUpDelayMillis: Long = 0L,
    val haptic: ZakiHapticCue
)

internal fun homeCareFeedback(action: CareAction, roomStyle: ZakiRoomStyle): HomeCareFeedback = when (action) {
    CareAction.FEED -> HomeCareFeedback(
        effect = ZakiRoomEffect.FEED,
        sound = ZakiSoundEffect.FEED,
        followUpSound = ZakiSoundEffect.CRUNCH,
        followUpDelayMillis = FEED_CRUNCH_DELAY_MILLIS,
        haptic = ZakiHapticCue.FEED
    )
    CareAction.PLAY -> when (roomStyle) {
        ZakiRoomStyle.BATHROOM -> HomeCareFeedback(
            effect = ZakiRoomEffect.PLAY,
            sound = ZakiSoundEffect.BUBBLE,
            followUpSound = ZakiSoundEffect.SPLASH,
            followUpDelayMillis = PLAY_SPLASH_DELAY_MILLIS,
            haptic = ZakiHapticCue.TAP
        )
        ZakiRoomStyle.BEDROOM -> HomeCareFeedback(
            effect = ZakiRoomEffect.PLAY,
            sound = ZakiSoundEffect.NIGHT,
            haptic = ZakiHapticCue.TAP
        )
        ZakiRoomStyle.KITCHEN, ZakiRoomStyle.LIVING_ROOM -> HomeCareFeedback(
            effect = ZakiRoomEffect.PLAY,
            sound = ZakiSoundEffect.PLAY,
            haptic = ZakiHapticCue.TAP
        )
    }
    CareAction.REST -> HomeCareFeedback(
        effect = ZakiRoomEffect.REST,
        sound = ZakiSoundEffect.NIGHT,
        haptic = ZakiHapticCue.TAP
    )
}
