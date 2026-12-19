package app.zaki.pet.feature.game.presentation

import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.feature.game.domain.ShopCatalog
import org.junit.Assert.assertEquals
import org.junit.Test

class GameVisualsTest {

    @Test
    fun legacyShopRoomIdsMapToInteractiveRooms() {
        assertEquals(ZakiRoomStyle.LIVING_ROOM, ShopCatalog.DEFAULT_ROOM_ID.toRoomStyle())
        assertEquals(ZakiRoomStyle.KITCHEN, ShopCatalog.ROOM_OASIS_ID.toRoomStyle())
        assertEquals(ZakiRoomStyle.BATHROOM, ShopCatalog.ROOM_STARLIGHT_ID.toRoomStyle())
        assertEquals(ZakiRoomStyle.BEDROOM, ShopCatalog.ROOM_MOON_PALACE_ID.toRoomStyle())
        assertEquals(ZakiRoomStyle.LIVING_ROOM, "unknown_room".toRoomStyle())
    }
}
