package app.zaki.pet.feature.app

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiIcons

enum class TopLevelDestination(val route: String, @param:StringRes val labelRes: Int, val icon: ImageVector) {
    HOME(route = "home", labelRes = R.string.nav_home, icon = Icons.Filled.Home),
    CHAT(route = "chat", labelRes = R.string.nav_chat, icon = ZakiIcons.Chat),
    PLAY(route = "play", labelRes = R.string.nav_play, icon = Icons.Filled.PlayArrow),
    SHOP(route = "shop", labelRes = R.string.nav_shop, icon = Icons.Filled.ShoppingCart)
}

object AppRoutes {
    const val SETTINGS = "settings"
    const val RIDDLES = "riddles"
    const val SPIN = "spin"
    const val PHOTO_BOOTH = "photo_booth"
    const val TROPHIES = "trophies"
    const val PRIVACY = "privacy"
}
