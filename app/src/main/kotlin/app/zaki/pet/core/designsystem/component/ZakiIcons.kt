package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private const val ICON_STROKE_WIDTH = 1.8f

private fun bookPath() = ImageVector.Builder(
    name = "ZakiStory",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = ICON_STROKE_WIDTH,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(3.5f, 6f)
        curveTo(5.5f, 5.2f, 9.5f, 5.2f, 12f, 7f)
        curveTo(14.5f, 5.2f, 18.5f, 5.2f, 20.5f, 6f)
        verticalLineTo(18.5f)
        curveTo(18.5f, 17.7f, 14.5f, 17.7f, 12f, 19.5f)
        curveTo(9.5f, 17.7f, 5.5f, 17.7f, 3.5f, 18.5f)
        close()
    }
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = ICON_STROKE_WIDTH,
        strokeLineCap = StrokeCap.Round
    ) {
        moveTo(12f, 7f)
        verticalLineTo(19.5f)
        moveTo(6.2f, 9.5f)
        lineTo(9.4f, 10.2f)
        moveTo(6.2f, 13f)
        lineTo(9.4f, 13.7f)
        moveTo(17.8f, 9.5f)
        lineTo(14.6f, 10.2f)
        moveTo(17.8f, 13f)
        lineTo(14.6f, 13.7f)
    }
}.build()

private fun smilePath() = ImageVector.Builder(
    name = "ZakiJoke",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = ICON_STROKE_WIDTH,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(12f, 3.2f)
        curveTo(16.86f, 3.2f, 20.8f, 7.14f, 20.8f, 12f)
        curveTo(20.8f, 16.86f, 16.86f, 20.8f, 12f, 20.8f)
        curveTo(7.14f, 20.8f, 3.2f, 16.86f, 3.2f, 12f)
        curveTo(3.2f, 7.14f, 7.14f, 3.2f, 12f, 3.2f)
        close()
    }
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round
    ) {
        moveTo(8.8f, 9.2f)
        lineTo(8.8f, 10.2f)
        moveTo(15.2f, 9.2f)
        lineTo(15.2f, 10.2f)
    }
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(7.8f, 13.6f)
        curveTo(9.2f, 16.2f, 14.8f, 16.2f, 16.2f, 13.6f)
    }
}.build()

private fun micPath() = ImageVector.Builder(
    name = "ZakiMic",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = ICON_STROKE_WIDTH,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(12f, 3f)
        curveTo(13.66f, 3f, 15f, 4.34f, 15f, 6f)
        verticalLineTo(11f)
        curveTo(15f, 12.66f, 13.66f, 14f, 12f, 14f)
        curveTo(10.34f, 14f, 9f, 12.66f, 9f, 11f)
        verticalLineTo(6f)
        curveTo(9f, 4.34f, 10.34f, 3f, 12f, 3f)
        close()
        moveTo(5f, 11f)
        curveTo(5f, 14.87f, 8.13f, 18f, 12f, 18f)
        curveTo(15.87f, 18f, 19f, 14.87f, 19f, 11f)
        moveTo(12f, 18f)
        verticalLineTo(21f)
        moveTo(8.5f, 21f)
        horizontalLineTo(15.5f)
    }
}.build()

private fun reportPath() = ImageVector.Builder(
    name = "ZakiReport",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = ICON_STROKE_WIDTH,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(5f, 21f)
        verticalLineTo(4f)
        moveTo(5f, 4f)
        horizontalLineTo(17f)
        lineTo(14.5f, 8f)
        lineTo(17f, 12f)
        horizontalLineTo(5f)
    }
}.build()

object ZakiIcons {
    val Chat: ImageVector by lazy {
        ImageVector.Builder(
            name = "ZakiChat",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 4f)
                horizontalLineTo(19f)
                curveTo(20.66f, 4f, 22f, 5.34f, 22f, 7f)
                verticalLineTo(15f)
                curveTo(22f, 16.66f, 20.66f, 18f, 19f, 18f)
                horizontalLineTo(12f)
                lineTo(7f, 22f)
                verticalLineTo(18f)
                horizontalLineTo(5f)
                curveTo(3.34f, 18f, 2f, 16.66f, 2f, 15f)
                verticalLineTo(7f)
                curveTo(2f, 5.34f, 3.34f, 4f, 5f, 4f)
                close()
            }
        }.build()
    }

    val Story: ImageVector by lazy { bookPath() }

    val Joke: ImageVector by lazy { smilePath() }

    val Mic: ImageVector by lazy { micPath() }

    val Report: ImageVector by lazy { reportPath() }
}
