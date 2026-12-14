package com.example.brainsticky.ui.grocery

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.GroceryAisle
import com.example.brainsticky.model.GroceryItem
import com.example.brainsticky.theme.BentoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    val context = LocalContext.current
    var newItemName by remember { mutableStateOf("") }
    var selectedAisle by remember { mutableStateOf(GroceryAisle.PRODUCE) }
    var isShowingFrequentDialog by remember { mutableStateOf(false) }
    var isAisleMenuExpanded by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<GroceryItem?>(null) }
    var groceryToDelete by remember { mutableStateOf<GroceryItem?>(null) }
    var isShowingClearBoughtDialog by remember { mutableStateOf(false) }

    val totalCount = dataStore.groceryItems.size
    val boughtCount = dataStore.groceryItems.count { it.isBought }
    val progress = if (totalCount > 0) boughtCount.toFloat() / totalCount.toFloat() else 0f

    val commitAddGrocery = {
        if (newItemName.isNotBlank()) {
            dataStore.addGroceryItem(
                GroceryItem(
                    name = newItemName.trim(),
                    aisle = selectedAisle
                )
            )
            newItemName = ""
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lang.pick("买菜与补货", "買菜與補貨", "Market & Grocery", "買い物リスト", "장보기 목록", "Mercado y compras", "Courses & marché", "Einkaufsliste"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { isShowingClearBoughtDialog = true },
                        enabled = boughtCount > 0
                    ) {
                        Text(
                            text = lang.pick("清空已买", "清空已買", "Clear Bought", "購入済みを消去", "완료 항목 비우기", "Limpiar comprados", "Effacer achetés", "Gekaufte leeren"),
                            color = if (boughtCount > 0) BentoColors.GroceryMint else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Progress Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lang.pick("采购进度", "採購進度", "Shopping Progress", "お買い物進捗", "장보기 진행률", "Progreso de compra", "Progression", "Fortschritt"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )

                            Text(
                                text = "$boughtCount / $totalCount",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = BentoColors.GroceryMint
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BentoColors.GroceryMint.copy(alpha = 0.14f))
                                .clickable { isShowingFrequentDialog = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = lang.pick("⭐ 常购库", "⭐ 常購庫", "⭐ Frequent", "⭐ 定番リスト", "⭐ 자주 사는 품목", "⭐ Frecuentes", "⭐ Favoris", "⭐ Favoriten"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.GroceryMint
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = BentoColors.GroceryMint,
                        trackColor = BentoColors.GroceryMint.copy(alpha = 0.15f)
                    )
                }
            }

            // Quick Add Row with Left Aisle Category Dropdown Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Standalone Left Category Pill
                Box {
                    Row(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BentoColors.GroceryMint.copy(alpha = 0.15f))
                            .clickable { isAisleMenuExpanded = true }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(selectedAisle.icon, fontSize = 18.sp)
                        Text(
                            text = selectedAisle.getLabel(lang),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoColors.GroceryMint
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Select Aisle",
                            tint = BentoColors.GroceryMint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = isAisleMenuExpanded,
                        onDismissRequest = { isAisleMenuExpanded = false }
                    ) {
                        GroceryAisle.entries.forEach { aisle ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(aisle.icon, fontSize = 18.sp)
                                        Text(
                                            text = aisle.getLabel(lang),
                                            fontWeight = if (selectedAisle == aisle) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedAisle == aisle) BentoColors.GroceryMint else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                },
                                onClick = {
                                    selectedAisle = aisle
                                    isAisleMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                TextField(
                    value = newItemName,
                    onValueChange = {
                        if (it.contains('\n')) {
                            val lines = it.lines().map { l -> l.trim() }.filter { l -> l.isNotEmpty() }
                            if (lines.size > 1) {
                                newItemName = ""
                                lines.forEach { line ->
                                    dataStore.addGroceryItem(GroceryItem(name = line, aisle = selectedAisle))
                                }
                            } else if (lines.isNotEmpty()) {
                                newItemName = lines.first()
                                commitAddGrocery()
                            } else {
                                newItemName = ""
                            }
                        } else {
                            newItemName = it
                        }
                    },
                    placeholder = {
                        Text(
                            lang.pick("想买点什么呢 🍓...", "想買點什麼呢 🍓...", "What to buy 🍓...", "何を買いますか 🍓...", "무엇을 살까요 🍓...", "¿Qué deseas comprar? 🍓...", "Qu'acheter 🍓...", "Was möchtest du kaufen? 🍓..."),
                            fontSize = 13.sp
                        )
                    },
                    singleLine = false,
                    minLines = 1,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { commitAddGrocery() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White.copy(alpha = 0.96f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = Color(0xFF4A3C58),
                            spotColor = Color(0xFF4A3C58)
                        )
                )

                IconButton(
                    onClick = commitAddGrocery,
                    enabled = newItemName.isNotBlank(),
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (newItemName.isNotBlank()) BentoColors.GroceryMint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add",
                        tint = Color.White
                    )
                }
            }

            // Clean Unified Grocery Items List
            if (dataStore.groceryItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🥦", fontSize = 40.sp)
                        Text(
                            text = lang.pick("无买菜项", "無買菜項", "No Grocery Items", "買い物リストは空です", "장볼 품목이 없습니다", "Sin compras pendientes", "Aucun article", "Keine Einträge"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(dataStore.groceryItems, key = { it.id }) { item ->
                        val isFrequent = dataStore.frequentGroceryList.any {
                            it.name.equals(item.name, ignoreCase = true)
                        }
                        com.example.brainsticky.ui.components.SwipeToDeleteContainer(
                            onDelete = { groceryToDelete = item },
                            cornerRadius = 14,
                            deleteLabel = lang.deleteLabel,
                            modifier = Modifier.shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = Color(0xFF4A3C58),
                                spotColor = Color(0xFF4A3C58)
                            )
                        ) {
                            GroceryItemRow(
                                item = item,
                                isFrequent = isFrequent,
                                onToggle = { dataStore.toggleGrocery(item.id) },
                                onEdit = { editingItem = item },
                                onDelete = { groceryToDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    // Clear Bought Confirmation Dialog
    if (isShowingClearBoughtDialog) {
        AlertDialog(
            onDismissRequest = { isShowingClearBoughtDialog = false },
            title = {
                Text(
                    text = lang.pick("清空已买物品？", "清空已買物品？", "Clear Bought Items?", "購入済みを削除しますか？", "구매한 항목을 비울까요?", "¿Limpiar artículos comprados?", "Effacer les articles achetés ?", "Gekaufte Artikel löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick(
                        "确定要清空已标记为已买的 $boughtCount 项物品吗？",
                        "確定要清空已標記為已買的 $boughtCount 項物品嗎？",
                        "Are you sure you want to clear all $boughtCount bought items?",
                        "購入済みの $boughtCount 件を削除しますか？",
                        "구매 완료된 ${boughtCount}개 항목을 삭제할까요?",
                        "¿Seguro que quieres borrar los $boughtCount artículos comprados?",
                        "Effacer les $boughtCount articles marqués comme achetés ?",
                        "Alle $boughtCount gekauften Artikel entfernen?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.clearBoughtGrocery()
                        isShowingClearBoughtDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.clearLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { isShowingClearBoughtDialog = false }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    groceryToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { groceryToDelete = null },
            title = {
                Text(
                    text = lang.pick("确认删除此物品？", "確認刪除此物品？", "Delete Grocery Item?", "この品目を削除しますか？", "이 품목을 삭제할까요?", "¿Eliminar artículo?", "Supprimer l'article ?", "Artikel löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick(
                        "确定要从买菜清单中删除「${item.name}」吗？",
                        "確定要從買菜清單中刪除「${item.name}」嗎？",
                        "Are you sure you want to delete \"${item.name}\" from list?",
                        "「${item.name}」をリストから削除しますか？",
                        "\"${item.name}\" 항목을 목록에서 삭제할까요?",
                        "¿Seguro que quieres eliminar \"${item.name}\" de la lista?",
                        "Supprimer « ${item.name} » de la liste ?",
                        "\"${item.name}\" von der Liste entfernen?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.deleteGroceryItem(item.id)
                        groceryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { groceryToDelete = null }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }
    // Edit Grocery Item Dialog (Synced with iOS 1.7.8: Name + 物品品类 + Frequent Toggle + Delete)
    editingItem?.let { targetItem ->
        val currentlyFrequent = dataStore.frequentGroceryList.any {
            it.name.equals(targetItem.name, ignoreCase = true)
        } || targetItem.isFrequent

        EditGroceryDialog(
            lang = lang,
            item = targetItem.copy(isFrequent = currentlyFrequent),
            onDismiss = { editingItem = null },
            onSave = { updated ->
                dataStore.updateGroceryItem(updated)
                editingItem = null
            },
            onDeleteRequest = {
                editingItem = null
                groceryToDelete = targetItem
            }
        )
    }

    // Frequent Grocery Drawer Dialog
    if (isShowingFrequentDialog) {
        FrequentGroceryDialog(
            dataStore = dataStore,
            lang = lang,
            onDismiss = { isShowingFrequentDialog = false },
            onItemAdded = { addedName ->
                Toast.makeText(
                    context,
                    lang.pick(
                        "已将「$addedName」加入买菜清单",
                        "已將「$addedName」加入買菜清單",
                        "Added \"$addedName\" to list",
                        "「$addedName」をリストに追加しました",
                        "\"$addedName\" 항목을 추가했습니다",
                        "\"$addedName\" añadido a la lista",
                        "« $addedName » ajouté à la liste",
                        "\"$addedName\" zur Liste hinzugefügt"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}

@Composable
fun GroceryItemRow(
    item: GroceryItem,
    isFrequent: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable { onEdit() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (item.isBought) BentoColors.GroceryMint else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (item.isBought) BentoColors.GroceryMint else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (item.isBought) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Bought",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Text(item.aisle.icon, fontSize = 18.sp)

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isBought) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (isFrequent) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Frequent",
                        tint = BentoColors.NoteAmber,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.size(15.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(26.dp)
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

@Composable
fun EditGroceryDialog(
    lang: AppLanguage,
    item: GroceryItem,
    onDismiss: () -> Unit,
    onSave: (GroceryItem) -> Unit,
    onDeleteRequest: () -> Unit
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var aisle by remember(item.id) { mutableStateOf(item.aisle) }
    var isFrequent by remember(item.id) { mutableStateOf(item.isFrequent) }
    var isAisleMenuExpanded by remember { mutableStateOf(false) }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = lang.pick("修改物品", "修改物品", "Edit Item", "品目を編集", "품목 수정", "Editar artículo", "Modifier l'article", "Artikel bearbeiten"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.replace("\n", "") },
                    label = { Text(lang.pick("物品名称", "物品名稱", "Item Name", "品名", "품목 이름", "Nombre del artículo", "Nom de l'article", "Artikelname")) },
                    singleLine = false,
                    minLines = 1,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )

                // 物品品类选择器 (直接显示「物品品类」，无多余当前分区提示)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .clickable { isAisleMenuExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.pick("物品品类", "物品品類", "Category", "カテゴリ", "카테고리", "Categoría", "Catégorie", "Kategorie"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = aisle.icon, fontSize = 16.sp)
                            Text(
                                text = aisle.getLabel(lang),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.GroceryMint
                            )
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = "Select Category",
                                tint = BentoColors.GroceryMint,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = isAisleMenuExpanded,
                            onDismissRequest = { isAisleMenuExpanded = false }
                        ) {
                            GroceryAisle.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(option.icon, fontSize = 17.sp)
                                            Text(
                                                text = option.getLabel(lang),
                                                fontWeight = if (aisle == option) FontWeight.Bold else FontWeight.Normal,
                                                color = if (aisle == option) BentoColors.GroceryMint else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    },
                                    onClick = {
                                        aisle = option
                                        isAisleMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 设为常购物品开关
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .clickable { isFrequent = !isFrequent }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (isFrequent) BentoColors.NoteAmber else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = lang.pick("设为常购物品（存入常购库）", "設為常購物品（存入常購庫）", "Save to Frequent Items", "定番リストに保存", "자주 사는 품목에 저장", "Guardar en frecuentes", "Enregistrer dans les favoris", "Zu Favoriten hinzufügen"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = isFrequent,
                        onCheckedChange = { isFrequent = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BentoColors.NoteAmber
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDeleteRequest,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(lang.pick("删除此项目", "刪除此項目", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onDismiss) {
                            Text(lang.cancelLabel)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val trimmed = name.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSave(
                                        item.copy(
                                            name = trimmed,
                                            aisle = aisle,
                                            isFrequent = isFrequent
                                        )
                                    )
                                }
                            },
                            enabled = name.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoColors.GroceryMint)
                        ) {
                            Text(lang.saveLabel, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FrequentGroceryDialog(
    dataStore: DataStore,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onItemAdded: (String) -> Unit
) {
    var newFreqName by remember { mutableStateOf("") }
    var newFreqAisle by remember { mutableStateOf(GroceryAisle.PRODUCE) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    val commitFrequentAdd = {
        val trimmed = newFreqName.trim()
        if (trimmed.isNotEmpty()) {
            dataStore.addFrequentGrocery(
                GroceryItem(
                    name = trimmed,
                    aisle = newFreqAisle,
                    isFrequent = true
                )
            )
            newFreqName = ""
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.pick(
                            "我的常购库 (${dataStore.frequentGroceryList.size})",
                            "我的常購庫 (${dataStore.frequentGroceryList.size})",
                            "Frequent Items (${dataStore.frequentGroceryList.size})",
                            "定番リスト (${dataStore.frequentGroceryList.size})",
                            "자주 사는 품목 (${dataStore.frequentGroceryList.size})",
                            "Frecuentes (${dataStore.frequentGroceryList.size})",
                            "Favoris (${dataStore.frequentGroceryList.size})",
                            "Favoriten (${dataStore.frequentGroceryList.size})"
                        ),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (dataStore.frequentGroceryList.isNotEmpty()) {
                            TextButton(
                                onClick = { dataStore.clearAllFrequentGrocery() },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(lang.pick("清空", "清空", "Clear", "クリア", "비우기", "Vaciar", "Vider", "Leeren"), fontSize = 13.sp)
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Quick add to frequent list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoColors.GroceryMint.copy(alpha = 0.14f))
                                .clickable { isMenuExpanded = true }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(newFreqAisle.icon, fontSize = 16.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BentoColors.GroceryMint, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = isMenuExpanded, onDismissRequest = { isMenuExpanded = false }) {
                            GroceryAisle.entries.forEach { aisle ->
                                DropdownMenuItem(
                                    text = { Text("${aisle.icon} ${aisle.getLabel(lang)}") },
                                    onClick = {
                                        newFreqAisle = aisle
                                        isMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    TextField(
                        value = newFreqName,
                        onValueChange = {
                            if (it.contains('\n')) {
                                newFreqName = it.replace("\n", "")
                                commitFrequentAdd()
                            } else {
                                newFreqName = it
                            }
                        },
                        placeholder = {
                            Text(
                                lang.pick("新增常购物品...", "新增常購物品...", "Add frequent item...", "定番品目を追加...", "자주 사는 품목 추가...", "Añadir artículo frecuente...", "Ajouter aux favoris...", "Favorit hinzufügen..."),
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { commitFrequentAdd() }),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = commitFrequentAdd,
                        enabled = newFreqName.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (newFreqName.isNotBlank()) BentoColors.GroceryMint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Frequent", tint = Color.White)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                if (dataStore.frequentGroceryList.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🛒", fontSize = 32.sp)
                        Text(
                            text = lang.pick(
                                "常购库暂无内容\n添加常见食材，下次买菜一键加入 ✨",
                                "常購庫暫無內容\n新增常見食材，下次買菜一鍵加入 ✨",
                                "No frequent items yet\nSave recurring groceries for one-tap restock ✨",
                                "定番品目はまだありません\nよく買う食材を登録してワンタップで追加 ✨",
                                "등록된 품목이 없습니다\n자주 사는 식재료를 저장해 한 번에 추가하세요 ✨",
                                "Sin artículos frecuentes\nGuarda tus básicos para añadirlos con un toque ✨",
                                "Aucun favori\nEnregistrez vos essentiels pour les ajouter en un geste ✨",
                                "Noch keine Favoriten\nSpeichere häufige Einkäufe für 1-Tipp-Nachschub ✨"
                            ),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(dataStore.frequentGroceryList, key = { it.id }) { freq ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(freq.aisle.icon, fontSize = 17.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = freq.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = freq.aisle.getLabel(lang),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BentoColors.GroceryMint.copy(alpha = 0.16f))
                                        .clickable {
                                            dataStore.addGroceryItem(
                                                GroceryItem(
                                                    name = freq.name,
                                                    aisle = freq.aisle,
                                                    isBought = false,
                                                    isFrequent = true
                                                )
                                            )
                                            onItemAdded(freq.name)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = lang.pick("+ 加入", "+ 加入", "+ Add", "+ 追加", "+ 추가", "+ Añadir", "+ Ajouter", "+ Neu"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoColors.GroceryMint
                                    )
                                }

                                IconButton(
                                    onClick = { dataStore.removeFrequentGrocery(freq.id) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remove Frequent",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
