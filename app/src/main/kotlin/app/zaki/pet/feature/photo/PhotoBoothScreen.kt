package app.zaki.pet.feature.photo

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiMascot
import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiMascotPerformance
import app.zaki.pet.core.designsystem.component.ZakiMascotStage
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiRoomStage
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.core.feedback.rememberZakiFeedback
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.gameMessageText
import app.zaki.pet.feature.game.presentation.toMascotOutfit
import app.zaki.pet.feature.game.presentation.toMascotStage
import app.zaki.pet.feature.game.presentation.toRoomStyle
import java.io.File
import java.io.FileOutputStream

private const val PREVIEW_HEIGHT_DP = 300
private const val STICKER_SIZE_DP = 92
private const val JPEG_QUALITY = 90
private const val MAX_PHOTO_DIMENSION = 1600
private const val SHARED_PHOTO_DIR = "shared_photos"

@Composable
fun PhotoBoothScreen(
    viewModel: GameViewModel,
    soundEffectsEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedback = rememberZakiFeedback(soundEffectsEnabled, hapticsEnabled)
    val snackbarHostState = remember { SnackbarHostState() }
    val hasCameraHardware = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    var hasPermission by remember { mutableStateOf(hasCameraPermission(context)) }
    var permissionDenied by remember { mutableStateOf(false) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var captureFailed by remember { mutableStateOf(false) }
    var shareFailed by remember { mutableStateOf(false) }
    val messageEvent = uiState.message
    val messageText = messageEvent?.let { event -> gameMessageText(event.message) }
    val previewDescription = stringResource(R.string.photo_preview_cd)
    val shareChooserTitle = stringResource(R.string.photo_share_chooser)
    val shareCaption = stringResource(R.string.photo_share_caption)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val granted = hasCameraPermission(context)
        hasPermission = granted
        if (granted) permissionDenied = false
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        permissionDenied = !granted
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingPhotoFile
        val bitmap = if (success && file != null) decodePhoto(file) else null
        if (bitmap != null) {
            photo = bitmap
            captureFailed = false
            shareFailed = false
            feedback.sound(ZakiSoundEffect.REWARD)
            feedback.haptic(ZakiHapticCue.SUCCESS)
            viewModel.unlockAchievement(Achievement.PHOTO_STAR)
        } else {
            captureFailed = true
        }
        pendingPhotoFile = null
    }
    val requestCamera: () -> Unit = {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    val takePhoto: () -> Unit = {
        if (!hasPermission) {
            requestCamera()
        } else if (!hasCameraHardware) {
            captureFailed = true
        } else {
            val capture = createCapture(context)
            if (capture == null) {
                captureFailed = true
            } else {
                pendingPhotoFile = capture.file
                captureFailed = false
                shareFailed = false
                feedback.sound(ZakiSoundEffect.OPEN)
                feedback.haptic(ZakiHapticCue.TAP)
                cameraLauncher.launch(capture.uri)
            }
        }
    }
    val sharePhoto: () -> Unit = {
        val bitmap = photo
        if (bitmap != null) {
            val shared = shareBitmap(
                context = context,
                bitmap = bitmap,
                caption = shareCaption,
                chooserTitle = shareChooserTitle
            )
            if (shared) {
                shareFailed = false
                feedback.sound(ZakiSoundEffect.PAGE)
                feedback.haptic(ZakiHapticCue.TAP)
            } else {
                shareFailed = true
            }
        }
    }
    LaunchedEffect(messageEvent?.id) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(message = messageText, withDismissAction = true)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZakiScreenHeader(
                title = stringResource(R.string.photo_title),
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
                        text = stringResource(R.string.photo_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PhotoPreviewCard(
                        bitmap = photo,
                        previewDescription = previewDescription,
                        stage = uiState.stage.toMascotStage(),
                        outfit = uiState.activeOutfitId.toMascotOutfit(),
                        roomStyle = uiState.activeRoomThemeId.toRoomStyle()
                    )
                    PhotoBoothStatusCard(
                        hasPermission = hasPermission,
                        permissionDenied = permissionDenied,
                        hasCameraHardware = hasCameraHardware,
                        onGrant = requestCamera
                    )
                    PhotoFailureMessages(
                        captureFailed = captureFailed,
                        shareFailed = shareFailed
                    )
                    PhotoActionSection(
                        hasPhoto = photo != null,
                        hasPermission = hasPermission,
                        hasCameraHardware = hasCameraHardware,
                        onRetake = takePhoto,
                        onShare = sharePhoto
                    )
                    Spacer(modifier = Modifier.height(ZakiSpacing.lg))
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(ZakiSpacing.md)
        )
    }
}

private data class PendingCapture(val file: File, val uri: Uri)

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

@Composable
private fun PhotoPreviewCard(
    bitmap: Bitmap?,
    previewDescription: String,
    stage: ZakiMascotStage,
    outfit: ZakiMascotOutfit,
    roomStyle: ZakiRoomStyle
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(PREVIEW_HEIGHT_DP.dp)
                .padding(ZakiSpacing.sm)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = previewDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.large)
                )
            } else {
                ZakiRoomStage(
                    roomStyle = roomStyle,
                    stage = stage,
                    outfit = outfit,
                    contentDescription = previewDescription,
                    performance = ZakiMascotPerformance.BOUNCE,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ZakiMascot(
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(ZakiSpacing.sm)
                    .size(STICKER_SIZE_DP.dp),
                animated = false,
                showHalo = false,
                stage = stage,
                outfit = outfit,
                performance = ZakiMascotPerformance.CHEER
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(ZakiSpacing.sm),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
            ) {
                Text(
                    text = stringResource(R.string.photo_frame_caption),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs)
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(denied: Boolean, onGrant: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Text(
                text = stringResource(R.string.photo_permission_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.photo_permission_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (denied) {
                Text(
                    text = stringResource(R.string.photo_permission_denied),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ZakiPrimaryButton(
                text = stringResource(R.string.photo_permission_grant),
                onClick = onGrant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PhotoBoothStatusCard(
    hasPermission: Boolean,
    permissionDenied: Boolean,
    hasCameraHardware: Boolean,
    onGrant: () -> Unit
) {
    if (!hasPermission) {
        PermissionCard(
            denied = permissionDenied,
            onGrant = onGrant
        )
    } else if (!hasCameraHardware) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Text(
                text = stringResource(R.string.photo_camera_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(ZakiSpacing.md)
            )
        }
    }
}

@Composable
private fun PhotoFailureMessages(captureFailed: Boolean, shareFailed: Boolean) {
    if (captureFailed) {
        PhotoFailureText(textRes = R.string.photo_capture_failed)
    }
    if (shareFailed) {
        PhotoFailureText(textRes = R.string.photo_share_failed)
    }
}

@Composable
private fun PhotoFailureText(@StringRes textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PhotoActionSection(
    hasPhoto: Boolean,
    hasPermission: Boolean,
    hasCameraHardware: Boolean,
    onRetake: () -> Unit,
    onShare: () -> Unit
) {
    if (hasPhoto) {
        Text(
            text = stringResource(R.string.photo_saved_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            ZakiSecondaryButton(
                text = stringResource(R.string.photo_retake),
                onClick = onRetake,
                enabled = hasPermission && hasCameraHardware,
                modifier = Modifier.weight(1f)
            )
            ZakiPrimaryButton(
                text = stringResource(R.string.photo_share),
                onClick = onShare,
                leadingIcon = Icons.Filled.Star,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        ZakiPrimaryButton(
            text = stringResource(R.string.photo_capture),
            onClick = onRetake,
            enabled = hasPermission && hasCameraHardware,
            leadingIcon = Icons.Filled.Favorite,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun createCapture(context: Context): PendingCapture? = runCatching {
    val dir = File(context.cacheDir, SHARED_PHOTO_DIR).apply { mkdirs() }
    val file = File(dir, "zaki_capture_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    PendingCapture(file = file, uri = uri)
}.getOrNull()

private fun decodePhoto(file: File): Bitmap? {
    val hasContent = file.exists() && file.length() > 0L
    return if (hasContent) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                null
            } else {
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sampleSizeFor(width = bounds.outWidth, height = bounds.outHeight)
                }
                BitmapFactory.decodeFile(file.absolutePath, options)
            }
        }.getOrNull()
    } else {
        null
    }
}

private fun sampleSizeFor(width: Int, height: Int): Int {
    var sample = 1
    while (width / sample > MAX_PHOTO_DIMENSION || height / sample > MAX_PHOTO_DIMENSION) {
        sample *= 2
    }
    return sample
}

private fun shareBitmap(context: Context, bitmap: Bitmap, caption: String, chooserTitle: String): Boolean =
    runCatching {
        val dir = File(context.cacheDir, SHARED_PHOTO_DIR).apply { mkdirs() }
        val file = File(dir, "zaki_photo_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)
