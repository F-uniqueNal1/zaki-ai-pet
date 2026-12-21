package app.zaki.pet.feature.game.domain

private const val DISCOUNT_PERCENT = 30
private const val FULL_PERCENT = 100

data class DailySpecial(val itemId: String, val originalPrice: Int, val price: Int, val discountPercent: Int)

object DailySpecialRules {
    private val eligibleIds: List<String>
        get() = ShopCatalog.items.filter { item -> item.price > 0 }.map { item -> item.id }

    fun specialFor(epochDay: Long): DailySpecial? {
        val ids = eligibleIds
        val item = if (ids.isEmpty()) {
            null
        } else {
            val index = Math.floorMod(epochDay, ids.size.toLong()).toInt()
            ShopCatalog.itemById(ids[index])
        }
        return item?.let { selected ->
            DailySpecial(
                itemId = selected.id,
                originalPrice = selected.price,
                price = discountedPrice(selected.price),
                discountPercent = DISCOUNT_PERCENT
            )
        }
    }

    fun priceFor(item: ShopItem, epochDay: Long): Int {
        val special = specialFor(epochDay)
        return if (special != null && special.itemId == item.id) special.price else item.price
    }

    private fun discountedPrice(originalPrice: Int): Int {
        val price = (originalPrice * (FULL_PERCENT - DISCOUNT_PERCENT) + FULL_PERCENT - 1) / FULL_PERCENT
        return price.coerceAtLeast(1)
    }
}
