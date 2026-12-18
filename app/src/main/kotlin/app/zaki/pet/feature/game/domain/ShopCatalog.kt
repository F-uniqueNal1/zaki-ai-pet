package app.zaki.pet.feature.game.domain

enum class ShopCategory {
    FOOD,
    OUTFIT,
    ROOM
}

sealed interface ShopItem {
    val id: String
    val category: ShopCategory
    val price: Int
    val unlockStage: GrowthStage
}

data class FoodItem(
    override val id: String,
    override val price: Int,
    override val unlockStage: GrowthStage,
    val hungerRestore: Int,
    val happinessBoost: Int,
    val xpGain: Int
) : ShopItem {
    override val category: ShopCategory
        get() = ShopCategory.FOOD
}

data class OutfitItem(override val id: String, override val price: Int, override val unlockStage: GrowthStage) :
    ShopItem {
    override val category: ShopCategory
        get() = ShopCategory.OUTFIT
}

data class RoomThemeItem(override val id: String, override val price: Int, override val unlockStage: GrowthStage) :
    ShopItem {
    override val category: ShopCategory
        get() = ShopCategory.ROOM
}

data class TokenPack(val id: String, val productId: String, val tokens: Int)

object ShopCatalog {
    const val FOOD_BERRIES_ID = "food_berries"
    const val FOOD_CRICKET_ID = "food_cricket_crunch"
    const val FOOD_FIG_ID = "food_fig_feast"
    const val FOOD_POMEGRANATE_ID = "food_golden_pomegranate"

    const val OUTFIT_SCARF_ID = "outfit_sunny_scarf"
    const val OUTFIT_VEST_ID = "outfit_explorer_vest"
    const val OUTFIT_CAPE_ID = "outfit_star_cape"
    const val OUTFIT_ROBE_ID = "outfit_royal_robe"

    const val ROOM_COZY_DUNE_ID = "room_cozy_dune"
    const val ROOM_OASIS_ID = "room_oasis_garden"
    const val ROOM_STARLIGHT_ID = "room_starlight_den"
    const val ROOM_MOON_PALACE_ID = "room_moon_palace"

    const val DEFAULT_FOOD_ID = FOOD_BERRIES_ID
    const val DEFAULT_ROOM_ID = ROOM_COZY_DUNE_ID

    const val PACK_POUCH_ID = "pack_pouch"
    const val PACK_BASKET_ID = "pack_basket"
    const val PACK_CHEST_ID = "pack_chest"

    private const val POUCH_TOKENS = 40
    private const val BASKET_TOKENS = 120
    private const val CHEST_TOKENS = 300

    private const val BERRY_HUNGER = 28
    private const val BERRY_HAPPINESS = 6
    private const val BERRY_XP = 6
    private const val CRICKET_PRICE = 25
    private const val CRICKET_HUNGER = 38
    private const val CRICKET_HAPPINESS = 8
    private const val CRICKET_XP = 8
    private const val FIG_PRICE = 45
    private const val FIG_HUNGER = 46
    private const val FIG_HAPPINESS = 10
    private const val FIG_XP = 10
    private const val POMEGRANATE_PRICE = 80
    private const val POMEGRANATE_HUNGER = 55
    private const val POMEGRANATE_HAPPINESS = 14
    private const val POMEGRANATE_XP = 14

    private const val SCARF_PRICE = 30
    private const val VEST_PRICE = 60
    private const val CAPE_PRICE = 100
    private const val ROBE_PRICE = 150

    private const val OASIS_PRICE = 70
    private const val STARLIGHT_PRICE = 120
    private const val MOON_PALACE_PRICE = 180

    val foods: List<FoodItem> = listOf(
        FoodItem(
            id = FOOD_BERRIES_ID,
            price = 0,
            unlockStage = GrowthStage.BABY,
            hungerRestore = BERRY_HUNGER,
            happinessBoost = BERRY_HAPPINESS,
            xpGain = BERRY_XP
        ),
        FoodItem(
            id = FOOD_CRICKET_ID,
            price = CRICKET_PRICE,
            unlockStage = GrowthStage.KID,
            hungerRestore = CRICKET_HUNGER,
            happinessBoost = CRICKET_HAPPINESS,
            xpGain = CRICKET_XP
        ),
        FoodItem(
            id = FOOD_FIG_ID,
            price = FIG_PRICE,
            unlockStage = GrowthStage.TEEN,
            hungerRestore = FIG_HUNGER,
            happinessBoost = FIG_HAPPINESS,
            xpGain = FIG_XP
        ),
        FoodItem(
            id = FOOD_POMEGRANATE_ID,
            price = POMEGRANATE_PRICE,
            unlockStage = GrowthStage.ADULT,
            hungerRestore = POMEGRANATE_HUNGER,
            happinessBoost = POMEGRANATE_HAPPINESS,
            xpGain = POMEGRANATE_XP
        )
    )

    val outfits: List<OutfitItem> = listOf(
        OutfitItem(
            id = OUTFIT_SCARF_ID,
            price = SCARF_PRICE,
            unlockStage = GrowthStage.BABY
        ),
        OutfitItem(
            id = OUTFIT_VEST_ID,
            price = VEST_PRICE,
            unlockStage = GrowthStage.KID
        ),
        OutfitItem(
            id = OUTFIT_CAPE_ID,
            price = CAPE_PRICE,
            unlockStage = GrowthStage.TEEN
        ),
        OutfitItem(
            id = OUTFIT_ROBE_ID,
            price = ROBE_PRICE,
            unlockStage = GrowthStage.ADULT
        )
    )

    val rooms: List<RoomThemeItem> = listOf(
        RoomThemeItem(
            id = ROOM_COZY_DUNE_ID,
            price = 0,
            unlockStage = GrowthStage.BABY
        ),
        RoomThemeItem(
            id = ROOM_OASIS_ID,
            price = OASIS_PRICE,
            unlockStage = GrowthStage.KID
        ),
        RoomThemeItem(
            id = ROOM_STARLIGHT_ID,
            price = STARLIGHT_PRICE,
            unlockStage = GrowthStage.TEEN
        ),
        RoomThemeItem(
            id = ROOM_MOON_PALACE_ID,
            price = MOON_PALACE_PRICE,
            unlockStage = GrowthStage.ADULT
        )
    )

    val tokenPacks: List<TokenPack> = listOf(
        TokenPack(id = PACK_POUCH_ID, productId = "zaki_tokens_40", tokens = POUCH_TOKENS),
        TokenPack(id = PACK_BASKET_ID, productId = "zaki_tokens_120", tokens = BASKET_TOKENS),
        TokenPack(id = PACK_CHEST_ID, productId = "zaki_tokens_300", tokens = CHEST_TOKENS)
    )

    val defaultOwnedIds: Set<String> = setOf(DEFAULT_FOOD_ID, DEFAULT_ROOM_ID)

    val items: List<ShopItem> = foods + outfits + rooms

    fun itemsInCategory(category: ShopCategory): List<ShopItem> = when (category) {
        ShopCategory.FOOD -> foods
        ShopCategory.OUTFIT -> outfits
        ShopCategory.ROOM -> rooms
    }

    fun itemById(id: String): ShopItem? = items.firstOrNull { item -> item.id == id }

    fun foodById(id: String): FoodItem? = foods.firstOrNull { food -> food.id == id }

    fun outfitById(id: String): OutfitItem? = outfits.firstOrNull { outfit -> outfit.id == id }

    fun roomById(id: String): RoomThemeItem? = rooms.firstOrNull { room -> room.id == id }

    fun tokenPackById(id: String): TokenPack? = tokenPacks.firstOrNull { pack -> pack.id == id }
}
