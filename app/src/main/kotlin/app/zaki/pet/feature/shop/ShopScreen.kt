package app.zaki.pet.feature.shop

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiBadge
import app.zaki.pet.core.designsystem.component.ZakiMascotPerformance
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiRoomStage
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.component.ZakiTokenPill
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.DailySpecial
import app.zaki.pet.feature.game.domain.FoodItem
import app.zaki.pet.feature.game.domain.OutfitItem
import app.zaki.pet.feature.game.domain.RoomThemeItem
import app.zaki.pet.feature.game.domain.ShopCatalog
import app.zaki.pet.feature.game.domain.ShopCategory
import app.zaki.pet.feature.game.domain.ShopItem
import app.zaki.pet.feature.game.domain.TokenPack
import app.zaki.pet.feature.game.presentation.GameUiState
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.gameMessageText
import app.zaki.pet.feature.game.presentation.itemDescriptionRes
import app.zaki.pet.feature.game.presentation.itemNameRes
import app.zaki.pet.feature.game.presentation.stageLabelRes
import app.zaki.pet.feature.game.presentation.toMascotOutfit
import app.zaki.pet.feature.game.presentation.toMascotStage
import app.zaki.pet.feature.game.presentation.toRoomStyle
import app.zaki.pet.feature.game.presentation.tokenPackNameRes
import app.zaki.pet.feature.parental.presentation.ParentalGateDialog

private val PACK_CARD_WIDTH = 176.dp
private const val PREVIEW_HEIGHT_DP = 220

private enum class ShopSection(@param:StringRes val labelRes: Int) {
    FOOD(R.string.shop_category_food),
    OUTFIT(R.string.shop_category_outfit),
    ROOM(R.string.shop_category_room),
    PACKS(R.string.shop_category_packs);

    fun toCategory(): ShopCategory? = when (this) {
        FOOD -> ShopCategory.FOOD
        OUTFIT -> ShopCategory.OUTFIT
        ROOM -> ShopCategory.ROOM
        PACKS -> null
    }

    companion object {
        fun fromCategory(category: ShopCategory): ShopSection = when (category) {
            ShopCategory.FOOD -> FOOD
            ShopCategory.OUTFIT -> OUTFIT
            ShopCategory.ROOM -> ROOM
        }
    }
}

@Composable
fun ShopScreen(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var section by rememberSaveable { mutableStateOf(ShopSection.FOOD) }
    var previewItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var gatePackId by remember { mutableStateOf<String?>(null) }
    var confirmPackId by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val messageEvent = uiState.message
    val messageText = messageEvent?.let { event -> gameMessageText(event.message) }
    val previewItem = previewItemId?.let { itemId -> ShopCatalog.itemById(itemId) }
    LaunchedEffect(messageEvent?.id) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(message = messageText, withDismissAction = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZakiScreenHeader(
                title = stringResource(R.string.shop_title),
                trailingContent = { ZakiTokenPill(tokens = uiState.tokens) }
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = ZakiSpacing.lg, vertical = ZakiSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
                ) {
                    item {
                        PreviewModeBanner(mode = uiState.billingMode)
                    }
                    uiState.dailySpecial?.let { special ->
                        item {
                            DailySpecialCard(
                                special = special,
                                uiState = uiState,
                                onPreview = {
                                    previewItemId = special.itemId
                                    ShopCatalog.itemById(special.itemId)?.let { item ->
                                        section = ShopSection.fromCategory(item.category)
                                    }
                                },
                                onBuy = { viewModel.purchaseItem(special.itemId) }
                            )
                        }
                    }
                    item {
                        TryOnPreviewCard(uiState = uiState, previewItem = previewItem)
                    }
                    item {
                        CategorySelector(
                            selected = section,
                            onSelect = { selected -> section = selected }
                        )
                    }
                    val category = section.toCategory()
                    if (category == null) {
                        item {
                            TokenPacksSection(
                                billingMode = uiState.billingMode,
                                isPurchasing = uiState.isPurchasing,
                                onPackClick = { packId ->
                                    viewModel.clearMessage()
                                    gatePackId = packId
                                }
                            )
                        }
                    } else {
                        items(
                            items = ShopCatalog.itemsInCategory(category),
                            key = { item -> item.id }
                        ) { item ->
                            ShopItemCard(
                                item = item,
                                uiState = uiState,
                                special = uiState.dailySpecial?.takeIf { special -> special.itemId == item.id },
                                previewing = previewItemId == item.id,
                                onPreview = { previewItemId = item.id },
                                onBuy = viewModel::purchaseItem,
                                onEquipOutfit = viewModel::equipOutfit,
                                onEquipRoom = viewModel::equipRoomTheme
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(ZakiSpacing.md))
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(ZakiSpacing.md)
        )
    }

    gatePackId?.let { packId ->
        ParentalGateDialog(
            onSuccess = {
                gatePackId = null
                confirmPackId = packId
            },
            onDismiss = { gatePackId = null }
        )
    }

    confirmPackId?.let { packId ->
        val pack = ShopCatalog.tokenPackById(packId)
        if (pack != null) {
            PackConfirmDialog(
                pack = pack,
                billingMode = uiState.billingMode,
                onConfirm = {
                    confirmPackId = null
                    viewModel.purchaseTokenPack(pack.id)
                },
                onDismiss = { confirmPackId = null }
            )
        }
    }
}

@Composable
private fun PreviewModeBanner(mode: BillingMode) {
    if (mode != BillingMode.PREVIEW) return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(ZakiSpacing.sm))
                Text(
                    text = stringResource(R.string.shop_preview_badge),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = stringResource(R.string.shop_preview_body),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun DailySpecialCard(special: DailySpecial, uiState: GameUiState, onPreview: () -> Unit, onBuy: () -> Unit) {
    val item = ShopCatalog.itemById(special.itemId) ?: return
    val unlocked = uiState.stage.isAtLeast(item.unlockStage)
    val owned = uiState.owns(item.id)
    val savings = (special.originalPrice - special.price).coerceAtLeast(0)
    val priceDescription = stringResource(R.string.shop_daily_price_cd, special.price)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.shop_daily_special_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                ZakiBadge(text = stringResource(R.string.shop_daily_special_off, special.discountPercent))
            }
            Text(
                text = stringResource(R.string.shop_daily_special_body, stringResource(itemNameRes(item.id))),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = priceDescription
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = special.price.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(ZakiSpacing.sm))
                Text(
                    text = stringResource(R.string.shop_original_price, special.originalPrice),
                    style = MaterialTheme.typography.bodySmall,
                    textDecoration = TextDecoration.LineThrough
                )
                Spacer(modifier = Modifier.width(ZakiSpacing.sm))
                Text(
                    text = stringResource(R.string.shop_daily_special_save, savings),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.extendedColors.success
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
            ) {
                ZakiSecondaryButton(
                    text = stringResource(R.string.shop_preview_item),
                    onClick = onPreview,
                    modifier = Modifier.weight(1f)
                )
                if (!unlocked) {
                    ZakiPrimaryButton(
                        text = stringResource(
                            R.string.shop_locked_until,
                            stringResource(stageLabelRes(item.unlockStage))
                        ),
                        onClick = {},
                        enabled = false,
                        leadingIcon = Icons.Filled.Lock,
                        modifier = Modifier.weight(1f)
                    )
                } else if (!owned) {
                    ZakiPrimaryButton(
                        text = stringResource(R.string.shop_buy_button),
                        onClick = onBuy,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    OwnedLabel(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TryOnPreviewCard(uiState: GameUiState, previewItem: ShopItem?) {
    val previewDescription = stringResource(R.string.cd_shop_try_on)
    val stage = uiState.stage.toMascotStage()
    val outfit = when (previewItem) {
        is OutfitItem -> previewItem.id.toMascotOutfit()
        else -> uiState.activeOutfitId.toMascotOutfit()
    }
    val roomStyle = when (previewItem) {
        is RoomThemeItem -> previewItem.id.toRoomStyle()
        else -> uiState.activeRoomThemeId.toRoomStyle()
    }
    val performance = when (previewItem) {
        is FoodItem -> ZakiMascotPerformance.CHEER
        is OutfitItem -> ZakiMascotPerformance.BOUNCE
        else -> ZakiMascotPerformance.CALM
    }
    val caption = when (previewItem) {
        null -> stringResource(R.string.shop_try_on_hint)
        is FoodItem -> stringResource(R.string.shop_try_on_food)
        is RoomThemeItem -> stringResource(R.string.shop_try_on_room)
        is OutfitItem -> stringResource(R.string.shop_category_outfit)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.shop_try_on_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (previewItem != null) {
                    ZakiBadge(text = stringResource(itemNameRes(previewItem.id)))
                }
            }
            ZakiRoomStage(
                roomStyle = roomStyle,
                stage = stage,
                outfit = outfit,
                contentDescription = previewDescription,
                performance = performance,
                companionContentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PREVIEW_HEIGHT_DP.dp)
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TokenPacksSection(billingMode: BillingMode, isPurchasing: Boolean, onPackClick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)) {
        Text(
            text = stringResource(R.string.shop_packs_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)) {
            items(
                items = ShopCatalog.tokenPacks,
                key = { pack -> pack.id }
            ) { pack ->
                TokenPackCard(
                    pack = pack,
                    billingMode = billingMode,
                    enabled = !isPurchasing,
                    onClick = { onPackClick(pack.id) }
                )
            }
        }
    }
}

@Composable
private fun TokenPackCard(pack: TokenPack, billingMode: BillingMode, enabled: Boolean, onClick: () -> Unit) {
    val preview = billingMode == BillingMode.PREVIEW
    Surface(
        modifier = Modifier.width(PACK_CARD_WIDTH),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
        ) {
            Text(
                text = stringResource(tokenPackNameRes(pack.id)),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pluralStringResource(R.plurals.shop_pack_tokens, pack.tokens, pack.tokens),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (preview) {
                    stringResource(R.string.shop_pack_preview_price)
                } else {
                    stringResource(R.string.shop_pack_play_price)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(ZakiSpacing.xs))
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = MaterialTheme.shapes.large,
                contentPadding = PaddingValues(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = if (preview) {
                        stringResource(R.string.shop_pack_get_preview)
                    } else {
                        stringResource(R.string.shop_pack_get_play)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CategorySelector(selected: ShopSection, onSelect: (ShopSection) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
    ) {
        ShopSection.entries.forEach { section ->
            val isSelected = section == selected
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(section) }
                    ),
                shape = MaterialTheme.shapes.large,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            ) {
                Text(
                    text = stringResource(section.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.padding(horizontal = ZakiSpacing.xs, vertical = ZakiSpacing.sm)
                )
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    uiState: GameUiState,
    special: DailySpecial?,
    previewing: Boolean,
    onPreview: () -> Unit,
    onBuy: (String) -> Unit,
    onEquipOutfit: (String?) -> Unit,
    onEquipRoom: (String) -> Unit
) {
    val unlocked = uiState.stage.isAtLeast(item.unlockStage)
    val owned = uiState.owns(item.id)
    val unlockStageLabel = stringResource(stageLabelRes(item.unlockStage))
    val previewLabel = stringResource(R.string.cd_shop_preview_item, stringResource(itemNameRes(item.id)))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (previewing) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(itemNameRes(item.id)),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (special != null) {
                            Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                            ZakiBadge(
                                text = stringResource(
                                    R.string.shop_daily_special_off,
                                    special.discountPercent
                                )
                            )
                        }
                    }
                    Text(
                        text = stringResource(itemDescriptionRes(item.id)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!unlocked) {
                    Spacer(modifier = Modifier.width(ZakiSpacing.sm))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                        Text(
                            text = unlockStageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            TextButton(
                onClick = onPreview,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.large)
                    .semantics { contentDescription = previewLabel }
            ) {
                Text(
                    text = stringResource(
                        if (previewing) R.string.shop_try_on_title else R.string.shop_preview_item
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            when {
                !unlocked -> {
                    ZakiPrimaryButton(
                        text = stringResource(R.string.shop_locked_until, unlockStageLabel),
                        onClick = {},
                        enabled = false,
                        leadingIcon = Icons.Filled.Lock,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                owned -> OwnedItemActions(
                    item = item,
                    uiState = uiState,
                    onEquipOutfit = onEquipOutfit,
                    onEquipRoom = onEquipRoom
                )
                else -> PurchaseRow(
                    item = item,
                    special = special,
                    onBuy = { onBuy(item.id) }
                )
            }
        }
    }
}

@Composable
private fun OwnedItemActions(
    item: ShopItem,
    uiState: GameUiState,
    onEquipOutfit: (String?) -> Unit,
    onEquipRoom: (String) -> Unit
) {
    when (item.category) {
        ShopCategory.FOOD -> {
            Column(verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)) {
                OwnedLabel()
                Text(
                    text = stringResource(R.string.shop_food_owned_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        ShopCategory.OUTFIT -> {
            val equipped = uiState.activeOutfitId == item.id
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (equipped) {
                    EquippedLabel(modifier = Modifier.weight(1f))
                    ZakiSecondaryButton(
                        text = stringResource(R.string.shop_take_off),
                        onClick = { onEquipOutfit(null) }
                    )
                } else {
                    OwnedLabel(modifier = Modifier.weight(1f))
                    ZakiPrimaryButton(
                        text = stringResource(R.string.shop_wear),
                        onClick = { onEquipOutfit(item.id) }
                    )
                }
            }
        }
        ShopCategory.ROOM -> {
            val equipped = uiState.activeRoomThemeId == item.id
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (equipped) {
                    EquippedLabel(modifier = Modifier.weight(1f))
                } else {
                    OwnedLabel(modifier = Modifier.weight(1f))
                    ZakiPrimaryButton(
                        text = stringResource(R.string.shop_use_room),
                        onClick = { onEquipRoom(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchaseRow(item: ShopItem, special: DailySpecial?, onBuy: () -> Unit) {
    val activeSpecial = special?.takeIf { value -> value.itemId == item.id }
    val price = activeSpecial?.price ?: item.price
    val priceDescription = if (activeSpecial != null) {
        stringResource(R.string.shop_daily_price_cd, activeSpecial.price)
    } else {
        pluralStringResource(R.plurals.cd_price_tokens, price, price)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) { contentDescription = priceDescription },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.extendedColors.coin),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = MaterialTheme.extendedColors.onCoin,
                    modifier = Modifier
                        .size(18.dp)
                        .clearAndSetSemantics { }
                )
            }
            Spacer(modifier = Modifier.width(ZakiSpacing.xs))
            Column {
                Text(
                    text = price.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (activeSpecial != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.clearAndSetSemantics { }
                )
                if (activeSpecial != null) {
                    Text(
                        text = stringResource(R.string.shop_original_price, activeSpecial.originalPrice),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                }
            }
        }
        ZakiPrimaryButton(
            text = stringResource(R.string.shop_buy_button),
            onClick = onBuy
        )
    }
}

@Composable
private fun OwnedLabel(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.extendedColors.success,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(ZakiSpacing.xs))
        Text(
            text = stringResource(R.string.shop_owned),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.extendedColors.success
        )
    }
}

@Composable
private fun EquippedLabel(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.shop_equipped),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

@Composable
private fun PackConfirmDialog(pack: TokenPack, billingMode: BillingMode, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val packName = stringResource(tokenPackNameRes(pack.id))
    val body = if (billingMode == BillingMode.PREVIEW) {
        pluralStringResource(
            R.plurals.shop_pack_confirm_preview_body,
            pack.tokens,
            packName,
            pack.tokens
        )
    } else {
        pluralStringResource(
            R.plurals.shop_pack_confirm_play_body,
            pack.tokens,
            packName,
            pack.tokens
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.shop_pack_confirm_title, packName),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.shop_pack_confirm_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.shop_pack_confirm_cancel))
            }
        }
    )
}
