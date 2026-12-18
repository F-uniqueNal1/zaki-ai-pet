package app.zaki.pet.feature.chat

import androidx.compose.runtime.Composable
import app.zaki.pet.R
import app.zaki.pet.feature.common.FeaturePreviewScreen

@Composable
fun ChatScreen() {
    FeaturePreviewScreen(
        titleRes = R.string.chat_title,
        headlineRes = R.string.chat_preview_title,
        bodyRes = R.string.chat_preview_body,
        mascotDescriptionRes = R.string.chat_mascot_desc,
        badgeRes = R.string.chat_ai_chip
    )
}
