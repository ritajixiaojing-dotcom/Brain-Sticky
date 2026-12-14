package com.example.brainsticky.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.security.VaultAuthManager
import com.example.brainsticky.theme.BentoColors
import com.example.brainsticky.theme.CuteAmbientBackground
import com.example.brainsticky.ui.vault.VaultLockMode
import com.example.brainsticky.ui.vault.VaultLockView
import com.example.brainsticky.util.ShareHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    dataStore: DataStore,
    onBack: () -> Unit
) {
    val lang = dataStore.language
    val context = LocalContext.current
    val authManager = remember(context) { VaultAuthManager.getInstance(context) }
    var isShowingClearDialog by remember { mutableStateOf(false) }
    var isShowingPasscodeDialog by remember { mutableStateOf(false) }
    var passcodeDialogMode by remember { mutableStateOf(VaultLockMode.SETUP_PATTERN) }

    LaunchedEffect(Unit) {
        authManager.refreshState(context)
    }

    val versionLabel = remember(context) {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val vName = pInfo.versionName ?: "1.4.5"
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode.toLong()
            }
            "$vName (Build $vCode)"
        } catch (_: Exception) {
            "1.4.5 (Android Build)"
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        lang.pick("设置与偏好", "設定與偏好", "Settings & Preferences", "設定と環境設定", "설정 및 기본 설정", "Ajustes y preferencias", "Paramètres et préférences", "Einstellungen"),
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language Selection Section
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = BentoColors.OmniElectric,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = lang.pick("语言设置 (Language)", "語言設定 (Language)", "Language", "言語設定 (Language)", "언어 설정 (Language)", "Idioma", "Langue", "Sprache"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoColors.OmniElectric
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val isSys = dataStore.isFollowingSystemLanguage
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSys) MaterialTheme.colorScheme.surface else Color.Transparent)
                                    .clickable { dataStore.setFollowSystemLanguage() }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "📱 " + lang.pick("跟随系统默认", "跟隨系統預設", "System Default", "システムデフォルト", "시스템 기본값", "Predeterminado del sistema", "Défaut du système", "Systemstandard") + " (${lang.shortCode})",
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    fontWeight = if (isSys) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (isSys) BentoColors.OmniElectric else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                )
                            }
                            AppLanguage.entries.chunked(2).forEach { rowLangs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowLangs.forEach { l ->
                                        val isSelected = !dataStore.isFollowingSystemLanguage && lang == l
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                                .clickable { dataStore.setAppLanguage(l) }
                                                .padding(vertical = 10.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = l.displayName,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.sp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                            )
                                        }
                                    }
                                    if (rowLangs.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reminders (始终保留单个「开启准时提醒」按钮) Section
            item {
                val notifCtx = androidx.compose.ui.platform.LocalContext.current
                val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

                fun checkNotif(): Boolean =
                    androidx.core.app.NotificationManagerCompat.from(notifCtx).areNotificationsEnabled()

                fun checkExact(): Boolean =
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        val am = notifCtx.getSystemService(android.content.Context.ALARM_SERVICE) as? android.app.AlarmManager
                        am?.canScheduleExactAlarms() ?: true
                    } else true

                var notifEnabled by remember { mutableStateOf(checkNotif()) }
                var exactAllowed by remember { mutableStateOf(checkExact()) }

                DisposableEffect(lifecycleOwner) {
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            notifEnabled = checkNotif()
                            exactAllowed = checkExact()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val isAllReady = notifEnabled
                val btnColor = if (!notifEnabled) BentoColors.UrgentCoral else BentoColors.GroceryMint

                SettingsSectionCard(
                    title = lang.pick("提醒设置", "提醒設定", "Reminders", "リマインダー", "알림 설정", "Recordatorios", "Rappels", "Erinnerungen")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        ) {
                            Text(
                                text = lang.pick("开启准时提醒", "開啟準時提醒", "Enable Exact Reminders", "正確な通知を有効化", "정확한 알림 켜기", "Activar avisos exactos", "Activer les rappels exacts", "Exakte Erinnerungen"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (!notifEnabled) {
                                    lang.pick("通知权限未开启，无法收到提醒", "通知權限未開啟，無法收到提醒", "Notifications disabled — alerts can't show", "通知が無効です", "알림 권한이 꺼져 있어요", "Notificaciones desactivadas", "Notifications désactivées", "Benachrichtigungen deaktiviert")
                                } else {
                                    lang.pick("通知与准时提醒已开启", "通知與準時提醒已開啟", "Notifications & exact alarms enabled", "通知と正確なアラームは有効です", "알림과 정확한 알람이 켜져 있어요", "Notificaciones y alarmas activas", "Notifications et alarmes actives", "Benachrichtigungen aktiv")
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Button(
                            onClick = {
                                val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, notifCtx.packageName)
                                }
                                try {
                                    notifCtx.startActivity(intent)
                                } catch (_: Exception) {
                                    notifCtx.startActivity(
                                        android.content.Intent(
                                            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            android.net.Uri.parse("package:${notifCtx.packageName}")
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isAllReady) {
                                    lang.pick("已开启", "已開啟", "On", "有効", "켜짐", "Activo", "Activé", "An")
                                } else {
                                    lang.pick("去开启", "去開啟", "Enable", "有効化", "켜기", "Activar", "Activer", "Aktivieren")
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Data Management Section
            // Vault Security Lock (密码盒安全锁: 仅保留九宫格图案)
            item {
                SettingsSectionCard(
                    title = lang.pick("密码盒安全锁", "密碼盒安全鎖", "Vault Security Lock", "パスワード金庫ロック", "비밀번호 보관함 잠금", "Bloqueo de bóveda", "Verrouillage du coffre", "Tresor-Sperre")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = BentoColors.VaultViolet)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = lang.pick("进入密码盒需解锁", "進入密碼盒需解鎖", "Require Unlock for Vault", "金庫を開く際に認証", "보관함 입장 시 잠금 해제", "Solicitar desbloqueo", "Déverrouillage requis", "Entsperren erforderlich"),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = lang.pick("每次进入均需绘制九宫格图案解锁", "每次進入均需繪製圖案解鎖", "Draw 3×3 pattern every time you open Vault", "金庫を開くたびにパターンで解除", "보관함을 열 때마다 패턴으로 해제", "Dibuja tu patrón 3×3 cada vez", "Dessinez le schéma 3×3 à chaque accès", "Jedes Mal 3×3-Muster zeichnen"),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                                    )
                                }
                            }
                            Switch(
                                checked = authManager.requireVaultLock,
                                onCheckedChange = { authManager.updateRequireVaultLock(it) }
                            )
                        }

                        if (authManager.requireVaultLock) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = lang.pick("切回后台自动锁定", "切回背景自動鎖定", "Auto-Lock in Background", "バックグラウンド時に自動ロック", "백그라운드 전환 시 자동 잠금", "Bloqueo auto en segundo plano", "Verrouillage auto en arrière-plan", "Im Hintergrund sperren"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(start = 34.dp)
                                )
                                Switch(
                                    checked = authManager.autoLockVaultOnBackground,
                                    onCheckedChange = { authManager.updateAutoLockVaultOnBackground(it) }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        passcodeDialogMode = if (authManager.hasVaultPattern) {
                                            VaultLockMode.VERIFY_FOR_CHANGE
                                        } else {
                                            VaultLockMode.SETUP_PATTERN
                                        }
                                        isShowingPasscodeDialog = true
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.Apps, contentDescription = null, tint = BentoColors.VaultViolet)
                                    Text(
                                        text = if (authManager.hasVaultPattern) {
                                            lang.pick("修改九宫格图案", "修改九宮格圖案", "Change Pattern Lock", "パターンを変更", "패턴 변경", "Cambiar patrón", "Modifier le schéma", "Muster ändern")
                                        } else {
                                            lang.pick("设置九宫格图案", "設定九宮格圖案", "Set Pattern Lock (3×3)", "パターンを設定 (3×3)", "패턴 설정 (3×3)", "Crear patrón (3×3)", "Créer un schéma (3×3)", "Muster festlegen (3×3)")
                                        },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (authManager.hasVaultPattern) {
                                    Text(
                                        text = lang.pick("已设置", "已設定", "On", "設定済み", "설정됨", "Activo", "Activé", "Aktiv"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BentoColors.VaultViolet
                                    )
                                }
                            }

                            if (authManager.hasVaultPattern) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            passcodeDialogMode = VaultLockMode.VERIFY_TO_REMOVE
                                            isShowingPasscodeDialog = true
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Text(
                                        text = lang.pick("移除九宫格图案", "移除九宮格圖案", "Remove Pattern Lock", "パターンロックを削除", "패턴 잠금 삭제", "Eliminar patrón", "Supprimer le schéma", "Muster entfernen"),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SettingsSectionCard(
                    title = lang.pick("外脑数据管理", "外腦資料管理", "Data Management", "データ管理", "데이터 관리", "Gestión de datos", "Gestion des données", "Datenverwaltung")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { isShowingClearDialog = true }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = lang.pick("清空全部外脑记录", "清空全部外腦記錄", "Clear all MindOS data", "すべてのデータを消去", "모든 기록 삭제", "Borrar todos los datos", "Effacer toutes les données", "Alle Daten löschen"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Privacy & About Section
            item {
                SettingsSectionCard(
                    title = lang.pick("关于与离线隐私架构", "關於與離線隱私架構", "About & Privacy", "アプリとプライバシー", "앱 정보 및 개인정보", "Acerca de y privacidad", "À propos et confidentialité", "Über & Datenschutz")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = lang.pick("版本", "版本", "Version", "バージョン", "버전", "Versión", "Version", "Version"),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = versionLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoColors.OmniElectric.copy(alpha = 0.08f))
                                .clickable {
                                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:ritajixiaojing@gmail.com")
                                        putExtra(Intent.EXTRA_SUBJECT, "[Brain Sticky Android v$versionLabel] Feedback")
                                    }
                                    try {
                                        context.startActivity(emailIntent)
                                    } catch (_: Exception) {
                                        ShareHelper.copyToClipboard(
                                            context = context,
                                            text = "ritajixiaojing@gmail.com",
                                            label = "Feedback Email",
                                            toastMessage = lang.pick("已复制反馈邮箱", "已複製回饋信箱", "Feedback email copied", "メールをコピーしました", "이메일이 복사되었습니다", "Correo copiado", "E-mail copié", "E-Mail kopiert")
                                        )
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = BentoColors.OmniElectric,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = lang.pick(
                                    "提交内测反馈 (ritajixiaojing@gmail.com)",
                                    "提交內測回饋 (ritajixiaojing@gmail.com)",
                                    "Send Feedback (ritajixiaojing@gmail.com)",
                                    "フィードバックを送信 (ritajixiaojing@gmail.com)",
                                    "피드백 보내기 (ritajixiaojing@gmail.com)",
                                    "Enviar comentarios (ritajixiaojing@gmail.com)",
                                    "Envoyer un retour (ritajixiaojing@gmail.com)",
                                    "Feedback senden (ritajixiaojing@gmail.com)"
                                ),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoColors.OmniElectric
                            )
                        }

                        Text(
                            text = lang.pick(
                                "🔒 100% 纯本地离线隐私架构",
                                "🔒 100% 純本地離線隱私架構",
                                "🔒 100% Offline Privacy Architecture",
                                "🔒 100% オフライン・ローカル保護",
                                "🔒 100% 오프라인 로컬 보안",
                                "🔒 Privacidad 100% sin conexión",
                                "🔒 Confidentialité 100 % hors ligne",
                                "🔒 100 % Offline-Datenschutz"
                            ),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = BentoColors.GroceryMint,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Text(
                            text = lang.pick(
                                "Brain Sticky 秉持纯端侧极简原则，不设立任何中心化数据收集服务器。所有密码与外脑记录完全存储在您的本地设备上。",
                                "Brain Sticky 秉持純端側極簡原則，不設立任何中心化資料收集伺服器。所有密碼與外腦記錄完全儲存在您的本機裝置上。",
                                "Brain Sticky is designed with zero cloud data collection. All passwords and notes are encrypted and stored purely on your local device.",
                                "Brain Sticky はサーバーへのデータ収集を行いません。すべてのパスワードや記録はお使いの端末内にのみ安全に保存されます。",
                                "Brain Sticky는 서버로 데이터를 수집하지 않으며, 모든 비밀번호와 기록은 사용자의 기기에만 안전하게 저장됩니다.",
                                "Brain Sticky funciona sin servidores ni recopilación en la nube. Todas tus claves y notas se guardan cifradas en tu dispositivo.",
                                "Brain Sticky fonctionne sans serveur ni collecte cloud. Vos mots de passe et notes restent chiffrés sur votre appareil.",
                                "Brain Sticky sammelt keine Cloud-Daten. Alle Passwörter und Notizen bleiben sicher auf deinem Gerät gespeichert."
                            ),
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }

    if (isShowingPasscodeDialog) {
        Dialog(
            onDismissRequest = { isShowingPasscodeDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CuteAmbientBackground()
                VaultLockView(
                    authManager = authManager,
                    lang = lang,
                    initialMode = passcodeDialogMode,
                    isModal = true,
                    onVerified = { isShowingPasscodeDialog = false },
                    onCancel = { isShowingPasscodeDialog = false }
                )
            }
        }
    }

    if (isShowingClearDialog) {
        AlertDialog(
            onDismissRequest = { isShowingClearDialog = false },
            title = { Text(lang.pick("确定清空全部数据？", "確定清空全部資料？", "Clear all data?", "すべてのデータを消去しますか？", "모든 데이터를 삭제할까요?", "¿Borrar todos los datos?", "Effacer toutes les données ?", "Alle Daten löschen?")) },
            text = { Text(lang.pick(
                "此操作将永久清空所有待办、日常、密码、买菜与心愿记录。",
                "此操作將永久清空所有待辦、日常、密碼、買菜與心願記錄。",
                "This will permanently clear all your todos, notes, passwords, and wishlist items.",
                "すべてのタスク、メモ、パスワード、買い物、ウィッシュリストが完全に削除されます。",
                "모든 할 일, 메모, 비밀번호, 장보기, 위시리스트가 영구 삭제됩니다.",
                "Esta acción borrará permanentemente todas tus tareas, notas, claves, compras y deseos.",
                "Cela supprimera définitivement vos tâches, notes, mots de passe, courses et envies.",
                "Dadurch werden alle Aufgaben, Notizen, Passwörter, Einkäufe und Wünsche gelöscht."
            )) },
            confirmButton = {
                TextButton(
                    onClick = {
                        dataStore.clearAllData()
                        isShowingClearDialog = false
                        Toast.makeText(context, lang.pick("已清空全部数据", "已清空全部資料", "All data cleared", "データを消去しました", "모든 데이터를 삭제했습니다", "Datos borrados", "Données effacées", "Daten gelöscht"), Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(lang.pick("确认清空", "確認清空", "Clear", "消去", "삭제", "Borrar", "Effacer", "Löschen"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { isShowingClearDialog = false }) {
                    Text(lang.cancelLabel)
                }
            }
        )
    }
}

@Composable
fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            content()
        }
    }
}
