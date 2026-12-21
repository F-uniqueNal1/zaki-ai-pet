package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailySpecialRulesTest {

    private val eligibleItems = ShopCatalog.items.filter { item -> item.price > 0 }

    @Test
    fun specialAlwaysPicksAPaidCatalogItemAtThirtyPercentOff() {
        assertTrue(eligibleItems.isNotEmpty())
        eligibleItems.indices.forEach { day ->
            val special = DailySpecialRules.specialFor(day.toLong())
            assertNotNull(special)
            requireNotNull(special)
            val item = ShopCatalog.itemById(special.itemId)
            assertNotNull(item)
            requireNotNull(item)
            assertTrue(item.price > 0)
            assertEquals(item.price, special.originalPrice)
            assertEquals(30, special.discountPercent)
            val expectedPrice = (item.price * 70 + 99) / 100
            assertEquals(expectedPrice, special.price)
            assertTrue(special.price >= 1)
            assertTrue(special.price < special.originalPrice)
        }
    }

    @Test
    fun specialIsDeterministicForSameDayAndCyclesThroughEveryEligibleItem() {
        val first = DailySpecialRules.specialFor(1234L)
        assertEquals(first, DailySpecialRules.specialFor(1234L))

        val picked = (0L until eligibleItems.size.toLong()).map { day ->
            requireNotNull(DailySpecialRules.specialFor(day)).itemId
        }
        assertEquals(eligibleItems.map { item -> item.id }.toSet(), picked.toSet())
        assertNotEquals(picked[0], picked[1])
    }

    @Test
    fun negativeEpochDaysStillResolveToValidSpecial() {
        val special = DailySpecialRules.specialFor(-1L)
        assertNotNull(special)
        assertEquals(DailySpecialRules.specialFor(eligibleItems.size - 1L), special)
    }

    @Test
    fun priceForAppliesDiscountOnlyToTodaysSpecial() {
        val day = 7L
        val special = requireNotNull(DailySpecialRules.specialFor(day))
        eligibleItems.forEach { item ->
            val expected = if (item.id == special.itemId) special.price else item.price
            assertEquals(expected, DailySpecialRules.priceFor(item, day))
        }
    }
}
