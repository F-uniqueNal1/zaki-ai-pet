package app.zaki.pet.feature.game.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.zaki.pet.R
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.ShopCatalog

@StringRes
fun stageLabelRes(stage: GrowthStage): Int = when (stage) {
    GrowthStage.BABY -> R.string.stage_baby
    GrowthStage.KID -> R.string.stage_kid
    GrowthStage.TEEN -> R.string.stage_teen
    GrowthStage.ADULT -> R.string.stage_adult
}

@StringRes
fun itemNameRes(itemId: String): Int = when (itemId) {
    ShopCatalog.FOOD_BERRIES_ID -> R.string.item_food_berries_name
    ShopCatalog.FOOD_CRICKET_ID -> R.string.item_food_cricket_name
    ShopCatalog.FOOD_FIG_ID -> R.string.item_food_fig_name
    ShopCatalog.FOOD_POMEGRANATE_ID -> R.string.item_food_pomegranate_name
    ShopCatalog.OUTFIT_SCARF_ID -> R.string.item_outfit_scarf_name
    ShopCatalog.OUTFIT_VEST_ID -> R.string.item_outfit_vest_name
    ShopCatalog.OUTFIT_CAPE_ID -> R.string.item_outfit_cape_name
    ShopCatalog.OUTFIT_ROBE_ID -> R.string.item_outfit_robe_name
    ShopCatalog.ROOM_COZY_DUNE_ID -> R.string.item_room_cozy_name
    ShopCatalog.ROOM_OASIS_ID -> R.string.item_room_oasis_name
    ShopCatalog.ROOM_STARLIGHT_ID -> R.string.item_room_starlight_name
    ShopCatalog.ROOM_MOON_PALACE_ID -> R.string.item_room_moon_name
    else -> R.string.item_unknown_name
}

@StringRes
fun itemDescriptionRes(itemId: String): Int = when (itemId) {
    ShopCatalog.FOOD_BERRIES_ID -> R.string.item_food_berries_desc
    ShopCatalog.FOOD_CRICKET_ID -> R.string.item_food_cricket_desc
    ShopCatalog.FOOD_FIG_ID -> R.string.item_food_fig_desc
    ShopCatalog.FOOD_POMEGRANATE_ID -> R.string.item_food_pomegranate_desc
    ShopCatalog.OUTFIT_SCARF_ID -> R.string.item_outfit_scarf_desc
    ShopCatalog.OUTFIT_VEST_ID -> R.string.item_outfit_vest_desc
    ShopCatalog.OUTFIT_CAPE_ID -> R.string.item_outfit_cape_desc
    ShopCatalog.OUTFIT_ROBE_ID -> R.string.item_outfit_robe_desc
    ShopCatalog.ROOM_COZY_DUNE_ID -> R.string.item_room_cozy_desc
    ShopCatalog.ROOM_OASIS_ID -> R.string.item_room_oasis_desc
    ShopCatalog.ROOM_STARLIGHT_ID -> R.string.item_room_starlight_desc
    ShopCatalog.ROOM_MOON_PALACE_ID -> R.string.item_room_moon_desc
    else -> R.string.item_unknown_desc
}

@StringRes
fun tokenPackNameRes(packId: String): Int = when (packId) {
    ShopCatalog.PACK_POUCH_ID -> R.string.pack_pouch_name
    ShopCatalog.PACK_BASKET_ID -> R.string.pack_basket_name
    ShopCatalog.PACK_CHEST_ID -> R.string.pack_chest_name
    else -> R.string.item_unknown_name
}

@Composable
fun gameMessageText(message: GameMessage): String = when (message) {
    is GameMessage.CareApplied, is GameMessage.CareBlocked -> careMessageText(message)
    is GameMessage.DailyClaimed, is GameMessage.DailyAlreadyClaimed -> dailyMessageText(message)
    is GameMessage.ItemPurchased -> pluralStringResource(
        R.plurals.msg_item_purchased,
        message.price,
        stringResource(itemNameRes(message.itemId)),
        message.price
    )
    is GameMessage.ItemPurchaseBlocked -> purchaseBlockedText(message)
    is GameMessage.ItemEquipped -> equippedMessageText(message.itemId)
    is GameMessage.EquipBlocked -> equipBlockedText(message.reason)
    is GameMessage.PackPurchased -> packPurchasedText(message)
    is GameMessage.PackPurchaseFailed -> packFailedText(message.failure)
}

@Composable
private fun careMessageText(message: GameMessage): String = when (message) {
    is GameMessage.CareApplied -> {
        val base = careAppliedBase(message)
        val grewUpTo = message.grewUpTo
        if (grewUpTo != null) {
            val stageName = stringResource(stageLabelRes(grewUpTo))
            base + " " + stringResource(R.string.msg_grew_up, stageName)
        } else {
            base
        }
    }
    is GameMessage.CareBlocked -> careBlockedText(message.reason)
    else -> ""
}

@Composable
private fun careAppliedBase(message: GameMessage.CareApplied): String = when (message.action) {
    CareAction.FEED -> {
        val foodName = stringResource(itemNameRes(message.foodId ?: ShopCatalog.DEFAULT_FOOD_ID))
        stringResource(R.string.msg_care_fed, foodName, message.xpGained)
    }
    CareAction.PLAY -> stringResource(R.string.msg_care_played, message.xpGained)
    CareAction.REST -> stringResource(R.string.msg_care_rested, message.xpGained)
}

@Composable
private fun careBlockedText(reason: CareBlockReason): String {
    val resId = when (reason) {
        CareBlockReason.TOO_FULL -> R.string.msg_blocked_too_full
        CareBlockReason.TOO_TIRED -> R.string.msg_blocked_too_tired
        CareBlockReason.ALREADY_HAPPY -> R.string.msg_blocked_already_happy
        CareBlockReason.FULL_OF_ENERGY -> R.string.msg_blocked_full_energy
        CareBlockReason.UNKNOWN_FOOD -> R.string.msg_blocked_unknown_food
        CareBlockReason.FOOD_NOT_OWNED -> R.string.msg_blocked_food_not_owned
        CareBlockReason.STAGE_LOCKED -> R.string.msg_blocked_stage_locked
    }
    return stringResource(resId)
}

@Composable
private fun dailyMessageText(message: GameMessage): String = when (message) {
    is GameMessage.DailyClaimed -> pluralStringResource(
        R.plurals.msg_daily_claimed,
        message.tokens,
        message.tokens,
        message.day
    )
    is GameMessage.DailyAlreadyClaimed -> stringResource(R.string.msg_daily_already_claimed)
    else -> ""
}

@Composable
private fun purchaseBlockedText(message: GameMessage.ItemPurchaseBlocked): String {
    val text = when (message.reason) {
        PurchaseBlockReason.ALREADY_OWNED -> stringResource(R.string.msg_item_already_owned)
        PurchaseBlockReason.STAGE_LOCKED -> {
            val stage = ShopCatalog.itemById(message.itemId)?.unlockStage ?: GrowthStage.BABY
            stringResource(R.string.msg_item_stage_locked, stringResource(stageLabelRes(stage)))
        }
        PurchaseBlockReason.INSUFFICIENT_TOKENS -> {
            pluralStringResource(
                R.plurals.msg_item_insufficient_tokens,
                message.shortfall,
                message.shortfall
            )
        }
        PurchaseBlockReason.ITEM_NOT_FOUND -> stringResource(R.string.msg_item_not_found)
    }
    return text
}

@Composable
private fun equippedMessageText(itemId: String?): String = if (itemId == null) {
    stringResource(R.string.msg_outfit_removed)
} else {
    stringResource(R.string.msg_item_equipped, stringResource(itemNameRes(itemId)))
}

@Composable
private fun equipBlockedText(reason: EquipBlockReason): String {
    val resId = when (reason) {
        EquipBlockReason.NOT_OWNED -> R.string.msg_equip_not_owned
        EquipBlockReason.WRONG_CATEGORY -> R.string.msg_equip_wrong_category
        EquipBlockReason.ITEM_NOT_FOUND -> R.string.msg_equip_not_found
    }
    return stringResource(resId)
}

@Composable
private fun packPurchasedText(message: GameMessage.PackPurchased): String {
    val resId = if (message.preview) R.plurals.msg_pack_preview else R.plurals.msg_pack_purchased
    return pluralStringResource(resId, message.tokens, message.tokens)
}

@Composable
private fun packFailedText(failure: PackPurchaseFailure): String {
    val resId = when (failure) {
        PackPurchaseFailure.CANCELLED -> R.string.msg_pack_cancelled
        PackPurchaseFailure.PENDING -> R.string.msg_pack_pending
        PackPurchaseFailure.UNAVAILABLE -> R.string.msg_pack_unavailable
        PackPurchaseFailure.PRODUCT_NOT_FOUND -> R.string.msg_pack_product_not_found
        PackPurchaseFailure.STORE_ERROR -> R.string.msg_pack_store_error
        PackPurchaseFailure.TIMEOUT -> R.string.msg_pack_timeout
        PackPurchaseFailure.BALANCE_FULL -> R.string.msg_pack_balance_full
    }
    return stringResource(resId)
}
