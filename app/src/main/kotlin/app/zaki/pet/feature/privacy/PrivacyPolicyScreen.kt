package app.zaki.pet.feature.privacy

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.theme.ZakiSpacing

private data class PrivacySection(@param:StringRes val titleRes: Int, @param:StringRes val bodyRes: Int)

private val privacySections = listOf(
    PrivacySection(R.string.privacy_ai_title, R.string.privacy_ai_body),
    PrivacySection(R.string.privacy_voice_title, R.string.privacy_voice_body),
    PrivacySection(R.string.privacy_camera_title, R.string.privacy_camera_body),
    PrivacySection(R.string.privacy_data_title, R.string.privacy_data_body),
    PrivacySection(R.string.privacy_children_title, R.string.privacy_children_body),
    PrivacySection(R.string.privacy_third_party_title, R.string.privacy_third_party_body),
    PrivacySection(R.string.privacy_contact_title, R.string.privacy_contact_body)
)

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        ZakiScreenHeader(
            title = stringResource(R.string.privacy_title),
            onBack = onBack,
            backContentDescription = stringResource(R.string.cd_navigate_back)
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = ZakiSpacing.lg, vertical = ZakiSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
            ) {
                Text(
                    text = stringResource(R.string.privacy_updated),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.privacy_intro),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                privacySections.forEach { section ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(ZakiSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
                        ) {
                            Text(
                                text = stringResource(section.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(section.bodyRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(ZakiSpacing.lg))
            }
        }
    }
}
