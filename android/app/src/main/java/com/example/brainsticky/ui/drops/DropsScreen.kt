package com.example.brainsticky.ui.drops

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.StickyNoteItem
import com.example.brainsticky.theme.BentoColors
import com.example.brainsticky.ui.OmniCaptureDialog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropsScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    val context = LocalContext.current
    var isShowingAddDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<StickyNoteItem?>(null) }
    var selectedNoteForEnlarge by remember { mutableStateOf<StickyNoteItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lang.pick("日常便签", "日常便籤", "Daily Notes", "日常メモ", "일상 메모", "Notas diarias", "Notes quotidiennes", "Tagesnotizen"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            // MARK: - 居中显眼快速记录日常便签按钮
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isShowingAddDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = BentoColors.NoteAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = lang.pick("✨ 记下此刻日常想法与灵感...", "✨ 記下此刻日常想法與靈感...", "✨ Capture thoughts & daily moments...", "✨ 今のひらめきや日常をメモ...", "✨ 지금 떠오른 생각과 영감 기록...", "✨ Anota ideas y momentos de hoy...", "✨ Notez vos idées et instants...", "✨ Gedanken & Ideen festhalten..."),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        Icons.Default.AddCircle,
                        contentDescription = "Add",
                        tint = BentoColors.NoteAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (dataStore.stickyNotes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🫧", fontSize = 40.sp)
                        Text(
                            text = lang.pick(
                                "暂无日常记录 ✨\n点击上方输入框开始记录",
                                "暫無日常記錄 ✨\n點擊上方輸入框開始記錄",
                                "No Daily Notes Yet ✨\nTap above to capture thoughts",
                                "まだメモがありません ✨\n上の欄をタップして書きましょう",
                                "기록된 메모가 없습니다 ✨\n위 입력창을 눌러 작성해보세요",
                                "Sin notas diarias ✨\nToca arriba para escribir",
                                "Aucune note pour l'instant ✨\nTouchez ci-dessus pour écrire",
                                "Noch keine Notizen ✨\nTippe oben, um etwas festzuhalten"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(dataStore.stickyNotes, key = { it.id }) { note ->
                        com.example.brainsticky.ui.components.SwipeToDeleteContainer(
                            onDelete = { noteToDelete = note },
                            deleteLabel = lang.deleteLabel
                        ) {
                            StickyNoteCard(
                                note = note,
                                lang = lang,
                                onCardClick = { selectedNoteForEnlarge = note },
                                onShare = {
                                    com.example.brainsticky.util.ShareHelper.shareText(
                                        context = context,
                                        title = lang.shareLabel,
                                        text = note.content
                                    )
                                },
                                onDelete = { noteToDelete = note }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedNoteForEnlarge?.let { note ->
        EnlargedStickyNoteDialog(
            note = note,
            lang = lang,
            onDismiss = { selectedNoteForEnlarge = null },
            onUpdate = { updated ->
                dataStore.updateStickyNote(updated)
                selectedNoteForEnlarge = updated
            },
            onDelete = {
                dataStore.deleteStickyNote(note.id)
                selectedNoteForEnlarge = null
            },
            onShare = {
                com.example.brainsticky.util.ShareHelper.shareText(
                    context = context,
                    title = lang.shareLabel,
                    text = note.content
                )
            }
        )
    }

    // Delete Confirmation Dialog
    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = {
                Text(
                    text = lang.pick("确认删除便签？", "確認刪除便籤？", "Delete Note?", "メモを削除しますか？", "메모를 삭제할까요?", "¿Eliminar nota?", "Supprimer la note ?", "Notiz löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick(
    "删除后将无法恢复，确定要删除这条便签吗？",
    "刪除後將無法恢復，確定要刪除這條便籤嗎？",
    "This action cannot be undone. Are you sure you want to delete this note?",
    "削除すると元に戻せません。このメモを削除しますか？",
    "삭제하면 복구할 수 없습니다. 이 메모를 삭제할까요?",
    "No se podrá deshacer. ¿Seguro que quieres eliminar esta nota?",
    "Cette action est irréversible. Supprimer cette note ?",
    "Dies kann nicht rückgängig gemacht werden. Notiz wirklich löschen?"
)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.deleteStickyNote(note.id)
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }

    if (isShowingAddDialog) {
        OmniCaptureDialog(
            lang = lang,
            onDismiss = { isShowingAddDialog = false },
            onSave = { dataStore.addStickyNote(it) }
        )
    }
}

@Composable
fun StickyNoteCard(
    note: StickyNoteItem,
    lang: AppLanguage,
    onCardClick: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = BentoColors.colorForHex(note.colorHex)
    val sdf = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
    val timeStr = remember(note.createdAt) { sdf.format(Date(note.createdAt)) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = note.moodEmoji, fontSize = 20.sp)
                    if (note.isPinned) {
                        Text("📌", fontSize = 12.sp)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = timeStr,
                        fontSize = 11.sp,
                        color = Color.Black.copy(alpha = 0.4f)
                    )

                    // Share button
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Delete button
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = note.content,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = BentoColors.colorForHex(note.textColorHex),
                maxLines = 4
            )
        }
    }
}

// MARK: - Enlarged Sticky Note Viewer Dialog (便签大图与详细放大查看)
@Composable
fun EnlargedStickyNoteDialog(
    note: StickyNoteItem,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onUpdate: (StickyNoteItem) -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(note.content) }
    var editedHex by remember { mutableStateOf(note.colorHex) }
    var editedTextColorHex by remember { mutableStateOf(note.textColorHex) }
    var editedEmoji by remember { mutableStateOf(note.moodEmoji) }

    val colorOptions = listOf("#FFF7D1", "#FFE4E6", "#E0F2FE", "#E8F5E9", "#EDE9FE")
    val textColorOptions = listOf("#1E293B", "#78350F", "#BE123C", "#065F46", "#1E40AF", "#6B21A8")
    val emojiOptions = listOf("✨", "💡", "🌿", "💭", "☕️", "🌇", "🧸", "🎯", "🫧")

    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val fullTimeStr = remember(note.createdAt) { sdf.format(Date(note.createdAt)) }

    Dialog(
        onDismissRequest = {
            focusManager.clearFocus()
            keyboardController?.hide()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .imePadding()
                .pointerInput(isEditing) {
                    detectTapGestures {
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                        if (!isEditing) {
                            onDismiss()
                        }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = BentoColors.colorForHex(editedHex)),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        }
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .pointerInput(Unit) {
                            detectTapGestures {
                                focusManager.clearFocus(force = true)
                                keyboardController?.hide()
                            }
                        }
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = editedEmoji, fontSize = 28.sp)
                            Column {
                                Text(
                                    text = if (isEditing) {
                                        lang.pick("编辑便签", "編輯便籤", "Edit Note", "メモを編集", "메모 수정", "Editar nota", "Modifier", "Notiz bearbeiten")
                                    } else {
                                        lang.pick("便签详情", "便籤詳情", "Note Detail", "メモ詳細", "메모 상세", "Detalle de nota", "Détail", "Notizdetail")
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = fullTimeStr,
                                    fontSize = 11.sp,
                                    color = Color.Black.copy(alpha = 0.45f)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.08f))
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))

                    // Content View / Edit View
                    if (isEditing) {
                        TextField(
                            value = editedContent,
                            onValueChange = { editedContent = it },
                            textStyle = LocalTextStyle.current.copy(
                                color = BentoColors.colorForHex(editedTextColorHex),
                                fontSize = 16.sp,
                                lineHeight = 24.sp
                            ),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.65f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.4f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 240.dp)
                        )

                        // Mood selector in edit mode
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            emojiOptions.forEach { emoji ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (editedEmoji == emoji) Color.White else Color.Transparent)
                                        .clickable { editedEmoji = emoji }
                                        .padding(6.dp)
                                ) {
                                    Text(emoji, fontSize = 18.sp)
                                }
                            }
                        }
                    } else {
                        // Scrollable Enlarged Text
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 140.dp, max = 340.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = note.content,
                                fontSize = 17.sp,
                                lineHeight = 26.sp,
                                fontWeight = FontWeight.Normal,
                                color = BentoColors.colorForHex(editedTextColorHex)
                            )
                        }
                    }

                    // Background color palette row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.pick("便签底色:", "便籤底色:", "Background:", "背景色:", "배경색:", "Fondo:", "Fond :", "Hintergrund:"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black.copy(alpha = 0.6f)
                        )

                        colorOptions.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(BentoColors.colorForHex(hex))
                                    .border(
                                        width = if (editedHex == hex) 2.5.dp else 1.dp,
                                        color = if (editedHex == hex) Color.Black.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.15f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        editedHex = hex
                                        onUpdate(note.copy(colorHex = hex, textColorHex = editedTextColorHex))
                                    }
                            )
                        }
                    }

                    // Font color palette row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.pick("字体颜色:", "字體顏色:", "Font Color:", "文字色:", "글자색:", "Texto:", "Texte :", "Schrift:"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black.copy(alpha = 0.6f)
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BentoColors.colorForHex(editedHex))
                                .border(
                                    width = 1.dp,
                                    color = BentoColors.colorForHex(editedTextColorHex).copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Aa",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.colorForHex(editedTextColorHex)
                            )
                        }

                        textColorOptions.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(BentoColors.colorForHex(hex))
                                    .border(
                                        width = if (editedTextColorHex == hex) 2.5.dp else 1.dp,
                                        color = if (editedTextColorHex == hex) Color.Black else Color.Black.copy(alpha = 0.15f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        editedTextColorHex = hex
                                        onUpdate(note.copy(colorHex = editedHex, textColorHex = hex))
                                    }
                            )
                        }
                    }

                    HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))

                    // Bottom Action Toolbar
                    if (isEditing) {
                        // 保存按钮 (全宽、醒目)
                        Button(
                            onClick = {
                                val cleaned = editedContent.trim()
                                if (cleaned.isNotEmpty()) {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onUpdate(note.copy(content = cleaned, colorHex = editedHex, textColorHex = editedTextColorHex, moodEmoji = editedEmoji))
                                    isEditing = false
                                }
                            },
                            enabled = editedContent.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoColors.NoteAmber),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Save", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(lang.pick("保存修改 ✨", "儲存修改 ✨", "Save Changes ✨", "変更を保存 ✨", "변경사항 저장 ✨", "Guardar cambios ✨", "Enregistrer ✨", "Speichern ✨"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        // Normal view toolbar (Copy, Share, Edit, Delete)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Copy Text Button
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Sticky Note", note.content)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(
                                        context,
                                        lang.pick("已复制便签文本 📋", "已複製便籤文字 📋", "Copied to clipboard 📋", "コピーしました 📋", "클립보드에 복사됨 📋", "Copiado al portapapeles 📋", "Copié dans le presse-papiers 📋", "In Zwischenablage kopiert 📋"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.Black.copy(alpha = 0.75f), modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang.copyLabel, fontSize = 12.sp, color = Color.Black.copy(alpha = 0.75f))
                            }

                            // Share Button
                            Button(
                                onClick = onShare,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Black.copy(alpha = 0.75f), modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang.shareLabel, fontSize = 12.sp, color = Color.Black.copy(alpha = 0.75f))
                            }

                            // Edit Button
                            Button(
                                onClick = { isEditing = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Black.copy(alpha = 0.75f), modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang.editLabel, fontSize = 12.sp, color = Color.Black.copy(alpha = 0.75f))
                            }

                            // Delete Button
                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Delete Confirmation Dialog inside detail view
        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = {
                    Text(
                        text = lang.pick("确认删除便签？", "確認刪除便籤？", "Delete Note?", "メモを削除しますか？", "메모를 삭제할까요?", "¿Eliminar nota?", "Supprimer la note ?", "Notiz löschen?"),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = lang.pick(
    "删除后将无法恢复，确定要删除这条便签吗？",
    "刪除後將無法恢復，確定要刪除這條便籤嗎？",
    "This action cannot be undone. Are you sure you want to delete this note?",
    "削除すると元に戻せません。このメモを削除しますか？",
    "삭제하면 복구할 수 없습니다. 이 메모를 삭제할까요?",
    "No se podrá deshacer. ¿Seguro que quieres eliminar esta nota?",
    "Cette action est irréversible. Supprimer cette note ?",
    "Dies kann nicht rückgängig gemacht werden. Notiz wirklich löschen?"
)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            onDelete()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(lang.deleteLabel, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text(lang.cancelLabel)
                    }
                }
            )
        }
    }
}
