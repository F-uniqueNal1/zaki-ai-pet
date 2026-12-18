package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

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
}
