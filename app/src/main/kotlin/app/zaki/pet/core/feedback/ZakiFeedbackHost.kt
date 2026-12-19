package app.zaki.pet.core.feedback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@Composable
fun rememberZakiFeedback(soundEffectsEnabled: Boolean, hapticsEnabled: Boolean): ZakiFeedback {
    val hapticFeedback = LocalHapticFeedback.current
    val soundState = rememberUpdatedState(soundEffectsEnabled)
    val hapticsState = rememberUpdatedState(hapticsEnabled)
    val hapticFeedbackState = rememberUpdatedState(hapticFeedback)
    val tonePlayer = remember { DeviceZakiTonePlayer() }
    DisposableEffect(tonePlayer) {
        onDispose { tonePlayer.release() }
    }
    return remember(tonePlayer) {
        ZakiFeedback(
            isSoundEnabled = { soundState.value },
            isHapticsEnabled = { hapticsState.value },
            tonePlayer = tonePlayer,
            hapticPerformer = { cue ->
                hapticFeedbackState.value.performHapticFeedback(cue.toHapticFeedbackType())
            }
        )
    }
}

fun ZakiHapticCue.toHapticFeedbackType(): HapticFeedbackType = when (this) {
    ZakiHapticCue.TAP -> HapticFeedbackType.TextHandleMove
    ZakiHapticCue.CATCH -> HapticFeedbackType.ContextClick
    ZakiHapticCue.MISS -> HapticFeedbackType.Reject
    ZakiHapticCue.SUCCESS -> HapticFeedbackType.Confirm
    ZakiHapticCue.FEED -> HapticFeedbackType.Confirm
    ZakiHapticCue.TICKLE -> HapticFeedbackType.TextHandleMove
    ZakiHapticCue.PET -> HapticFeedbackType.ContextClick
}
