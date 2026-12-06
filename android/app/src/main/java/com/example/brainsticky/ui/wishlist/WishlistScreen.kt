package com.example.brainsticky.ui.wishlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.WishlistCurrency
import com.example.brainsticky.model.WishlistItem
import com.example.brainsticky.theme.BentoColors
import com.example.brainsticky.ui.components.SwipeToDeleteContainer

enum class WishlistTab(
    val labelZh: String,
    val labelZhHant: String,
    val labelEn: String,
    val labelJa: String,
    val labelKo: String,
    val labelEs: String,
    val labelFr: String,
    val labelDe: String
) {
    COOLING("冷静 ⏳", "冷靜 ⏳", "Cooling ⏳", "検討中 ⏳", "고민 중 ⏳", "Espera ⏳", "En pause ⏳", "Bedenkzeit ⏳"),
    BOUGHT("已买 🛍️", "已買 🛍️", "Bought 🛍️", "購入済み 🛍️", "구매함 🛍️", "Comprado 🛍️", "Acheté 🛍️", "Gekauft 🛍️"),
    PASSED("已放弃 🗑️", "已放棄 🗑️", "Passed 🗑️", "見送り 🗑️", "포기함 🗑️", "Descartado 🗑️", "Abandonné 🗑️", "Verworfen 🗑️");

    fun getLabel(lang: AppLanguage): String = lang.pick(labelZh, labelZhHant, labelEn, labelJa, labelKo, labelEs, labelFr, labelDe)
}

data class CurrencyTotal(val currency: WishlistCurrency, val total: Double)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    var selectedTab by remember { mutableStateOf(WishlistTab.COOLING) }
    var isShowingAddDialog by remember { mutableStateOf(false) }
    var editingWishlist by remember { mutableStateOf<WishlistItem?>(null) }
    var wishlistToDelete by remember { mutableStateOf<WishlistItem?>(null) }

    val activeItems = dataStore.wishlistItems.filter { !it.isPurchased && !it.isAbandoned }
    val boughtItems = dataStore.wishlistItems.filter { it.isPurchased && !it.isAbandoned }
    val passedItems = dataStore.wishlistItems.filter { it.isAbandoned }

    val displayedItems = when (selectedTab) {
        WishlistTab.COOLING -> activeItems
        WishlistTab.BOUGHT -> boughtItems
        WishlistTab.PASSED -> passedItems
    }

    val activeCurrencyTotals = remember(activeItems) {
        val groups = activeItems.groupBy { WishlistCurrency.fromSymbol(it.currency) }
        WishlistCurrency.entries.mapNotNull { curr ->
            val items = groups[curr]
            if (!items.isNullOrEmpty()) {
                val sum = items.sumOf { it.targetPrice }
                if (sum != 0.0) CurrencyTotal(curr, sum) else null
            } else null
        }.ifEmpty {
            listOf(CurrencyTotal(WishlistCurrency.CNY, 0.0))
        }
    }

    val savedCurrencyTotals = remember(passedItems) {
        val groups = passedItems.groupBy { WishlistCurrency.fromSymbol(it.currency) }
        WishlistCurrency.entries.mapNotNull { curr ->
            val items = groups[curr]
            if (!items.isNullOrEmpty()) {
                val sum = items.sumOf { it.targetPrice }
                if (sum != 0.0) CurrencyTotal(curr, sum) else null
            } else null
        }.ifEmpty {
            listOf(CurrencyTotal(WishlistCurrency.CNY, 0.0))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lang.pick("剁手", "剁手", "Wishlist", "欲しい物", "위시리스트", "Lista de deseos", "Liste d'envies", "Wunschliste"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { isShowingAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Budget Summary Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = lang.pick("剁手总额", "剁手總額", "Active Total", "合計予算", "총 위시 금액", "Total activo", "Total actif", "Gesamtwert"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            activeCurrencyTotals.forEach { (curr, sum) ->
                                Text(
                                    text = curr.format(sum),
                                    fontSize = if (activeCurrencyTotals.size > 1) 18.sp else 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BentoColors.WishlistRuby
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = lang.pick("已成功省下 🍃", "已成功省下 🍃", "Money Saved 🍃", "節約成功 🍃", "절약한 금액 🍃", "Dinero ahorrado 🍃", "Économisé 🍃", "Gespart 🍃"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            savedCurrencyTotals.forEach { (curr, sum) ->
                                Text(
                                    text = curr.format(sum),
                                    fontSize = if (savedCurrencyTotals.size > 1) 16.sp else 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoColors.GroceryMint
                                )
                            }
                        }
                    }
                }
            }

            // Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WishlistTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.getLabel(lang),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // Wishlist Items with Swipe-to-Delete and Tap-to-Edit
            if (displayedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lang.pick(
                            "暂无剁手记录 ✨\n心如止水，钱包保住啦 🧸",
                            "暫無剁手記錄 ✨\n心如止水，錢包保住啦 🧸",
                            "No items ✨\nPeaceful mind, wallet saved 🧸",
                            "アイテムはありません ✨\nお財布はしっかり守られました 🧸",
                            "기록이 없습니다 ✨\n지갑을 지켜냈어요 🧸",
                            "Sin artículos ✨\nMente tranquila, bolsillo a salvo 🧸",
                            "Aucun article ✨\nPortefeuille préservé 🧸",
                            "Keine Einträge ✨\nGeldbeutel geschont 🧸"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayedItems, key = { it.id }) { item ->
                        SwipeToDeleteContainer(
                            onDelete = { wishlistToDelete = item },
                            deleteLabel = lang.deleteLabel
                        ) {
                            WishlistCardRow(
                                item = item,
                                lang = lang,
                                onEdit = { editingWishlist = item },
                                onBuy = { dataStore.toggleWishlistPurchased(item.id) },
                                onPass = { dataStore.abandonWishlistItem(item.id) },
                                onRestore = { dataStore.restoreWishlistItem(item.id) },
                                onDelete = { wishlistToDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    wishlistToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { wishlistToDelete = null },
            title = {
                Text(
                    text = lang.pick("确认删除此项？", "確認刪除此項？", "Delete Item?", "この項目を削除しますか？", "이 항목을 삭제할까요?", "¿Eliminar artículo?", "Supprimer cet article ?", "Eintrag löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick(
                        "确定要删除「${item.title}」吗？",
                        "確定要刪除「${item.title}」嗎？",
                        "Are you sure you want to delete \"${item.title}\"?",
                        "「${item.title}」を削除しますか？",
                        "\"${item.title}\" 항목을 삭제할까요?",
                        "¿Seguro que quieres eliminar \"${item.title}\"?",
                        "Supprimer « ${item.title} » ?",
                        "\"${item.title}\" wirklich löschen?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.deleteWishlistItem(item.id)
                        wishlistToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { wishlistToDelete = null }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }

    if (isShowingAddDialog) {
        AddWishlistDialog(
            lang = lang,
            onDismiss = { isShowingAddDialog = false },
            onSave = { dataStore.addWishlistItem(it) }
        )
    }

    editingWishlist?.let { item ->
        EditWishlistDialog(
            lang = lang,
            item = item,
            onDismiss = { editingWishlist = null },
            onSave = { updated ->
                dataStore.updateWishlistItem(updated)
                editingWishlist = null
            },
            onDelete = {
                dataStore.deleteWishlistItem(item.id)
                editingWishlist = null
            }
        )
    }
}

@Composable
fun WishlistCardRow(
    item: WishlistItem,
    lang: AppLanguage,
    onEdit: () -> Unit,
    onBuy: () -> Unit,
    onPass: () -> Unit,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val currency = WishlistCurrency.fromSymbol(item.currency)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.targetPrice != 0.0) {
                        Text(
                            text = currency.format(item.targetPrice),
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = BentoColors.WishlistRuby
                        )
                    }

                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // Cool-off Progress
            if (!item.isPurchased && !item.isAbandoned) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.coolOffDaysTotal >= 9999) {
                            lang.pick("冷静 ∞", "冷靜 ∞", "Cool-off ∞", "無期限 ∞", "무제한 ∞", "Espera ∞", "Pause ∞", "Unbegrenzt ∞")
                        } else {
                            lang.pick(
                                "冷静还剩 ${item.daysRemaining} 天",
                                "冷靜還剩 ${item.daysRemaining} 天",
                                "${item.daysRemaining} days left",
                                "残り ${item.daysRemaining}日",
                                "냉각 ${item.daysRemaining}일 남음",
                                "Faltan ${item.daysRemaining} días",
                                "${item.daysRemaining} j restants",
                                "Noch ${item.daysRemaining} Tage"
                            )
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoColors.WishlistRuby
                    )

                    LinearProgressIndicator(
                        progress = { item.coolOffProgress },
                        modifier = Modifier
                            .width(100.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = BentoColors.WishlistRuby,
                        trackColor = BentoColors.WishlistRuby.copy(alpha = 0.15f)
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.isAbandoned) {
                    Button(
                        onClick = onRestore,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoColors.WishlistRuby.copy(alpha = 0.15f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = lang.pick("放回冷静 ♻️", "放回冷靜 ♻️", "Restore ♻️", "検討に戻す ♻️", "고민함으로 복구 ♻️", "Restaurar ♻️", "Restaurer ♻️", "Zurücksetzen ♻️"),
                            color = BentoColors.WishlistRuby,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                } else if (item.isPurchased) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onRestore,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = lang.pick("↩️ 放回冷静", "↩️ 放回冷靜", "↩️ Back to Cooling", "↩️ 検討に戻す", "↩️ 다시 고민하기", "↩️ Volver a espera", "↩️ Remettre en pause", "↩️ Zurück auf Liste"),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            text = lang.pick("已拥有 ✨", "已擁有 ✨", "Owned ✨", "入手済み ✨", "보유 중 ✨", "Comprado ✨", "Acquis ✨", "Im Besitz ✨"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoColors.GroceryMint
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onBuy,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoColors.WishlistRuby.copy(alpha = 0.15f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = lang.pick("买下 ✨", "買下 ✨", "Buy ✨", "買う ✨", "구매 ✨", "Comprar ✨", "Acheter ✨", "Kaufen ✨"),
                                color = BentoColors.WishlistRuby,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = onPass,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = lang.pick("放弃 🗑️", "放棄 🗑️", "Pass 🗑️", "見送る 🗑️", "포기 🗑️", "Pasar 🗑️", "Passer 🗑️", "Verwerfen 🗑️"),
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddWishlistDialog(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (WishlistItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf(WishlistCurrency.CNY) }
    var coolOffDays by remember { mutableStateOf(14) }
    var notes by remember { mutableStateOf("") }

    val coolOffOptions = listOf(
        7 to lang.pick("7天", "7天", "7 Days", "7日間", "7일", "7 días", "7 jours", "7 Tage"),
        14 to lang.pick("14天", "14天", "14 Days", "14日間", "14일", "14 días", "14 jours", "14 Tage"),
        30 to lang.pick("30天", "30天", "30 Days", "30日間", "30일", "30 días", "30 jours", "30 Tage"),
        9999 to "∞"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = lang.pick("新建剁手", "新增剁手", "New Wishlist Item", "新規アイテム", "새 위시 항목", "Nuevo deseo", "Nouvel article", "Neuer Wunsch"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(lang.pick("剁手物品名称", "剁手物品名稱", "Item Name", "アイテム名", "상품명", "Nombre del artículo", "Nom de l'article", "Artikelname")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Currency & Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WishlistCurrency.entries.forEach { curr ->
                        val isSelected = selectedCurrency == curr
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) BentoColors.WishlistRuby else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .clickable { selectedCurrency = curr }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${curr.symbol} ${curr.getName(lang)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            priceStr = if (priceStr.startsWith("-")) priceStr.drop(1) else if (priceStr.isNotEmpty()) "-$priceStr" else "-"
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (priceStr.startsWith("-")) BentoColors.WishlistRuby else BentoColors.WishlistRuby.copy(alpha = 0.15f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(
                            text = "±",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (priceStr.startsWith("-")) Color.White else BentoColors.WishlistRuby
                        )
                    }

                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text(lang.pick("预算金额 (支持负数如 -200)", "預算金額 (支援負數如 -200)", "Budget (e.g. -200)", "予算金額 (例: -200)", "예산 금액 (예: -200)", "Presupuesto (ej. -200)", "Budget (ex. -200)", "Budget (z. B. -200)")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Cool-off Days
                Text(
                    text = lang.pick("剁手冷静", "剁手冷靜", "Cool-off Period", "クールダウン期間", "냉각 기간", "Período de espera", "Délai de réflexion", "Bedenkzeit"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    coolOffOptions.forEach { (days, label) ->
                        val isSelected = coolOffDays == days
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BentoColors.WishlistRuby else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .clickable { coolOffDays = days }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(lang.pick("购买理由 / 备注 (选填)", "購買理由 / 備註 (選填)", "Reason / Notes (Optional)", "理由・メモ (任意)", "구매 이유 / 메모 (선택)", "Motivo / notas (opcional)", "Raison / notes (facultatif)", "Grund / Notizen (optional)")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(lang.cancelLabel)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    WishlistItem(
                                        title = title.trim(),
                                        targetPrice = WishlistCurrency.parsePriceInput(priceStr),
                                        currency = selectedCurrency.symbol,
                                        coolOffDaysTotal = coolOffDays,
                                        notes = notes.trim()
                                    )
                                )
                                onDismiss()
                            }
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoColors.WishlistRuby)
                    ) {
                        Text(lang.saveLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun EditWishlistDialog(
    lang: AppLanguage,
    item: WishlistItem,
    onDismiss: () -> Unit,
    onSave: (WishlistItem) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember { mutableStateOf(item.title) }
    var priceStr by remember { mutableStateOf(WishlistCurrency.formatEditablePrice(item.targetPrice)) }
    var selectedCurrency by remember { mutableStateOf(WishlistCurrency.fromSymbol(item.currency)) }
    var coolOffDays by remember { mutableStateOf(item.coolOffDaysTotal) }
    var notes by remember { mutableStateOf(item.notes) }

    val coolOffOptions = listOf(
        7 to lang.pick("7天", "7天", "7 Days", "7日間", "7일", "7 días", "7 jours", "7 Tage"),
        14 to lang.pick("14天", "14天", "14 Days", "14日間", "14일", "14 días", "14 jours", "14 Tage"),
        30 to lang.pick("30天", "30天", "30 Days", "30日間", "30일", "30 días", "30 jours", "30 Tage"),
        9999 to "∞"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = lang.pick("修改剁手", "修改剁手", "Edit Wishlist Item", "アイテム編集", "위시 항목 수정", "Editar deseo", "Modifier l'article", "Wunsch bearbeiten"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(lang.pick("剁手物品名称", "剁手物品名稱", "Item Name", "アイテム名", "상품명", "Nombre del artículo", "Nom de l'article", "Artikelname")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Currency & Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WishlistCurrency.entries.forEach { curr ->
                        val isSelected = selectedCurrency == curr
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) BentoColors.WishlistRuby else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .clickable { selectedCurrency = curr }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${curr.symbol} ${curr.getName(lang)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            priceStr = if (priceStr.startsWith("-")) priceStr.drop(1) else if (priceStr.isNotEmpty()) "-$priceStr" else "-"
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (priceStr.startsWith("-")) BentoColors.WishlistRuby else BentoColors.WishlistRuby.copy(alpha = 0.15f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(
                            text = "±",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (priceStr.startsWith("-")) Color.White else BentoColors.WishlistRuby
                        )
                    }

                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text(lang.pick("预算金额 (支持负数如 -200)", "預算金額 (支援負數如 -200)", "Budget (e.g. -200)", "予算金額 (例: -200)", "예산 금액 (예: -200)", "Presupuesto (ej. -200)", "Budget (ex. -200)", "Budget (z. B. -200)")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Cool-off Days
                Text(
                    text = lang.pick("剁手冷静", "剁手冷靜", "Cool-off Period", "クールダウン期間", "냉각 기간", "Período de espera", "Délai de réflexion", "Bedenkzeit"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    coolOffOptions.forEach { (days, label) ->
                        val isSelected = coolOffDays == days
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BentoColors.WishlistRuby else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .clickable { coolOffDays = days }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(lang.pick("购买理由 / 备注", "購買理由 / 備註", "Reason / Notes", "理由・メモ", "구매 이유 / 메모", "Motivo / notas", "Raison / notes", "Grund / Notizen")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(lang.pick("删除此记录", "刪除此記錄", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"))
                    }

                    Row {
                        TextButton(onClick = onDismiss) {
                            Text(lang.cancelLabel)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    onSave(
                                        item.copy(
                                            title = title.trim(),
                                            targetPrice = WishlistCurrency.parsePriceInput(priceStr),
                                            currency = selectedCurrency.symbol,
                                            coolOffDaysTotal = coolOffDays,
                                            notes = notes.trim()
                                        )
                                    )
                                }
                            },
                            enabled = title.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoColors.WishlistRuby)
                        ) {
                            Text(lang.saveLabel)
                        }
                    }
                }
            }
        }
    }
}
