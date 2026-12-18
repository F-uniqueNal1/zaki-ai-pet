package app.zaki.pet.feature.game.presentation

import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiMascotStage
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.ShopCatalog

fun GrowthStage.toMascotStage(): ZakiMascotStage = when (this) {
    GrowthStage.BABY -> ZakiMascotStage.BABY
    GrowthStage.KID -> ZakiMascotStage.KID
    GrowthStage.TEEN -> ZakiMascotStage.TEEN
    GrowthStage.ADULT -> ZakiMascotStage.ADULT
}

fun String?.toMascotOutfit(): ZakiMascotOutfit = when (this) {
    ShopCatalog.OUTFIT_SCARF_ID -> ZakiMascotOutfit.SCARF
    ShopCatalog.OUTFIT_VEST_ID -> ZakiMascotOutfit.VEST
    ShopCatalog.OUTFIT_CAPE_ID -> ZakiMascotOutfit.CAPE
    ShopCatalog.OUTFIT_ROBE_ID -> ZakiMascotOutfit.ROBE
    else -> ZakiMascotOutfit.NONE
}

fun String.toRoomStyle(): ZakiRoomStyle = when (this) {
    ShopCatalog.ROOM_OASIS_ID -> ZakiRoomStyle.OASIS_GARDEN
    ShopCatalog.ROOM_STARLIGHT_ID -> ZakiRoomStyle.STARLIGHT_DEN
    ShopCatalog.ROOM_MOON_PALACE_ID -> ZakiRoomStyle.MOON_PALACE
    else -> ZakiRoomStyle.COZY_DUNE
}
