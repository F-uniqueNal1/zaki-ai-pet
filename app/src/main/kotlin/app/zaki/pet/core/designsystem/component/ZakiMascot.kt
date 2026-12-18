package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.zaki.pet.core.designsystem.theme.ZakiBlush
import app.zaki.pet.core.designsystem.theme.ZakiBrown
import app.zaki.pet.core.designsystem.theme.ZakiCream
import app.zaki.pet.core.designsystem.theme.ZakiOrange

@Composable
fun ZakiMascot(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    showHalo: Boolean = true
) {
    val animation = if (animated) {
        val transition = rememberInfiniteTransition(label = "zaki-mascot")
        val breath by transition.animateFloat(
            initialValue = 0.985f,
            targetValue = 1.015f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 3200
                    0.985f at 0
                    1.015f at 1600
                    0.985f at 3200
                }
            ),
            label = "zaki-breath"
        )
        val blink by transition.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 5600
                    0f at 0
                    0f at 5000
                    1f at 5120
                    1f at 5220
                    0f at 5340
                }
            ),
            label = "zaki-blink"
        )
        breath to blink
    } else {
        1f to 0f
    }
    val breath = animation.first
    val blink = animation.second
    val haloColor = MaterialTheme.colorScheme.primaryContainer
    val semanticsModifier = if (contentDescription == null) {
        Modifier
    } else {
        Modifier.semantics { this.contentDescription = contentDescription }
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = 1f + (breath - 1f) * 0.4f
                scaleY = breath
                transformOrigin = TransformOrigin(0.5f, 0.9f)
            }
            .then(semanticsModifier)
    ) {
        val side = minOf(size.width, size.height)
        val offsetX = (size.width - side) / 2f
        val offsetY = (size.height - side) / 2f
        withTransform({
            translate(offsetX, offsetY)
            scale(scaleX = side / 108f, scaleY = side / 108f, pivot = Offset.Zero)
        }) {
            if (showHalo) {
                drawCircle(
                    color = haloColor.copy(alpha = 0.55f),
                    radius = 50f,
                    center = Offset(54f, 54f)
                )
            }

            val leftEar = Path().apply {
                moveTo(28f, 54f)
                lineTo(22f, 12f)
                lineTo(46f, 38f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(80f, 54f)
                lineTo(86f, 12f)
                lineTo(62f, 38f)
                close()
            }
            drawPath(leftEar, ZakiOrange)
            drawPath(rightEar, ZakiOrange)

            val leftInnerEar = Path().apply {
                moveTo(31f, 46f)
                lineTo(27f, 24f)
                lineTo(42f, 38f)
                close()
            }
            val rightInnerEar = Path().apply {
                moveTo(77f, 46f)
                lineTo(81f, 24f)
                lineTo(66f, 38f)
                close()
            }
            drawPath(leftInnerEar, ZakiCream)
            drawPath(rightInnerEar, ZakiCream)

            val head = Path().apply {
                moveTo(54f, 36f)
                cubicTo(72f, 36f, 83f, 48f, 83f, 64f)
                cubicTo(83f, 80f, 71f, 92f, 54f, 92f)
                cubicTo(37f, 92f, 25f, 80f, 25f, 64f)
                cubicTo(25f, 48f, 36f, 36f, 54f, 36f)
                close()
            }
            drawPath(head, ZakiOrange)

            val muzzle = Path().apply {
                moveTo(54f, 60f)
                cubicTo(64f, 60f, 71f, 67f, 71f, 76f)
                cubicTo(71f, 85f, 63f, 91f, 54f, 91f)
                cubicTo(45f, 91f, 37f, 85f, 37f, 76f)
                cubicTo(37f, 67f, 44f, 60f, 54f, 60f)
                close()
            }
            drawPath(muzzle, ZakiCream)

            drawCircle(ZakiBlush, radius = 3f, center = Offset(42f, 72f))
            drawCircle(ZakiBlush, radius = 3f, center = Offset(66f, 72f))

            val eyeHeight = 8f * (1f - 0.9f * blink)
            drawOval(
                color = ZakiBrown,
                topLeft = Offset(39f, 62f - eyeHeight / 2f),
                size = Size(8f, eyeHeight)
            )
            drawOval(
                color = ZakiBrown,
                topLeft = Offset(61f, 62f - eyeHeight / 2f),
                size = Size(8f, eyeHeight)
            )
            if (blink < 0.4f) {
                drawCircle(
                    color = androidx.compose.ui.graphics.Color.White,
                    radius = 1.3f,
                    center = Offset(44.3f, 60.7f)
                )
                drawCircle(
                    color = androidx.compose.ui.graphics.Color.White,
                    radius = 1.3f,
                    center = Offset(66.3f, 60.7f)
                )
            }

            val nose = Path().apply {
                moveTo(50f, 72f)
                quadraticTo(54f, 69.5f, 58f, 72f)
                quadraticTo(58f, 76.5f, 54f, 78f)
                quadraticTo(50f, 76.5f, 50f, 72f)
                close()
            }
            drawPath(nose, ZakiBrown)

            val smile = Path().apply {
                moveTo(54f, 78f)
                lineTo(54f, 81f)
                moveTo(54f, 81f)
                quadraticTo(50f, 85f, 46f, 82f)
                moveTo(54f, 81f)
                quadraticTo(58f, 85f, 62f, 82f)
            }
            drawPath(
                path = smile,
                color = ZakiBrown,
                style = Stroke(width = 2f, cap = StrokeCap.Round)
            )
        }
    }
}
