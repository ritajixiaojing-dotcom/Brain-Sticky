package com.example.brainsticky.ui.vault

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.model.VaultItem
import com.example.brainsticky.security.VaultAuthManager
import com.example.brainsticky.theme.BentoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    val context = LocalContext.current
    val authManager = remember(context) { VaultAuthManager.getInstance(context) }
    var isShowingAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<VaultItem?>(null) }
    var zoomItem by remember { mutableStateOf<VaultItem?>(null) }
    var vaultToDelete by remember { mutableStateOf<VaultItem?>(null) }

    val isVaultOpen = !authManager.requireVaultLock || authManager.isVaultUnlocked

    LaunchedEffect(authManager.isVaultUnlocked) {
        if (!authManager.isVaultUnlocked) {
            isShowingAddDialog = false
            editingItem = null
            zoomItem = null
            vaultToDelete = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (authManager.requireVaultLock && !authManager.isAuthenticating) {
                authManager.lockVault()
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lang.pick("密码钥匙盒", "密碼鑰匙盒", "Password Box", "パスワード金庫", "비밀번호 보관함", "Bóveda de claves", "Coffre de mots de passe", "Passwort-Tresor"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (authManager.requireVaultLock) authManager.lockVault()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isVaultOpen) {
                        if (authManager.requireVaultLock) {
                            IconButton(onClick = { authManager.lockVault() }) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = lang.pick("锁定密码盒", "鎖定密碼盒", "Lock Vault", "金庫をロック", "보관함 잠그기", "Bloquear bóveda", "Verrouiller", "Tresor sperren"),
                                    tint = BentoColors.VaultViolet
                                )
                            }
                        }
                        IconButton(onClick = { isShowingAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = BentoColors.VaultViolet)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        if (!isVaultOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                VaultLockView(
                    authManager = authManager,
                    lang = lang
                )
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (dataStore.vaultItems.isNotEmpty()) {
                // 统一快速新建密码栏 (当有记录时常驻置顶，与日常/待办/买菜保持统一优雅风格)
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🔐", fontSize = 18.sp)
                            Text(
                                text = lang.pick("✨ 新建钥匙与密码账号...", "✨ 新增鑰匙與密碼帳號...", "✨ Add new secret or password...", "✨ 新しいパスワードを追加...", "✨ 새 비밀번호 또는 키 추가...", "✨ Añadir nueva clave o secreto...", "✨ Ajouter un mot de passe...", "✨ Neues Passwort hinzufügen..."),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add",
                            tint = BentoColors.VaultViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (dataStore.vaultItems.isEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isShowingAddDialog = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(BentoColors.VaultViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = lang.pick("新建钥匙与密码", "新增鑰匙與密碼", "Add New Password", "新規パスワード", "새 비밀번호 추가", "Nueva contraseña", "Nouveau mot de passe", "Neues Passwort"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.pick(
                                    "轻点卡片，安全记录您的账号与密码 ✨",
                                    "輕點卡片，安全記錄您的帳號與密碼 ✨",
                                    "Tap card to securely store your passwords ✨",
                                    "タップしてパスワードを安全に保存 ✨",
                                    "카드를 눌러 비밀번호를 안전하게 보관하세요 ✨",
                                    "Toca la tarjeta para guardar tus claves ✨",
                                    "Touchez pour enregistrer vos accès en sécurité ✨",
                                    "Tippe hier, um Zugänge sicher zu speichern ✨"
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(dataStore.vaultItems, key = { it.id }) { item ->
                        com.example.brainsticky.ui.components.SwipeToDeleteContainer(
                            onDelete = { vaultToDelete = item },
                            deleteLabel = lang.deleteLabel
                        ) {
                            VaultCardRow(
                                item = item,
                                lang = lang,
                                onToggleMask = { dataStore.toggleVaultMask(item.id) },
                                onZoom = { zoomItem = item },
                                onEdit = { editingItem = item },
                                onDelete = { vaultToDelete = item }
                            )
                        }
                    }
                }
            }
        }
        }
    }

    // Delete Confirmation Dialog
    vaultToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { vaultToDelete = null },
            title = {
                Text(
                    text = lang.pick("确认删除此密码记录？", "確認刪除此密碼記錄？", "Delete Password Item?", "このパスワードを削除しますか？", "이 비밀번호를 삭제할까요?", "¿Eliminar esta clave?", "Supprimer ce mot de passe ?", "Passwort löschen?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = lang.pick(
                        "确定要删除「${item.title}」的密码记录吗？",
                        "確定要刪除「${item.title}」的密碼記錄嗎？",
                        "Are you sure you want to delete \"${item.title}\"?",
                        "「${item.title}」を削除してもよろしいですか？",
                        "\"${item.title}\" 항목을 삭제할까요?",
                        "¿Seguro que quieres eliminar \"${item.title}\"?",
                        "Voulez-vous vraiment supprimer « ${item.title} » ?",
                        "\"${item.title}\" wirklich löschen?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dataStore.deleteVaultItem(item.id)
                        vaultToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(lang.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { vaultToDelete = null }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }

    if (isShowingAddDialog) {
        AddVaultDialog(
            lang = lang,
            initialItem = null,
            onDismiss = { isShowingAddDialog = false },
            onSave = { dataStore.addVaultItem(it) }
        )
    }

    editingItem?.let { item ->
        AddVaultDialog(
            lang = lang,
            initialItem = item,
            onDismiss = { editingItem = null },
            onSave = {
                dataStore.updateVaultItem(it)
                editingItem = null
            }
        )
    }

    zoomItem?.let { item ->
        ZoomVaultDialog(
            item = item,
            lang = lang,
            onDismiss = { zoomItem = null }
        )
    }
}

@Composable
fun VaultCardRow(
    item: VaultItem,
    lang: AppLanguage,
    onToggleMask: () -> Unit,
    onZoom: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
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
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (item.accountOrKey.isNotBlank()) {
                Text(
                    text = item.accountOrKey,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Secret Display Row (密码框，长密码支持自动换行)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .clickable { onZoom() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (item.isMasked) "••••••••" else item.secretValue,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BentoColors.VaultViolet,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleMask,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            if (item.isMasked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Visibility",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    TextButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(item.secretValue))
                            Toast.makeText(
                                context,
                                lang.pick("已复制密码到剪贴板 ✨", "已複製密碼到剪貼簿 ✨", "Password copied ✨", "パスワードをコピーしました ✨", "비밀번호가 복사되었습니다 ✨", "Clave copiada ✨", "Mot de passe copié ✨", "Passwort kopiert ✨"),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = lang.copyLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoColors.VaultViolet
                        )
                    }
                }
            }

            // 备注栏 (有内容时展示，支持自动换行)
            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AddVaultDialog(
    lang: AppLanguage,
    initialItem: VaultItem? = null,
    onDismiss: () -> Unit,
    onSave: (VaultItem) -> Unit
) {
    var title by remember { mutableStateOf(initialItem?.title ?: "") }
    var secret by remember { mutableStateOf(initialItem?.secretValue ?: "") }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }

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
                    text = if (initialItem != null) {
                        lang.pick("修改密码钥匙", "修改密碼鑰匙", "Edit Vault Entry", "パスワードを編集", "비밀번호 수정", "Editar clave", "Modifier le mot de passe", "Eintrag bearbeiten")
                    } else {
                        lang.pick("新建密码钥匙", "新增密碼鑰匙", "New Vault Entry", "新規パスワード", "새 비밀번호", "Nueva clave", "Nouveau mot de passe", "Neuer Eintrag")
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                // 主题 (支持自动换行)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(lang.pick("主题 (如: 门锁 / WiFi / 证件)", "主題 (如: 門鎖 / WiFi / 證件)", "Subject (e.g. Door Lock / WiFi / ID)", "件名 (例: 玄関キー / WiFi / ID)", "제목 (예: 도어락 / WiFi / 신분증)", "Tema (ej. Portal / WiFi / DNI)", "Objet (ex. Code / Wi-Fi / ID)", "Betreff (z. B. Tür / WLAN / Ausweis)")) },
                    singleLine = false,
                    minLines = 1,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                // 密码 (支持自动换行)
                OutlinedTextField(
                    value = secret,
                    onValueChange = { secret = it },
                    label = { Text(lang.pick("密码 / 密钥", "密碼 / 金鑰", "Password / Secret", "パスワード / キー", "비밀번호 / 키", "Contraseña / Clave", "Mot de passe / Clé", "Passwort / Schlüssel")) },
                    singleLine = false,
                    minLines = 1,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                // 备注栏 (支持多行自动换行)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(lang.pick("备注 (选填)", "備註 (選填)", "Notes / Remarks (Optional)", "メモ (任意)", "메모 (선택 사항)", "Notas (opcional)", "Notes (facultatif)", "Notizen (optional)")) },
                    placeholder = { Text(lang.pick("记录补充说明、使用提示或备忘...", "記錄補充說明、使用提示或備忘...", "Additional remarks, usage hints...", "補足説明やヒントを入力...", "추가 설명이나 참고 사항 입력...", "Detalles o recordatorios...", "Précisions ou rappels...", "Zusätzliche Hinweise...")) },
                    singleLine = false,
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(lang.cancelLabel)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank() && secret.isNotBlank()) {
                                if (initialItem != null) {
                                    onSave(
                                        initialItem.copy(
                                            title = title.trim(),
                                            secretValue = secret.trim(),
                                            notes = notes.trim(),
                                            updatedAt = System.currentTimeMillis()
                                        )
                                    )
                                } else {
                                    onSave(
                                        VaultItem(
                                            title = title.trim(),
                                            secretValue = secret.trim(),
                                            notes = notes.trim()
                                        )
                                    )
                                }
                                onDismiss()
                            }
                        },
                        enabled = title.isNotBlank() && secret.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoColors.VaultViolet)
                    ) {
                        Text(lang.saveLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun ZoomVaultDialog(
    item: VaultItem,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 32.dp)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = lang.pick("关闭", "關閉", "Close", "閉じる", "닫기", "Cerrar", "Fermer", "Schließen"),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (item.accountOrKey.isNotBlank()) {
                    Text(
                        text = item.accountOrKey,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BentoColors.VaultViolet.copy(alpha = 0.15f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.secretValue,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = BentoColors.VaultViolet,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                if (item.notes.isNotBlank()) {
                    Text(
                        text = item.notes,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("password", item.secretValue))
                        Toast.makeText(
                            context,
                            lang.pick("已复制密码到剪贴板 ✨", "已複製密碼到剪貼簿 ✨", "Password copied ✨", "パスワードをコピーしました ✨", "비밀번호가 복사되었습니다 ✨", "Clave copiada ✨", "Mot de passe copié ✨", "Passwort kopiert ✨"),
                            Toast.LENGTH_SHORT
                        ).show()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoColors.VaultViolet)
                ) {
                    Text(lang.copyLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
