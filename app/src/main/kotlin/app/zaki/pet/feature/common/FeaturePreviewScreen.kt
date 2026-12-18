package app.zaki.pet.feature.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.zaki.pet.core.designsystem.component.FeaturePreview
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader

@Composable
fun FeaturePreviewScreen(
    @StringRes titleRes: Int,
    @StringRes headlineRes: Int,
    @StringRes bodyRes: Int,
    @StringRes mascotDescriptionRes: Int,
    @StringRes badgeRes: Int? = null
) {
    val badgeText = badgeRes?.let { stringResource(it) }
    Column(modifier = Modifier.fillMaxSize()) {
        ZakiScreenHeader(title = stringResource(titleRes))
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewportHeight = maxHeight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                FeaturePreview(
                    title = stringResource(headlineRes),
                    body = stringResource(bodyRes),
                    mascotDescription = stringResource(mascotDescriptionRes),
                    badge = badgeText
                )
            }
        }
    }
}
