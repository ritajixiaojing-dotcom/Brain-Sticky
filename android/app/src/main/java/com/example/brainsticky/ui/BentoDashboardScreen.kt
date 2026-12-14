package com.example.brainsticky.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.WishlistCurrency
import com.example.brainsticky.theme.BentoColors
import com.example.brainsticky.theme.CuteHollowTitle

enum class ScreenRoute {
    DASHBOARD,
    TODO,
    DROPS,
    VAULT,
    GROCERY,
    WISHLIST,
    HABITS,
    SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BentoDashboardScreen(
    dataStore: DataStore,
    onNavigate: (ScreenRoute) -> Unit
) {
    val lang = dataStore.language
    var isShowingCaptureDialog by remember { mutableStateOf(false) }
    var isShowingCloudsOverview by remember { mutableStateOf(false) }

    val totalPendingTodos = dataStore.pendingTodos.size
    val totalNotes = dataStore.stickyNotes.size
    val totalPendingGrocery = dataStore.pendingGroceryItems.size
    val totalActiveWishlist = dataStore.activeWishlistItems.size
    val pendingHabits = dataStore.activePendingHabits()
    val totalHabits = pendingHabits.size

    val totalClouds = totalPendingTodos + totalPendingGrocery + totalActiveWishlist + totalHabits

    val searchQuery = dataStore.searchText.trim()
    val isSearching = searchQuery.isNotEmpty()

    // Handle back button when searching to return to home desktop
    BackHandler(enabled = isSearching) {
        dataStore.searchText = ""
    }

    val density = LocalDensity.current
    var gridBottomRootY by remember { mutableFloatStateOf(0f) }
    var capturePillHeightPx by remember { mutableFloatStateOf(with(density) { 48.dp.toPx() }) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val fullHeightPx = with(density) { maxHeight.toPx() }
        val navBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
        val defaultBottomPx = navBottomPx + with(density) { 16.dp.toPx() }

        val pillBottomPaddingDp = remember(isSearching, gridBottomRootY, fullHeightPx, navBottomPx, capturePillHeightPx) {
            val bottomPx = if (isSearching) {
                defaultBottomPx
            } else {
                val targetTopY = fullHeightPx * 0.80f - capturePillHeightPx / 2f
                val safeTopY = if (gridBottomRootY > 0f) {
                    maxOf(targetTopY, gridBottomRootY + with(density) { 20.dp.toPx() })
                } else {
                    targetTopY
                }
                val maxTopY = (fullHeightPx - defaultBottomPx - capturePillHeightPx).coerceAtLeast(safeTopY)
                val finalTopY = safeTopY.coerceAtMost(maxTopY)
                (fullHeightPx - finalTopY - capturePillHeightPx).coerceAtLeast(defaultBottomPx)
            }
            with(density) { bottomPx.toDp() }
        }

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(10.dp)) }

            // MARK: - Header (Cute & Bouncy Typography)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                CuteHollowTitle(
                                    text = lang.pick("脑雾收集站", "腦霧收集站", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky"),
                                    fontSize = 21.sp
                                )
                                Text(
                                    text = "🫧",
                                    fontSize = 15.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFF0D4).copy(alpha = 0.92f))
                                    .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(14.dp))
                                    .clickable { isShowingCloudsOverview = true }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (totalClouds == 0) {
                                            lang.pick("✨ 脑袋放空", "✨ 腦袋放空", "✨ Mind Clear", "✨ 頭スッキリ", "✨ 마음 가벼움", "✨ Mente libre", "✨ Esprit libre", "✨ Kopf frei")
                                        } else {
                                            lang.pick("☁️ $totalClouds 朵", "☁️ $totalClouds 朵", "☁️ $totalClouds Clouds", "☁️ $totalClouds 件", "☁️ $totalClouds 개", "☁️ $totalClouds Nubes", "☁️ $totalClouds Nuages", "☁️ $totalClouds Wolken")
                                        },
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFD47B00)
                                    )
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = "Overview",
                                        tint = Color(0xFFD47B00).copy(alpha = 0.75f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = lang.pick(
                                "今天也把所有琐事交给我吧 ～ ✨",
                                "今天也把所有瑣事交給我吧 ～ ✨",
                                "Leave all the little chores to me today ✨",
                                "今日もちょっとした用事は任せてね ✨",
                                "오늘도 자잘한 일은 내게 맡겨봐요 ✨",
                                "Déjame tus pendientes de hoy ✨",
                                "Confie-moi tes petites tâches aujourd'hui ✨",
                                "Überlass mir heute deine Aufgaben ✨"
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }

                    // Prominent Top-Right Language Switcher (中文 / EN / ES) + Settings
                    var showLangMenu by remember { mutableStateOf(false) }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Surface(
                                onClick = { showLangMenu = true },
                                shape = RoundedCornerShape(19.dp),
                                color = Color.White.copy(alpha = 0.88f),
                                shadowElevation = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = lang.pick("切换语言", "切換語言", "Switch Language", "言語を切り替え", "언어 변경", "Cambiar idioma", "Changer de langue", "Sprache ändern"),
                                        tint = BentoColors.OmniElectric,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = lang.shortCode,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BentoColors.OmniElectric
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = BentoColors.OmniElectric,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showLangMenu,
                                onDismissRequest = { showLangMenu = false },
                                modifier = Modifier.heightIn(max = 380.dp)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "📱 " + lang.pick("跟随系统默认", "跟隨系統預設", "System Default", "システムデフォルト", "시스템 기본값", "Predeterminado del sistema", "Défaut du système", "Systemstandard"),
                                            fontWeight = if (dataStore.isFollowingSystemLanguage) FontWeight.Bold else FontWeight.Normal,
                                            color = if (dataStore.isFollowingSystemLanguage) BentoColors.OmniElectric else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    trailingIcon = {
                                        if (dataStore.isFollowingSystemLanguage) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = BentoColors.OmniElectric,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        dataStore.setFollowSystemLanguage()
                                        showLangMenu = false
                                    }
                                )
                                HorizontalDivider()
                                AppLanguage.entries.forEach { option ->
                                    val isSelected = !dataStore.isFollowingSystemLanguage && lang == option
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.displayName,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) BentoColors.OmniElectric else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        trailingIcon = {
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = BentoColors.OmniElectric,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            dataStore.setAppLanguage(option)
                                            showLangMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { onNavigate(ScreenRoute.SETTINGS) },
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(4.dp, CircleShape, spotColor = BentoColors.ShadowPink)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .border(1.dp, Color.White, CircleShape)
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // MARK: - Search Bar
            item {
                TextField(
                    value = dataStore.searchText,
                    onValueChange = { dataStore.searchText = it },
                    placeholder = {
                        Text(
                            lang.pick("搜索脑雾与灵感...", "搜尋腦霧與靈感...", "Search brain fog & notes...", "メモやタスクを検索...", "메모와 할 일 검색...", "Buscar notas y tareas...", "Rechercher notes et tâches...", "Notizen & Aufgaben suchen..."),
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (isSearching) {
                            IconButton(onClick = { dataStore.searchText = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.94f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.88f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = BentoColors.ShadowPink)
                        .border(1.dp, Color.White.copy(alpha = 0.95f), RoundedCornerShape(16.dp))
                )
            }

            // MARK: - Bento Grid (When not searching)
            if (!isSearching) {
                // Row 1: Todo & Drops
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoCard(
                            title = lang.pick("待办", "待辦", "Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben"),
                            badgeCount = totalPendingTodos,
                            icon = Icons.Default.Checklist,
                            themeColor = BentoColors.UrgentCoral,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(ScreenRoute.TODO) }
                        ) {
                            if (dataStore.todos.isEmpty()) {
                                Text(
                                    text = lang.pick("脑袋放空 ✨", "腦袋放空 ✨", "Mind is clear ✨", "スッキリ！ ✨", "마음이 가벼워요 ✨", "Mente despejada ✨", "Esprit libre ✨", "Alles erledigt ✨"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    dataStore.todos.filter { !it.isCompleted }.take(2).forEach { item ->
                                        Text(
                                            text = "• ${item.title}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        BentoCard(
                            title = lang.pick("日常", "日常", "Daily", "メモ", "일상", "Notas", "Notes", "Notizen"),
                            badgeCount = totalNotes,
                            icon = Icons.Default.AutoAwesome,
                            themeColor = BentoColors.NoteAmber,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(ScreenRoute.DROPS) }
                        ) {
                            val latestNote = dataStore.stickyNotes.firstOrNull()
                            if (latestNote == null) {
                                Text(
                                    text = lang.pick("写下此刻想法...", "寫下此刻想法...", "Jot down thoughts...", "今のひらめきをメモ...", "지금 떠오른 생각 기록...", "Escribe tus ideas...", "Note tes idées...", "Ideen festhalten..."),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            } else {
                                Text(
                                    text = "${latestNote.moodEmoji} ${latestNote.content}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Row 2: Vault & Market
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoCard(
                            title = lang.pick("密码", "密碼", "Vault", "金庫", "보관함", "Claves", "Coffre", "Tresor"),
                            badgeCount = dataStore.vaultItems.size,
                            icon = Icons.Default.Lock,
                            themeColor = BentoColors.VaultViolet,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(ScreenRoute.VAULT) }
                        ) {
                            val first = dataStore.vaultItems.firstOrNull()
                            if (first != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = first.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "••••••••",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BentoColors.VaultViolet
                                    )
                                    if (dataStore.vaultItems.size > 1) {
                                        val second = dataStore.vaultItems.getOrNull(1)
                                        if (second != null) {
                                            Text(
                                                text = second.title,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = lang.pick("钥匙已妥善安放 🔒", "鑰匙已妥善安放 🔒", "Passwords secured 🔒", "パスワード保護済み 🔒", "비밀번호 안전 보관 🔒", "Claves seguras 🔒", "Mots de passe sécurisés 🔒", "Passwörter sicher 🔒"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                                )
                            }
                        }

                        BentoCard(
                            title = lang.pick("买菜", "買菜", "Market", "買い物", "장보기", "Compras", "Courses", "Einkauf"),
                            badgeCount = totalPendingGrocery,
                            icon = Icons.Default.ShoppingCart,
                            themeColor = BentoColors.GroceryMint,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(ScreenRoute.GROCERY) }
                        ) {
                            if (dataStore.groceryItems.isEmpty()) {
                                Text(
                                    text = lang.pick("冰箱满满当当 🥕", "冰箱滿滿噹噹 🥕", "Fridge is full 🥕", "冷蔵庫はいっぱい 🥕", "냉장고 가득 참 🥕", "Nevera llena 🥕", "Frigo bien rempli 🥕", "Kühlschrank voll 🥕"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    dataStore.groceryItems.filter { !it.isBought }.take(2).forEach { item ->
                                        Text(
                                            text = "${item.aisle.icon} ${item.name}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Row 3: Wishlist & Habits
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                gridBottomRootY = coords.positionInRoot().y + coords.size.height
                            },
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoCard(
                            title = lang.pick("剁手", "剁手", "Wishlist", "欲しい物", "위시", "Deseos", "Envies", "Wünsche"),
                            badgeCount = totalActiveWishlist,
                            icon = Icons.Default.CardGiftcard,
                            themeColor = BentoColors.WishlistRuby,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(ScreenRoute.WISHLIST) }
                        ) {
                            val firstWish = dataStore.wishlistItems.firstOrNull { !it.isPurchased && !it.isAbandoned }
                            if (firstWish == null) {
                                Text(
                                    text = lang.pick("心如止水 🧸", "心如止水 🧸", "Peaceful mind 🧸", "物欲なし・安心 🧸", "마음의 평화 🧸", "Sin tentaciones 🧸", "Aucune tentation 🧸", "Wunschlos glücklich 🧸"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            } else {
                                Text(
                                    text = "${firstWish.title}\n${lang.pick("还剩 ${firstWish.daysRemaining} 天", "還剩 ${firstWish.daysRemaining} 天", "${firstWish.daysRemaining} days left", "あと ${firstWish.daysRemaining} 日", "${firstWish.daysRemaining}일 남음", "${firstWish.daysRemaining} días restantes", "Encore ${firstWish.daysRemaining} j", "Noch ${firstWish.daysRemaining} Tage")}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoColors.WishlistRuby,
                                    maxLines = 2
                                )
                            }
                        }

                        val habitModule = dataStore.customModules.firstOrNull()
                        val starCount = habitModule?.starCount ?: 0

                        BentoCard(
                            title = lang.pick("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten"),
                            badgeCount = totalHabits,
                            starCount = starCount,
                            icon = Icons.Default.Adjust,
                            themeColor = BentoColors.OmniElectric,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(ScreenRoute.HABITS) }
                        ) {
                            val habits = dataStore.customModules.firstOrNull()?.entries ?: emptyList()
                            if (habits.isEmpty()) {
                                Text(
                                    text = lang.pick("添加微习惯 ✨", "新增微習慣 ✨", "Add habits ✨", "習慣を追加 ✨", "습관 추가 ✨", "Añadir hábitos ✨", "Ajouter une habitude ✨", "Gewohnheiten hinzu ✨"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    habits.take(2).forEach { h ->
                                        val isDone = h.isCheckedInActive()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${h.icon} ${h.title}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = if (isDone) {
                                                    lang.pick("已打卡", "已打卡", "Done", "完了", "완료", "Hecho", "Fait", "Erledigt")
                                                } else {
                                                    lang.pick("待打卡", "待打卡", "Pending", "未完了", "대기 중", "Pendiente", "À faire", "Offen")
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDone) BentoColors.GroceryMint else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Search Results
                // Search Results (Universal Search across all 6 modules)
                item {
                    val matchedTodos = dataStore.todos.filter { it.title.contains(searchQuery, ignoreCase = true) }
                    val matchedNotes = dataStore.stickyNotes.filter { it.content.contains(searchQuery, ignoreCase = true) }
                    val matchedVault = dataStore.vaultItems.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.accountOrKey.contains(searchQuery, ignoreCase = true) ||
                        it.notes.contains(searchQuery, ignoreCase = true)
                    }
                    val matchedGrocery = dataStore.groceryItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
                    val matchedWishlist = dataStore.wishlistItems.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.notes.contains(searchQuery, ignoreCase = true)
                    }
                    val matchedHabits = dataStore.customModules.flatMap { it.entries }.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.detail.contains(searchQuery, ignoreCase = true) ||
                        it.icon.contains(searchQuery)
                    }

                    val totalMatches = matchedTodos.size + matchedNotes.size + matchedVault.size + matchedGrocery.size + matchedWishlist.size + matchedHabits.size

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = lang.pick("搜索结果", "搜尋結果", "Results", "検索結果", "검색 결과", "Resultados", "Résultats", "Ergebnisse"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BentoColors.OmniElectric.copy(alpha = 0.15f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$totalMatches",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BentoColors.OmniElectric
                                    )
                                }
                            }

                            IconButton(
                                onClick = { dataStore.searchText = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        if (totalMatches == 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.pick(
                                        "🔍 未找到与「$searchQuery」相关的脑雾记录",
                                        "🔍 找不到與「$searchQuery」相關的腦霧記錄",
                                        "🔍 No items found for \"$searchQuery\"",
                                        "🔍 「$searchQuery」の一致なし",
                                        "🔍 \"$searchQuery\" 검색 결과 없음",
                                        "🔍 Sin resultados para \"$searchQuery\"",
                                        "🔍 Aucun résultat pour « $searchQuery »",
                                        "🔍 Keine Treffer für „$searchQuery“"
                                    ),
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // Match Todos
                        matchedTodos.forEach { item ->
                            SearchResultItem(title = item.title, category = lang.pick("待办", "待辦", "Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben"), color = BentoColors.UrgentCoral) {
                                onNavigate(ScreenRoute.TODO)
                            }
                        }

                        // Match Notes
                        matchedNotes.forEach { note ->
                            SearchResultItem(title = note.content, category = lang.pick("日常", "日常", "Daily", "メモ", "일상", "Notas", "Notes", "Notizen"), color = BentoColors.NoteAmber) {
                                onNavigate(ScreenRoute.DROPS)
                            }
                        }

                        // Match Habits & Check-ins (打卡、运动、锻炼、阅读等)
                        matchedHabits.forEach { habit ->
                            val habitLabel = "${habit.icon} ${habit.title}${if (habit.detail.isNotBlank()) " · ${habit.detail}" else ""}"
                            SearchResultItem(title = habitLabel, category = lang.pick("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten"), color = BentoColors.OmniElectric) {
                                onNavigate(ScreenRoute.HABITS)
                            }
                        }

                        // Match Vault
                        matchedVault.forEach { v ->
                            SearchResultItem(title = v.title, category = lang.pick("密码", "密碼", "Vault", "金庫", "보관함", "Claves", "Coffre", "Tresor"), color = BentoColors.VaultViolet) {
                                onNavigate(ScreenRoute.VAULT)
                            }
                        }

                        // Match Grocery
                        matchedGrocery.forEach { g ->
                            SearchResultItem(title = g.name, category = lang.pick("买菜", "買菜", "Market", "買い物", "장보기", "Compras", "Courses", "Einkauf"), color = BentoColors.GroceryMint) {
                                onNavigate(ScreenRoute.GROCERY)
                            }
                        }

                        // Match Wishlist
                        matchedWishlist.forEach { w ->
                            SearchResultItem(title = w.title, category = lang.pick("剁手", "剁手", "Wishlist", "欲しい物", "위시", "Deseos", "Envies", "Wünsche"), color = BentoColors.WishlistRuby) {
                                onNavigate(ScreenRoute.WISHLIST)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(140.dp)) }
        }
    }

        Button(
            onClick = { isShowingCaptureDialog = true },
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = pillBottomPaddingDp)
                .height(48.dp)
                .onGloballyPositioned { coords ->
                    capturePillHeightPx = coords.size.height.toFloat()
                }
                .shadow(10.dp, RoundedCornerShape(26.dp), spotColor = BentoColors.WishlistRuby.copy(alpha = 0.45f))
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(BentoColors.CapturePinkStart, BentoColors.CapturePinkEnd)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.pick("✨ 收集点滴 🫧", "✨ 收集點滴 🫧", "✨ Quick Capture 🫧", "✨ クイック記録 🫧", "✨ 빠른 기록 🫧", "✨ Captura rápida 🫧", "✨ Capture rapide 🫧", "✨ Schnellerfassung 🫧"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }

    if (isShowingCaptureDialog) {
        OmniCaptureDialog(
            lang = lang,
            onDismiss = { isShowingCaptureDialog = false },
            onSave = { dataStore.addStickyNote(it) }
        )
    }

    if (isShowingCloudsOverview) {
        CloudsOverviewDialog(
            dataStore = dataStore,
            lang = lang,
            onDismiss = { isShowingCloudsOverview = false },
            onNavigate = onNavigate
        )
    }
}

@Composable
fun CloudsOverviewDialog(
    dataStore: DataStore,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit
) {
    val activeTodos = dataStore.pendingTodos
    val activeGrocery = dataStore.pendingGroceryItems
    val activeWishlist = dataStore.activeWishlistItems
    val activeHabits = dataStore.activePendingHabits()
    val totalClouds = activeTodos.size + activeGrocery.size + activeWishlist.size + activeHabits.size

    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedOffsetY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "offsetY"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .offset { IntOffset(0, animatedOffsetY.toInt()) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* absorb clicks */ }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Drag Handle & Area (Swipe down anywhere in this zone to dismiss smoothly)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (dragOffsetY > 140f) {
                                            onDismiss()
                                        } else {
                                            dragOffsetY = 0f
                                        }
                                    },
                                    onDragCancel = { dragOffsetY = 0f },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        if (dragAmount > 0 || dragOffsetY > 0) {
                                            dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                        )
                    }

                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lang.pick("☁️ 脑雾琐事全貌清单", "☁️ 腦霧瑣事總覽清單", "☁️ Records Overview", "☁️ 全体の概要", "☁️ 전체 요약", "☁️ Resumen general", "☁️ Aperçu global", "☁️ Gesamtübersicht"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (totalClouds == 0) {
                                    lang.pick(
    "当前无任何未完成事项，脑袋一身轻 ～ ✨",
    "目前沒有任何未完成事項，腦袋一身輕 ～ ✨",
    "No pending items, your mind is clear! ✨",
    "未完了の項目はなく、スッキリしています！ ✨",
    "미완료 항목이 없어 머리가 가볍습니다! ✨",
    "¡Sin pendientes, tu mente está despejada! ✨",
    "Aucun élément en attente, esprit libre ! ✨",
    "Keine offenen Punkte, Kopf frei! ✨"
)
                                } else {
                                    lang.pick(
    "当前累计 $totalClouds 项待办/记录，点击可直达：",
    "目前累計 $totalClouds 項待辦/記錄，點擊可直達：",
    "$totalClouds pending items, tap to jump:",
    "未完了 $totalClouds 件（タップで移動）：",
    "대기 중 ${totalClouds}개 (눌러서 이동):",
    "$totalClouds elementos pendientes, toca para ir:",
    "$totalClouds éléments en attente :",
    "$totalClouds offene Punkte, zum Öffnen tippen:"
)
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(20.dp))
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Todos
                        if (activeTodos.isNotEmpty()) {
                            OverviewSectionCard(
                                title = lang.pick("📋 待办事项 (${activeTodos.size})", "📋 待辦事項 (${activeTodos.size})", "📋 Todos (${activeTodos.size})", "📋 タスク (${activeTodos.size})", "📋 할 일 (${activeTodos.size})", "📋 Tareas (${activeTodos.size})", "📋 Tâches (${activeTodos.size})", "📋 Aufgaben (${activeTodos.size})"),
                                color = BentoColors.UrgentCoral,
                                items = activeTodos.map { it.title },
                                onClick = {
                                    onDismiss()
                                    onNavigate(ScreenRoute.TODO)
                                }
                            )
                        }

                        // 2. Grocery
                        if (activeGrocery.isNotEmpty()) {
                            OverviewSectionCard(
                                title = lang.pick("🥦 待买补货 (${activeGrocery.size})", "🥦 待買清單 (${activeGrocery.size})", "🥦 Market (${activeGrocery.size})", "🥦 買い物 (${activeGrocery.size})", "🥦 장보기 (${activeGrocery.size})", "🥦 Compras (${activeGrocery.size})", "🥦 Courses (${activeGrocery.size})", "🥦 Einkauf (${activeGrocery.size})"),
                                color = BentoColors.GroceryMint,
                                items = activeGrocery.map { "${it.aisle.icon} ${it.name}" },
                                onClick = {
                                    onDismiss()
                                    onNavigate(ScreenRoute.GROCERY)
                                }
                            )
                        }

                        // 3. Wishlist
                        if (activeWishlist.isNotEmpty()) {
                            OverviewSectionCard(
                                title = lang.pick("🛍️ 剁手冷静 (${activeWishlist.size})", "🛍️ 剁手冷靜 (${activeWishlist.size})", "🛍️ Wishlist (${activeWishlist.size})", "🛍️ 欲しい物 (${activeWishlist.size})", "🛍️ 위시리스트 (${activeWishlist.size})", "🛍️ Deseos (${activeWishlist.size})", "🛍️ Envies (${activeWishlist.size})", "🛍️ Wünsche (${activeWishlist.size})"),
                                color = BentoColors.WishlistRuby,
                                items = activeWishlist.map { it.title },
                                onClick = {
                                    onDismiss()
                                    onNavigate(ScreenRoute.WISHLIST)
                                }
                            )
                        }

                        // 4. Habits
                        if (activeHabits.isNotEmpty()) {
                            OverviewSectionCard(
                                title = lang.pick("🎯 今日待打卡 (${activeHabits.size})", "🎯 今日待打卡 (${activeHabits.size})", "🎯 Check-ins (${activeHabits.size})", "🎯 未達成の習慣 (${activeHabits.size})", "🎯 대기 중인 습관 (${activeHabits.size})", "🎯 Hábitos hoy (${activeHabits.size})", "🎯 Habitudes du jour (${activeHabits.size})", "🎯 Heutige Habits (${activeHabits.size})"),
                                color = BentoColors.OmniElectric,
                                items = activeHabits.map { "${it.icon} ${it.title}" },
                                onClick = {
                                    onDismiss()
                                    onNavigate(ScreenRoute.HABITS)
                                }
                            )
                        }

                        // 5. Notes / Vault Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BentoColors.NoteAmber.copy(alpha = 0.12f))
                                    .clickable {
                                        onDismiss()
                                        onNavigate(ScreenRoute.DROPS)
                                    }
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = lang.pick("✨ 日常便签", "✨ 日常便籤", "✨ Daily Notes", "✨ 日常メモ", "✨ 일상 메모", "✨ Notas diarias", "✨ Notes quotidiennes", "✨ Tagesnotizen"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = BentoColors.NoteAmber
                                    )
                                    Text(
                                        text = lang.pick("已存 ${dataStore.stickyNotes.size} 条灵感", "已存 ${dataStore.stickyNotes.size} 條靈感", "${dataStore.stickyNotes.size} notes", "${dataStore.stickyNotes.size} 件", "${dataStore.stickyNotes.size}개 메모", "${dataStore.stickyNotes.size} notas", "${dataStore.stickyNotes.size} notes", "${dataStore.stickyNotes.size} Notizen"),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BentoColors.VaultViolet.copy(alpha = 0.12f))
                                    .clickable {
                                        onDismiss()
                                        onNavigate(ScreenRoute.VAULT)
                                    }
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = lang.pick("🔐 密码钥匙盒", "🔐 密碼鑰匙盒", "🔐 Vault", "🔐 パスワード金庫", "🔐 비밀번호 보관함", "🔐 Claves", "🔐 Coffre", "🔐 Passwort-Tresor"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = BentoColors.VaultViolet
                                    )
                                    Text(
                                        text = lang.pick("已存 ${dataStore.vaultItems.size} 条凭证", "已存 ${dataStore.vaultItems.size} 條憑證", "${dataStore.vaultItems.size} items", "${dataStore.vaultItems.size} 件", "${dataStore.vaultItems.size}개 보관", "${dataStore.vaultItems.size} claves", "${dataStore.vaultItems.size} éléments", "${dataStore.vaultItems.size} Einträge"),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OverviewSectionCard(
    title: String,
    color: Color,
    items: List<String>,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = color
                )
                Text(
                    text = "👉",
                    fontSize = 12.sp
                )
            }

            items.take(4).forEach { itemText ->
                Text(
                    text = "• $itemText",
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
fun BentoCard(
    title: String,
    badgeCount: Int,
    icon: ImageVector,
    themeColor: Color,
    modifier: Modifier = Modifier,
    starCount: Int = 0,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f)),
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.96f)),
        modifier = modifier
            .height(134.dp)
            .shadow(6.dp, RoundedCornerShape(22.dp), spotColor = themeColor.copy(alpha = 0.16f))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(themeColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = themeColor, modifier = Modifier.size(15.dp))
                    }

                    CuteHollowTitle(
                        text = title,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.4.sp,
                        strokeWidth = 1.15.dp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 右上角：每满 30 天奖励 1 个金色星星勋章 ⭐
                    if (starCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF8DC))
                                .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (starCount > 3) "⭐️x$starCount" else "⭐️".repeat(minOf(starCount, 3)),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE68A00)
                            )
                        }
                    }

                    if (badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(themeColor)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$badgeCount",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
fun SearchResultItem(
    title: String,
    category: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(color.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = category,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}
