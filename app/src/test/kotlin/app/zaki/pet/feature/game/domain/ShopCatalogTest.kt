package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopCatalogTest {

    @Test
    fun idsAreUniqueAcrossItemsAndPacks() {
        val itemIds = ShopCatalog.items.map { item -> item.id }
        val packIds = ShopCatalog.tokenPacks.map { pack -> pack.id }
        val allIds = itemIds + packIds
        assertEquals(allIds.size, allIds.toSet().size)
        assertEquals(itemIds.size, itemIds.toSet().size)
        assertEquals(packIds.size, packIds.toSet().size)
    }

    @Test
    fun eachCategoryCoversAllStagesWithAscendingPrices() {
        ShopCategory.entries.forEach { category ->
            val items = ShopCatalog.itemsInCategory(category)
            assertEquals(GrowthStage.entries, items.map { item -> item.unlockStage })
            val prices = items.map { item -> item.price }
            assertEquals(prices.sorted(), prices)
            assertEquals(prices.size, prices.toSet().size)
            val expectedFree = category != ShopCategory.OUTFIT
            assertEquals(expectedFree, prices.first() == 0)
            assertTrue(items.drop(1).all { item -> item.price > 0 })
        }
    }

    @Test
    fun defaultOwnedItemsExistAndAreFree() {
        assertEquals(
            setOf(ShopCatalog.DEFAULT_FOOD_ID, ShopCatalog.DEFAULT_ROOM_ID),
            ShopCatalog.defaultOwnedIds
        )
        ShopCatalog.defaultOwnedIds.forEach { id ->
            val item = ShopCatalog.itemById(id)
            assertNotNull(item)
            assertEquals(0, item?.price)
            assertEquals(GrowthStage.BABY, item?.unlockStage)
        }
    }

    @Test
    fun lookupsResolveMatchingCategoriesOnly() {
        val food = ShopCatalog.foodById(ShopCatalog.FOOD_BERRIES_ID)
        assertNotNull(food)
        assertEquals(ShopCategory.FOOD, food?.category)

        val outfit = ShopCatalog.outfitById(ShopCatalog.OUTFIT_CAPE_ID)
        assertNotNull(outfit)
        assertEquals(ShopCategory.OUTFIT, outfit?.category)

        val room = ShopCatalog.roomById(ShopCatalog.ROOM_MOON_PALACE_ID)
        assertNotNull(room)
        assertEquals(ShopCategory.ROOM, room?.category)

        assertNull(ShopCatalog.foodById(ShopCatalog.OUTFIT_CAPE_ID))
        assertNull(ShopCatalog.outfitById(ShopCatalog.ROOM_MOON_PALACE_ID))
        assertNull(ShopCatalog.roomById(ShopCatalog.FOOD_BERRIES_ID))
        assertNull(ShopCatalog.itemById("missing_item"))
        assertNull(ShopCatalog.tokenPackById("missing_pack"))
    }

    @Test
    fun tokenPacksHaveDistinctProductIdsAndPositiveTotals() {
        assertEquals(3, ShopCatalog.tokenPacks.size)
        val productIds = ShopCatalog.tokenPacks.map { pack -> pack.productId }
        assertEquals(productIds.size, productIds.toSet().size)
        assertTrue(productIds.all { id -> id.startsWith("zaki_tokens_") })
        assertEquals(listOf(40, 120, 300), ShopCatalog.tokenPacks.map { pack -> pack.tokens })
        ShopCatalog.tokenPacks.forEach { pack ->
            assertEquals(pack, ShopCatalog.tokenPackById(pack.id))
        }
    }
}
