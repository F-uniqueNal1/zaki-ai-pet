package app.zaki.pet.feature.shop

import androidx.compose.runtime.Composable
import app.zaki.pet.R
import app.zaki.pet.feature.common.FeaturePreviewScreen

@Composable
fun ShopScreen() {
    FeaturePreviewScreen(
        titleRes = R.string.shop_title,
        headlineRes = R.string.shop_preview_title,
        bodyRes = R.string.shop_preview_body,
        mascotDescriptionRes = R.string.shop_mascot_desc
    )
}
