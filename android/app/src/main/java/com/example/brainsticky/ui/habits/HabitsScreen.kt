package com.example.brainsticky.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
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
import kotlinx.coroutines.launch
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.BuiltinHabitPreset
import com.example.brainsticky.model.CustomEntryItem
import com.example.brainsticky.theme.BentoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    val habitModule = dataStore.customModules.firstOrNull()
    var isShowingAddDialog by remember { mutableStateOf(false) }
    var isShowingClearConfirmDialog by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<CustomEntryItem?>(null) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lang.pick("习惯打卡", "習慣打卡", "Habit Tracker", "習慣トラッカー", "습관 체크인", "Hábitos", "Habitudes", "Gewohnheiten"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val starCount = habitModule?.starCount ?: 0
                    if (starCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF8DC))
                                .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (starCount > 3) "⭐️x$starCount" else "⭐️".repeat(minOf(starCount, 3)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE68A00)
                            )
                        }
                    }
                    IconButton(onClick = { isShowingAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                    IconButton(onClick = { isShowingClearConfirmDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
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
            val totalCheckInDays = habitModule?.totalCheckInDays ?: 0
            val starCount = habitModule?.starCount ?: 0
            val completedCount = habitModule?.entries?.count { it.isCheckedInActive() } ?: 0
            val totalEntries = habitModule?.entries?.size ?: 0
            val habitCtx = androidx.compose.ui.platform.LocalContext.current
            var reminderEnabled by remember { mutableStateOf(com.example.brainsticky.notifications.TodoReminderManager.isHabitReminderEnabled(habitCtx)) }
            var reminderTime by remember { mutableStateOf(com.example.brainsticky.notifications.TodoReminderManager.getHabitReminderTime(habitCtx)) }
            var showHourMinPicker by remember { mutableStateOf(false) }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (reminderEnabled) "✨" else "💤", fontSize = 15.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.pick("打卡临期提醒", "打卡臨期提醒", "Daily Reminder", "毎日のリマインダー", "매일 체크인 알림", "Recordatorio diario", "Rappel quotidien", "Tägliche Erinnerung"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = lang.pick("每日提醒未完成打卡", "每日提醒未完成打卡", "Alerts when habits are unchecked", "未完了の習慣を通知", "미완료 습관이 있을 때 알림", "Avisa si quedan hábitos pendientes", "Alerte si des habitudes restent", "Erinnert bei offenen Gewohnheiten"),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                    }
                    if (reminderEnabled) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                .clickable { showHourMinPicker = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = String.format(java.util.Locale.US, "%02d:%02d", reminderTime.first, reminderTime.second),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.OmniElectric
                            )
                        }
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { checked ->
                            reminderEnabled = checked
                            com.example.brainsticky.notifications.TodoReminderManager.saveHabitReminderSettings(
                                habitCtx,
                                checked,
                                reminderTime.first,
                                reminderTime.second
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BentoColors.OmniElectric
                        )
                    )
                }
            }

            if (showHourMinPicker) {
                var pickedHour by remember(showHourMinPicker) { mutableIntStateOf(reminderTime.first) }
                var pickedMin by remember(showHourMinPicker) { mutableIntStateOf(reminderTime.second) }
                val hourCycles = 100
                val minCycles = 100
                val hourListState = androidx.compose.foundation.lazy.rememberLazyListState(
                    initialFirstVisibleItemIndex = 24 * (hourCycles / 2) + (pickedHour - 1)
                )
                val minListState = androidx.compose.foundation.lazy.rememberLazyListState(
                    initialFirstVisibleItemIndex = 60 * (minCycles / 2) + (pickedMin - 1)
                )
                val pickerScope = rememberCoroutineScope()
                Dialog(onDismissRequest = { showHourMinPicker = false }) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = lang.pick("打卡临期提醒", "打卡臨期提醒", "Daily Reminder", "毎日のリマインダー", "매일 체크인 알림", "Recordatorio diario", "Rappel quotidien", "Tägliche Erinnerung"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = String.format(java.util.Locale.US, "%02d:%02d", pickedHour, pickedMin),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BentoColors.OmniElectric
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = lang.pick("时", "時", "Hour", "時", "시", "Hora", "Heure", "Std"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                            .clickable {
                                                pickedHour = (pickedHour + 23) % 24
                                                pickerScope.launch {
                                                    hourListState.animateScrollToItem(
                                                        (hourListState.firstVisibleItemIndex - 1).coerceAtLeast(0)
                                                    )
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("▲", fontSize = 12.sp, color = BentoColors.OmniElectric, fontWeight = FontWeight.Bold)
                                    }
                                    LazyColumn(
                                        state = hourListState,
                                        modifier = Modifier
                                            .height(140.dp)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(BentoColors.OmniElectric.copy(alpha = 0.06f)),
                                        contentPadding = PaddingValues(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        items(24 * hourCycles) { idx ->
                                            val h = idx % 24
                                            val selected = h == pickedHour
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (selected) BentoColors.OmniElectric else Color.Transparent)
                                                    .clickable { pickedHour = h }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = String.format(java.util.Locale.US, "%02d", h),
                                                    fontSize = if (selected) 16.sp else 14.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                            .clickable {
                                                pickedHour = (pickedHour + 1) % 24
                                                pickerScope.launch {
                                                    hourListState.animateScrollToItem(
                                                        (hourListState.firstVisibleItemIndex + 1).coerceAtMost(24 * hourCycles - 1)
                                                    )
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("▼", fontSize = 12.sp, color = BentoColors.OmniElectric, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(":", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BentoColors.OmniElectric)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = lang.pick("分", "分", "Min", "分", "분", "Min", "Min", "Min"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                            .clickable {
                                                pickedMin = (pickedMin + 59) % 60
                                                pickerScope.launch {
                                                    minListState.animateScrollToItem(
                                                        (minListState.firstVisibleItemIndex - 1).coerceAtLeast(0)
                                                    )
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("▲", fontSize = 12.sp, color = BentoColors.OmniElectric, fontWeight = FontWeight.Bold)
                                    }
                                    LazyColumn(
                                        state = minListState,
                                        modifier = Modifier
                                            .height(140.dp)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(BentoColors.OmniElectric.copy(alpha = 0.06f)),
                                        contentPadding = PaddingValues(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        items(60 * minCycles) { idx ->
                                            val m = idx % 60
                                            val selected = m == pickedMin
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (selected) BentoColors.OmniElectric else Color.Transparent)
                                                    .clickable { pickedMin = m }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = String.format(java.util.Locale.US, "%02d", m),
                                                    fontSize = if (selected) 16.sp else 14.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                            .clickable {
                                                pickedMin = (pickedMin + 1) % 60
                                                pickerScope.launch {
                                                    minListState.animateScrollToItem(
                                                        (minListState.firstVisibleItemIndex + 1).coerceAtMost(60 * minCycles - 1)
                                                    )
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("▼", fontSize = 12.sp, color = BentoColors.OmniElectric, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TextButton(
                                    onClick = { showHourMinPicker = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(lang.pick("取消", "取消", "Cancel", "キャンセル", "취소", "Cancelar", "Annuler", "Abbrechen"))
                                }
                                Button(
                                    onClick = {
                                        reminderTime = pickedHour to pickedMin
                                        com.example.brainsticky.notifications.TodoReminderManager.saveHabitReminderSettings(
                                            habitCtx,
                                            true,
                                            pickedHour,
                                            pickedMin
                                        )
                                        showHourMinPicker = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoColors.OmniElectric),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(lang.pick("确定", "確定", "OK", "OK", "확인", "Aceptar", "OK", "OK"), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (habitModule != null && habitModule.entries.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🎯", fontSize = 15.sp)
                            Text(
                                text = lang.pick(
                                    "今日打卡：$completedCount / $totalEntries 已完成",
                                    "今日打卡：$completedCount / $totalEntries 已完成",
                                    "Today: $completedCount / $totalEntries Done",
                                    "今日：$completedCount / $totalEntries 完了",
                                    "오늘: $completedCount / $totalEntries 완료",
                                    "Hoy: $completedCount / $totalEntries completados",
                                    "Aujourd'hui : $completedCount / $totalEntries faits",
                                    "Heute: $completedCount / $totalEntries erledigt"
                                ),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (starCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFFF8DC))
                                        .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (starCount > 3) "⭐️x$starCount" else "⭐️".repeat(minOf(starCount, 3)),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE68A00)
                                    )
                                }
                            }

                            if (totalCheckInDays > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = lang.pick("累计 $totalCheckInDays 天", "累計 $totalCheckInDays 天", "${totalCheckInDays}d", "合計 ${totalCheckInDays}日", "누적 ${totalCheckInDays}일", "${totalCheckInDays} d", "${totalCheckInDays} j", "${totalCheckInDays} T."),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoColors.OmniElectric
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (habitModule == null || habitModule.entries.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🎯", fontSize = 40.sp)
                        Text(
                            text = lang.pick(
                                "点击右上角添加习惯\n如 🏃 跑步 · 💧 喝水 ✨",
                                "點擊右上角新增習慣\n如 🏃 跑步 · 💧 喝水 ✨",
                                "Tap + to add habits\ne.g. 🏃 Run · 💧 Water ✨",
                                "右上の + から習慣を追加\n例: 🏃 朝ラン · 💧 水分 ✨",
                                "오른쪽 위 + 로 습관을 추가하세요\n예: 🏃 러닝 · 💧 물 마시기 ✨",
                                "Toca + para añadir hábitos\nej. 🏃 Correr · 💧 Agua ✨",
                                "Appuyez sur + pour ajouter une habitude\nex. 🏃 Course · 💧 Eau ✨",
                                "Tippe auf +, um Gewohnheiten anzulegen\nz. B. 🏃 Laufen · 💧 Wasser ✨"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                val context = androidx.compose.ui.platform.LocalContext.current
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(habitModule.entries, key = { it.id }) { entry ->
                        com.example.brainsticky.ui.components.SwipeToDeleteContainer(
                            onDelete = { habitToDelete = entry },
                            deleteLabel = lang.deleteLabel
                        ) {
                            HabitItemCard(
                                entry = entry,
                                lang = lang,
                                onIncrement = {
                                    val checked = dataStore.incrementHabitEntry(habitModule.id, entry.id)
                                    if (!checked) {
                                        android.widget.Toast.makeText(
                                            context,
                                            lang.pick(
                                                "「${entry.icon} ${entry.title}」今日已打卡，不可重复打卡 ✨",
                                                "「${entry.icon} ${entry.title}」今日已打卡，不可重複打卡 ✨",
                                                "\"${entry.title}\" has already been checked in today!",
                                                "「${entry.title}」は本日チェックイン済みです ✨",
                                                "\"${entry.title}\" 항목은 오늘 이미 완료했습니다 ✨",
                                                "\"${entry.title}\" ya fue completado hoy ✨",
                                                "« ${entry.title} » est déjà validé aujourd'hui ✨",
                                                "\"${entry.title}\" wurde heute bereits abgehakt ✨"
                                            ),
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        android.widget.Toast.makeText(
                                            context,
                                            lang.pick(
                                                "${entry.icon}【${entry.title}】今日已打卡！✨",
                                                "${entry.icon}【${entry.title}】今日已打卡！✨",
                                                "✓ Checked in for ${entry.title}!",
                                                "✓ ${entry.title} を記録しました！",
                                                "✓ ${entry.title} 체크인 완료!",
                                                "✓ ¡Completado: ${entry.title}!",
                                                "✓ Validé : ${entry.title} !",
                                                "✓ Abgehakt: ${entry.title}!"
                                            ),
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onDelete = { habitToDelete = entry }
                            )
                        }
                    }
                }
            }
        }
    }

    // Clear All Habits Dialog
    if (isShowingClearConfirmDialog && habitModule != null) {
        AlertDialog(
            onDismissRequest = { isShowingClearConfirmDialog = false },
            title = {
                Text(
                    text = lang.pick("清空打卡列表？", "清空打卡列表？", "Clear All Habits?", "習慣をすべて削除しますか？", "모든 습관을 삭제할까요?", "¿Vaciar todos los hábitos?", "Tout effacer ?", "Alle Gewohnheiten löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick(
                        "将删除打卡列表中的所有项目，此操作不可撤销。",
                        "將刪除打卡列表中的所有項目，此操作無法復原。",
                        "This will delete all items in the habit list.",
                        "リスト内のすべての習慣が削除されます。",
                        "목록의 모든 습관 항목이 삭제됩니다.",
                        "Se eliminarán todos los hábitos de la lista. Esta acción no se puede deshacer.",
                        "Toutes les habitudes de la liste seront supprimées.",
                        "Alle Gewohnheiten werden unwiderruflich gelöscht."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.clearAllHabitEntries(habitModule.id)
                        isShowingClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.clearAllLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { isShowingClearConfirmDialog = false }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }

    // Delete Single Habit Confirmation Dialog
    habitToDelete?.let { entry ->
        if (habitModule != null) {
            AlertDialog(
                onDismissRequest = { habitToDelete = null },
                title = {
                    Text(
                        text = lang.pick("确认删除此打卡项？", "確認刪除此打卡項？", "Delete Habit?", "この習慣を削除しますか？", "이 습관을 삭제할까요?", "¿Eliminar hábito?", "Supprimer cette habitude ?", "Gewohnheit löschen?"),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = lang.pick(
                            "确定要删除「${entry.icon} ${entry.title}」吗？",
                            "確定要刪除「${entry.icon} ${entry.title}」嗎？",
                            "Are you sure you want to delete \"${entry.title}\"?",
                            "「${entry.title}」を削除しますか？",
                            "\"${entry.title}\" 항목을 삭제할까요?",
                            "¿Seguro que quieres eliminar \"${entry.title}\"?",
                            "Supprimer « ${entry.title} » ?",
                            "\"${entry.title}\" wirklich löschen?"
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            dataStore.deleteHabitEntry(habitModule.id, entry.id)
                            habitToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(lang.deleteLabel)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { habitToDelete = null }) {
                        Text(lang.cancelLabel)
                    }
                }
            )
        }
    }

    if (isShowingAddDialog && habitModule != null) {
        AddHabitDialog(
            lang = lang,
            existingEntries = habitModule.entries,
            onDismiss = { isShowingAddDialog = false },
            onSave = { dataStore.addHabitEntry(habitModule.id, it) }
        )
    }
}

@Composable
fun HabitItemCard(
    entry: CustomEntryItem,
    lang: AppLanguage,
    onIncrement: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = entry.icon, fontSize = 28.sp)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = entry.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (entry.detail.isNotBlank()) {
                    Text(
                        text = entry.detail,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (entry.count > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BentoColors.GroceryMint.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = lang.pick("今日 ${entry.count} 次", "今日 ${entry.count} 次", "${entry.count} today", "今日 ${entry.count}回", "오늘 ${entry.count}회", "${entry.count} hoy", "${entry.count} auj.", "${entry.count} heute"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.GroceryMint
                            )
                        }
                    }

                    if (entry.streakDays > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BentoColors.OmniElectric.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = lang.pick("🔥 连续 ${entry.streakDays} 天", "🔥 連續 ${entry.streakDays} 天", "🔥 ${entry.streakDays}d", "🔥 連続 ${entry.streakDays}日", "🔥 연속 ${entry.streakDays}일", "🔥 ${entry.streakDays} d", "🔥 ${entry.streakDays} j", "🔥 ${entry.streakDays} T."),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.OmniElectric
                            )
                        }
                    }
                }
            }

            val isCheckedInToday = entry.isCheckedInActive()

            // Big Check-in +1 Button
            Button(
                onClick = onIncrement,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCheckedInToday) BentoColors.GroceryMint else BentoColors.OmniElectric
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCheckedInToday) {
                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(15.dp))
                        Text(
                            text = lang.pick("今日已打卡", "今日已打卡", "Done Today", "本日完了", "오늘 완료", "Hecho hoy", "Fait auj.", "Heute erledigt"),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(15.dp))
                        Text(
                            text = lang.pick("打卡 +1", "打卡 +1", "Check-in +1", "記録 +1", "체크인 +1", "Marcar +1", "Valider +1", "Abhaken +1"),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddHabitDialog(
    lang: AppLanguage,
    existingEntries: List<CustomEntryItem> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (CustomEntryItem) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var icon by remember { mutableStateOf("⭐️") }
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }

    val commitSave = {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isNotBlank()) {
            val isDuplicate = existingEntries.any { it.title.trim().equals(trimmedTitle, ignoreCase = true) }
            if (isDuplicate) {
                android.widget.Toast.makeText(
                    context,
                    lang.pick(
                        "「$trimmedTitle」已在打卡列表中，无需重复添加 ✨",
                        "「$trimmedTitle」已在打卡列表中，無需重複新增 ✨",
                        "\"$trimmedTitle\" is already in your habits list! ✨",
                        "「$trimmedTitle」はすでにリストにあります ✨",
                        "\"$trimmedTitle\" 항목은 이미 목록에 있습니다 ✨",
                        "\"$trimmedTitle\" ya está en tu lista de hábitos ✨",
                        "« $trimmedTitle » est déjà dans vos habitudes ✨",
                        "\"$trimmedTitle\" ist bereits in deiner Liste ✨"
                    ),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            } else {
                onSave(
                    CustomEntryItem(
                        icon = icon.ifBlank { "⭐️" },
                        title = trimmedTitle,
                        detail = detail.trim()
                    )
                )
                onDismiss()
            }
        }
    }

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
                    text = lang.pick("添加习惯打卡", "新增習慣打卡", "New Habit", "新しい習慣", "새 습관", "Nuevo hábito", "Nouvelle habitude", "Neue Gewohnheit"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                // Presets
                Text(
                    text = lang.pick("快速选择预设", "快速選擇預設", "Quick Presets", "プリセットから選択", "빠른 추천 습관", "Preajustes rápidos", "Modèles rapides", "Schnellvorlagen"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(BuiltinHabitPreset.ALL.filter { it.titleZh != "自定义" && it.titleZh != "其他" }) { preset ->
                        val presetTitle = preset.getTitle(lang)
                        val alreadyAdded = existingEntries.any {
                            it.title.trim().equals(presetTitle.trim(), ignoreCase = true) ||
                            it.title.trim() == preset.titleZh
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (alreadyAdded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable {
                                    if (alreadyAdded) {
                                        android.widget.Toast.makeText(
                                            context,
                                            lang.pick(
                                                "「$presetTitle」已在打卡列表中，无需重复添加 ✨",
                                                "「$presetTitle」已在打卡列表中，無需重複新增 ✨",
                                                "\"$presetTitle\" already exists in your habits!",
                                                "「$presetTitle」はすでに登録されています",
                                                "\"$presetTitle\" 항목이 이미 존재합니다",
                                                "\"$presetTitle\" ya existe en tus hábitos",
                                                "« $presetTitle » existe déjà dans vos habitudes",
                                                "\"$presetTitle\" existiert bereits"
                                            ),
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        icon = preset.icon
                                        title = presetTitle
                                        detail = preset.getDetail(lang)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (alreadyAdded) "${preset.icon} $presetTitle ✓" else "${preset.icon} $presetTitle",
                                fontSize = 12.sp,
                                fontWeight = if (alreadyAdded) FontWeight.Normal else FontWeight.Bold,
                                color = if (alreadyAdded) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 自定义 另起一行 (避免用户需要左滑太久寻找)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isCustom = title.isBlank()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isCustom) BentoColors.OmniElectric.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCustom) BentoColors.OmniElectric else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                icon = "✨"
                                title = ""
                                detail = ""
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("✨", fontSize = 13.sp)
                            Text(
                                text = lang.pick("+ 自定义习惯", "+ 自訂習慣", "+ Custom Habit", "+ カスタム習慣", "+ 직접 입력", "+ Hábito personalizado", "+ Personnaliser", "+ Eigene Gewohnheit"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCustom) BentoColors.OmniElectric else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Emoji Picker Row
                val quickEmojis = listOf("⭐️", "🎯", "🏃", "💧", "🌙", "📖", "🧘", "🦉", "🍳", "🐱", "👶", "🧹", "🧘‍♀️", "☕️", "🎸", "🎹", "🏋️", "💊", "🎨", "🌿", "💡", "🚴")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickEmojis) { em ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (icon == em) BentoColors.OmniElectric.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .clickable { icon = em },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = em, fontSize = 18.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = icon,
                        onValueChange = { icon = it },
                        label = { Text("Emoji") },
                        singleLine = true,
                        modifier = Modifier.width(72.dp)
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(lang.pick("习惯名称", "習慣名稱", "Habit Title", "習慣名", "습관 이름", "Nombre del hábito", "Nom de l'habitude", "Name der Gewohnheit")) },
                        placeholder = { Text(lang.pick("如：多邻国 / 练琴 / 随心写", "如：多鄰國 / 練琴 / 隨手寫", "e.g. Duolingo / Practice Piano", "例: Duolingo / ピアノ練習", "예: 듀오링고 / 피아노 연습", "ej. Duolingo / Practicar piano", "ex. Duolingo / Piano", "z. B. Duolingo / Klavier üben")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text(lang.pick("目标说明 (选填)", "目標說明 (選填)", "Target Description (Optional)", "目標メモ (任意)", "목표 설명 (선택)", "Descripción / meta (opcional)", "Objectif (facultatif)", "Zielbeschreibung (optional)")) },
                    placeholder = { Text(lang.pick("如：每天20分钟、读10页...", "如：每天20分鐘、讀10頁...", "e.g. 20 mins a day, 10 pages...", "例: 毎日20分、10ページ読書...", "예: 하루 20분, 10페이지 읽기...", "ej. 20 min al día, leer 10 páginas...", "ex. 20 min/jour, 10 pages...", "z. B. 20 Min./Tag, 10 Seiten...")) },
                    singleLine = true,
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
                        onClick = commitSave,
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoColors.OmniElectric)
                    ) {
                        Text(lang.saveLabel)
                    }
                }
            }
        }
    }
}
