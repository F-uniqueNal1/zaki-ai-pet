package app.zaki.pet.feature.play

import androidx.compose.runtime.Composable
import app.zaki.pet.R
import app.zaki.pet.feature.common.FeaturePreviewScreen

@Composable
fun PlayScreen() {
    FeaturePreviewScreen(
        titleRes = R.string.play_title,
        headlineRes = R.string.play_preview_title,
        bodyRes = R.string.play_preview_body,
        mascotDescriptionRes = R.string.play_mascot_desc
    )
}
