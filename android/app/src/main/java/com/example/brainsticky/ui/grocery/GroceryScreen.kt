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

    val groupedItems = remember(dataStore.groceryItems) {
        dataStore.groceryItems.groupBy { it.aisle }
    }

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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (lang == AppLanguage.CHINESE) "买菜与补货" else "Market & Grocery",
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
                            text = if (lang == AppLanguage.CHINESE) "清空已买" else "Clear Bought",
                            color = if (boughtCount > 0) BentoColors.GroceryMint else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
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
                                text = if (lang == AppLanguage.CHINESE) "采购进度" else "Shopping Progress",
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
                                text = if (lang == AppLanguage.CHINESE) "⭐ 常购库" else "⭐ Frequent",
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
                            if (lang == AppLanguage.CHINESE) "想买点什么呢 🍓..." else "What to buy 🍓...",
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
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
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
                            text = if (lang == AppLanguage.CHINESE) "无买菜项" else "No Grocery Items",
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
                            deleteLabel = if (lang == AppLanguage.CHINESE) "删除" else "Delete"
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
                    text = if (lang == AppLanguage.CHINESE) "清空已买物品？" else "Clear Bought Items?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (lang == AppLanguage.CHINESE)
                        "确定要清空已标记为已买的 $boughtCount 项物品吗？"
                    else
                        "Are you sure you want to clear all $boughtCount bought items?"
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
                    Text(if (lang == AppLanguage.CHINESE) "清空" else "Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { isShowingClearBoughtDialog = false }) {
                    Text(if (lang == AppLanguage.CHINESE) "取消" else "Cancel")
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
                    text = if (lang == AppLanguage.CHINESE) "确认删除此物品？" else "Delete Grocery Item?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (lang == AppLanguage.CHINESE) "确定要从买菜清单中删除「${item.name}」吗？" else "Are you sure you want to delete \"${item.name}\" from list?"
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
                    Text(if (lang == AppLanguage.CHINESE) "删除" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { groceryToDelete = null }) {
                    Text(if (lang == AppLanguage.CHINESE) "取消" else "Cancel")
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
                    if (lang == AppLanguage.CHINESE) "已将「$addedName」加入买菜清单" else "Added \"$addedName\" to list",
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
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
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(item.aisle.icon, fontSize = 18.sp)

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.name,
                    fontSize = 14.sp,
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
                    text = if (lang == AppLanguage.CHINESE) "修改物品" else "Edit Item",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.replace("\n", "") },
                    label = { Text(if (lang == AppLanguage.CHINESE) "物品名称" else "Item Name") },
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
                        text = if (lang == AppLanguage.CHINESE) "物品品类" else "Category",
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
                            text = if (lang == AppLanguage.CHINESE) "设为常购物品（存入常购库）" else "Save to Frequent Items",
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
                        Text(if (lang == AppLanguage.CHINESE) "删除此项目" else "Delete")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onDismiss) {
                            Text(if (lang == AppLanguage.CHINESE) "取消" else "Cancel")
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
                            Text(if (lang == AppLanguage.CHINESE) "保存" else "Save", color = Color.White)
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
                        text = if (lang == AppLanguage.CHINESE) "我的常购库 (${dataStore.frequentGroceryList.size})" else "Frequent Items (${dataStore.frequentGroceryList.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (dataStore.frequentGroceryList.isNotEmpty()) {
                            TextButton(
                                onClick = { dataStore.clearAllFrequentGrocery() },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(if (lang == AppLanguage.CHINESE) "清空" else "Clear", fontSize = 13.sp)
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
                                if (lang == AppLanguage.CHINESE) "新增常购物品..." else "Add frequent item...",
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
                            text = if (lang == AppLanguage.CHINESE) "常购库暂无内容\n添加常见食材，下次买菜一键加入 ✨" else "No frequent items yet\nSave recurring groceries for one-tap restock ✨",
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
                                        text = if (lang == AppLanguage.CHINESE) "+ 加入" else "+ Add",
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
