package com.example.brainsticky.ui.todo

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.TodoItem
import com.example.brainsticky.model.TodoPriority
import com.example.brainsticky.theme.BentoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    var newTodoTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TodoPriority.NORMAL) }
    var selectedMinutes by remember { mutableStateOf<Int?>(15) }
    var todoToDelete by remember { mutableStateOf<TodoItem?>(null) }
    var todoToEdit by remember { mutableStateOf<TodoItem?>(null) }

    val hideKeyboard = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            hideKeyboard()
        }
    }

    val commitAddTodo = {
        if (newTodoTitle.isNotBlank()) {
            dataStore.addTodo(
                TodoItem(
                    title = newTodoTitle.trim(),
                    priority = selectedPriority,
                    reminderMinutes = selectedMinutes
                )
            )
            newTodoTitle = ""
            hideKeyboard()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures(onTap = { hideKeyboard() })
                },
                title = {
                    Text(
                        lang.pick("待办清单", "待辦清單", "Todo List", "タスクリスト", "할 일 목록", "Lista de tareas", "Liste de tâches", "Aufgabenliste"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { hideKeyboard() })
                }
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Add Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextField(
                        value = newTodoTitle,
                        onValueChange = {
                            if (it.contains('\n')) {
                                val lines = it.lines().map { l -> l.trim() }.filter { l -> l.isNotEmpty() }
                                if (lines.size > 1) {
                                    newTodoTitle = ""
                                    lines.forEach { line ->
                                        dataStore.addTodo(
                                            TodoItem(
                                                title = line,
                                                priority = selectedPriority,
                                                reminderMinutes = selectedMinutes
                                            )
                                        )
                                    }
                                } else if (lines.isNotEmpty()) {
                                    newTodoTitle = lines.first()
                                    commitAddTodo()
                                } else {
                                    newTodoTitle = ""
                                }
                            } else {
                                newTodoTitle = it
                            }
                        },
                        placeholder = {
                            Text(
                                lang.pick("输入待办事项 (支持换行与回车添加)...", "輸入待辦事項 (支援換行與 Enter 新增)...", "Add a new todo...", "新しいタスクを入力...", "새 할 일을 입력하세요...", "Añadir nueva tarea...", "Ajouter une tâche...", "Neue Aufgabe hinzufügen..."),
                                fontSize = 14.sp
                            )
                        },
                        singleLine = false,
                        minLines = 1,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { commitAddTodo() }),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Priority Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TodoPriority.entries.forEach { p ->
                            val isSelected = selectedPriority == p
                            val pColor = BentoColors.colorForHex(p.hexColor)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) pColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { selectedPriority = p }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p.getLabel(lang),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Time / Reminder Selector Row
                    Text(
                        text = lang.pick("⏰ 提醒时间", "⏰ 提醒時間", "⏰ Reminder Time", "⏰ リマインダー", "⏰ 알림 시간", "⏰ Recordatorio", "⏰ Rappel", "⏰ Erinnerung"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    val timeOptions = listOf(
                        Pair(null, lang.pick("无提醒", "無提醒", "None", "なし", "없음", "Sin aviso", "Aucun", "Keine")),
                        Pair(5, lang.pick("5 分钟", "5 分鐘", "5m", "5分", "5분", "5 min", "5 min", "5 Min.")),
                        Pair(15, lang.pick("15 分钟", "15 分鐘", "15m", "15分", "15분", "15 min", "15 min", "15 Min.")),
                        Pair(30, lang.pick("30 分钟", "30 分鐘", "30m", "30分", "30분", "30 min", "30 min", "30 Min.")),
                        Pair(60, lang.pick("1 小时", "1 小時", "1h", "1時間", "1시간", "1 h", "1 h", "1 Std.")),
                        Pair(120, lang.pick("2 小时", "2 小時", "2h", "2時間", "2시간", "2 h", "2 h", "2 Std.")),
                        Pair(480, lang.pick("今晚", "今晚", "Tonight", "今夜", "오늘 밤", "Esta noche", "Ce soir", "Heute Abend")),
                        Pair(1440, lang.pick("明天", "明天", "Tomorrow", "明日", "내일", "Mañana", "Demain", "Morgen"))
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(timeOptions) { (mins, label) ->
                            val isSelected = selectedMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) BentoColors.UrgentCoral.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = if (isSelected) BentoColors.UrgentCoral else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedMinutes = mins }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) BentoColors.UrgentCoral else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Add Button
                    Button(
                        onClick = commitAddTodo,
                        enabled = newTodoTitle.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoColors.UrgentCoral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lang.pick("添加待办", "新增待辦", "Add Todo", "タスク追加", "할 일 추가", "Añadir tarea", "Ajouter", "Hinzufügen"),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // List of Todos
            if (dataStore.todos.isEmpty()) {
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
                        Text(text = "✨", fontSize = 36.sp)
                        Text(
                            text = lang.pick("脑袋放空，今天超棒 ✨", "腦袋放空，今天超棒 ✨", "Mind is clear, having a great day ✨", "タスク完了、素晴らしい一日を ✨", "모든 일 완료! 멋진 하루예요 ✨", "¡Sin tareas pendientes hoy! ✨", "Esprit libre, aucune tâche en attente ✨", "Kopf frei, alles erledigt ✨"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { hideKeyboard() })
                        },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(dataStore.todos, key = { it.id }) { item ->
                        com.example.brainsticky.ui.components.SwipeToDeleteContainer(
                            onDelete = { todoToDelete = item },
                            deleteLabel = lang.deleteLabel
                        ) {
                            TodoCardRow(
                                item = item,
                                lang = lang,
                                onToggle = { dataStore.toggleTodo(item.id) },
                                onEdit = { todoToEdit = item },
                                onDelegate = {
                                    com.example.brainsticky.util.ShareHelper.shareText(
                                        context = context,
                                        text = "⚡【请你帮我办件事】\n${item.title}\n\n拜托啦！谢谢你～\n— 来自 脑雾收集站 (Brain Sticky)",
                                        title = lang.pick("⚡ 分享给朋友帮办", "⚡ 分享給朋友代辦", "Share Todo", "タスクを共有", "할 일 공유", "Compartir tarea", "Partager la tâche", "Aufgabe teilen")
                                    )
                                },
                                onDelete = { todoToDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit Todo Dialog
    todoToEdit?.let { item ->
        var editTitle by remember(item) { mutableStateOf(item.title) }
        var editPriority by remember(item) { mutableStateOf(item.priority) }
        var editMinutes by remember(item) { mutableStateOf(item.reminderMinutes) }

        AlertDialog(
            onDismissRequest = { todoToEdit = null },
            title = {
                Text(
                    text = lang.pick("修改待办", "修改待辦", "Edit Todo", "タスクを編集", "할 일 수정", "Editar tarea", "Modifier la tâche", "Aufgabe bearbeiten"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextField(
                        value = editTitle,
                        onValueChange = { editTitle = it.replace("\n", " ") },
                        placeholder = { Text(lang.pick("待办内容...", "待辦內容...", "Todo text...", "タスク内容...", "할 일 내용...", "Texto de la tarea...", "Texte de la tâche...", "Aufgabentext...")) },
                        singleLine = false,
                        minLines = 1,
                        maxLines = 4,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = lang.pick("优先级", "優先順序", "Priority", "優先度", "우선순위", "Prioridad", "Priorité", "Priorität"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TodoPriority.entries.forEach { p ->
                            val isSelected = editPriority == p
                            val pColor = BentoColors.colorForHex(p.hexColor)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) pColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { editPriority = p }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p.getLabel(lang),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Text(
                        text = lang.pick("⏰ 提醒时间", "⏰ 提醒時間", "⏰ Reminder", "⏰ 通知", "⏰ 알림", "⏰ Recordatorio", "⏰ Rappel", "⏰ Erinnerung"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    val timeOptions = listOf(
                        Pair(null, lang.pick("无提醒", "無提醒", "None", "なし", "없음", "Sin aviso", "Aucun", "Keine")),
                        Pair(5, lang.pick("5分", "5分", "5m", "5分", "5분", "5m", "5m", "5m")),
                        Pair(15, lang.pick("15分", "15分", "15m", "15分", "15분", "15m", "15m", "15m")),
                        Pair(30, lang.pick("30分", "30分", "30m", "30分", "30분", "30m", "30m", "30m")),
                        Pair(60, lang.pick("1小时", "1小時", "1h", "1時間", "1시간", "1h", "1h", "1h")),
                        Pair(120, lang.pick("2小时", "2小時", "2h", "2時間", "2시간", "2h", "2h", "2h")),
                        Pair(480, lang.pick("今晚", "今晚", "Tonight", "今夜", "오늘 밤", "Noche", "Ce soir", "Heute Abend")),
                        Pair(1440, lang.pick("明天", "明天", "Tomorrow", "明日", "내일", "Mañana", "Demain", "Morgen"))
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(timeOptions) { (mins, label) ->
                            val isSelected = editMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) BentoColors.UrgentCoral.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) BentoColors.UrgentCoral else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { editMinutes = mins }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) BentoColors.UrgentCoral else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitle.isNotBlank()) {
                            dataStore.updateTodo(
                                item.copy(
                                    title = editTitle.trim(),
                                    priority = editPriority,
                                    reminderMinutes = editMinutes
                                )
                            )
                        }
                        todoToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoColors.UrgentCoral)
                ) {
                    Text(lang.saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { todoToEdit = null }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    todoToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { todoToDelete = null },
            title = {
                Text(
                    text = lang.pick("确认删除待办？", "確認刪除待辦？", "Delete Todo?", "タスクを削除しますか？", "할 일을 삭제할까요?", "¿Eliminar tarea?", "Supprimer la tâche ?", "Aufgabe löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick("确定要删除「${item.title}」吗？", "確定要刪除「${item.title}」嗎？", "Are you sure you want to delete \"${item.title}\"?", "「${item.title}」を削除しますか？", "\"${item.title}\" 항목을 삭제할까요?", "¿Seguro que quieres eliminar \"${item.title}\"?", "Supprimer « ${item.title} » ?", "\"${item.title}\" wirklich löschen?")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.deleteTodo(item.id)
                        todoToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { todoToDelete = null }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }
}

@Composable
fun TodoCardRow(
    item: TodoItem,
    lang: AppLanguage,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelegate: () -> Unit,
    onDelete: () -> Unit
) {
    val pColor = BentoColors.colorForHex(item.priority.hexColor)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Checkbox Circle
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (item.isCompleted) BentoColors.GroceryMint else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (item.isCompleted) BentoColors.GroceryMint else pColor,
                        shape = CircleShape
                    )
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (item.isCompleted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Title & Priority
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(pColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.priority.getLabel(lang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = pColor
                        )
                    }

                    if (item.reminderMinutes != null) {
                        val timeLabel = when (item.reminderMinutes) {
                            5 -> lang.pick("5分钟", "5分鐘", "5m", "5分", "5분", "5m", "5m", "5m")
                            15 -> lang.pick("15分钟", "15分鐘", "15m", "15分", "15분", "15m", "15m", "15m")
                            30 -> lang.pick("30分钟", "30分鐘", "30m", "30分", "30분", "30m", "30m", "30m")
                            60 -> lang.pick("1小时", "1小時", "1h", "1時間", "1시간", "1h", "1h", "1h")
                            120 -> lang.pick("2小时", "2小時", "2h", "2時間", "2시간", "2h", "2h", "2h")
                            480 -> lang.pick("今晚", "今晚", "Tonight", "今夜", "오늘 밤", "Noche", "Ce soir", "Heute Abend")
                            1440 -> lang.pick("明天", "明天", "Tomorrow", "明日", "내일", "Mañana", "Demain", "Morgen")
                            else -> "${item.reminderMinutes}m"
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BentoColors.UrgentCoral.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "⏰ $timeLabel",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.UrgentCoral
                            )
                        }
                    }
                }
            }

            // Delegate / Share button
            IconButton(
                onClick = onDelegate,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Delegate",
                    tint = BentoColors.UrgentCoral,
                    modifier = Modifier.size(17.dp)
                )
            }

            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
