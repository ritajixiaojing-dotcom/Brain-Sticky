package com.example.brainsticky.ui.vault

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.brainsticky.model.AppLanguage
import com.example.brainsticky.security.VaultAuthManager
import com.example.brainsticky.theme.BentoColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

enum class VaultLockMode {
    UNLOCK,
    VERIFY_FOR_CHANGE,
    VERIFY_TO_REMOVE,
    SETUP_PATTERN,
    CONFIRM_PATTERN
}

@Composable
fun VaultLockView(
    authManager: VaultAuthManager,
    lang: AppLanguage,
    initialMode: VaultLockMode? = null,
    isModal: Boolean = false,
    onVerified: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var mode by remember(initialMode) {
        mutableStateOf(initialMode ?: if (authManager.hasVaultPattern) VaultLockMode.UNLOCK else VaultLockMode.SETUP_PATTERN)
    }
    var firstPattern by remember { mutableStateOf("") }
    var patternNodes by remember { mutableStateOf<List<Int>>(emptyList()) }
    var isPatternError by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorMessage by remember { mutableStateOf(false) }
    var lockoutTick by remember { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    val isVerifying = mode in setOf(
        VaultLockMode.UNLOCK,
        VaultLockMode.VERIFY_FOR_CHANGE,
        VaultLockMode.VERIFY_TO_REMOVE
    )

    LaunchedEffect(Unit) {
        authManager.refreshState(context)
        if (initialMode == null) {
            mode = if (authManager.hasVaultPattern) VaultLockMode.UNLOCK else VaultLockMode.SETUP_PATTERN
        }
    }

    LaunchedEffect(authManager.lockoutEndMs) {
        while (authManager.isLockedOut) {
            lockoutTick += 1
            delay(1000)
        }
        if (lockoutTick > 0) {
            lockoutTick = 0
            if (isErrorMessage) {
                statusMessage = null
                isErrorMessage = false
            }
        }
    }

    fun triggerShake() {
        view.performHapticFeedback(HapticFeedbackConstants.REJECT)
        scope.launch {
            for (target in listOf(-20f, 20f, -14f, 14f, -8f, 0f)) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 42))
            }
        }
    }

    fun showPatternError() {
        isErrorMessage = true
        isPatternError = true
        statusMessage = if (authManager.isLockedOut) {
            val secs = authManager.remainingLockoutSeconds
            lang.pick(
                "绘错 5 次，已暂停 $secs 秒", "繪錯 5 次，已暫停 $secs 秒",
                "Locked for ${secs}s after 5 wrong tries", "5回失敗のため${secs}秒ロック中",
                "5회 오류로 ${secs}초 잠김", "Bloqueado ${secs}s",
                "Bloqué ${secs}s", "${secs}s gesperrt"
            )
        } else {
            lang.pick(
                "图案不正确，请重试", "圖案不正確，請重試", "Incorrect pattern, try again",
                "パターンが違います", "패턴이 올바르지 않습니다", "Patrón incorrecto",
                "Schéma incorrect", "Falsches Muster"
            )
        }
        triggerShake()
        scope.launch {
            delay(450)
            patternNodes = emptyList()
            isPatternError = false
        }
    }

    fun handleCompletedPattern(nodes: List<Int>) {
        if (nodes.size < 4) {
            isPatternError = true
            isErrorMessage = true
            statusMessage = lang.pick(
                "至少连接 4 个圆点，请重绘", "至少連接 4 個圓點，請重繪", "Connect at least 4 dots",
                "4つ以上の点を結んでください", "최소 4개 점을 연결하세요", "Conecta al menos 4 puntos",
                "Reliez au moins 4 points", "Mindestens 4 Punkte verbinden"
            )
            triggerShake()
            scope.launch {
                delay(450)
                patternNodes = emptyList()
                isPatternError = false
            }
            return
        }

        val serialized = nodes.joinToString("-")
        when (mode) {
            VaultLockMode.UNLOCK -> {
                if (authManager.verifyVaultPattern(serialized, unlockOnSuccess = true)) {
                    patternNodes = emptyList()
                    onVerified()
                } else {
                    showPatternError()
                }
            }
            VaultLockMode.VERIFY_FOR_CHANGE, VaultLockMode.VERIFY_TO_REMOVE -> {
                if (authManager.verifyVaultPattern(serialized, unlockOnSuccess = false)) {
                    patternNodes = emptyList()
                    statusMessage = null
                    isErrorMessage = false
                    if (mode == VaultLockMode.VERIFY_FOR_CHANGE) {
                        mode = VaultLockMode.SETUP_PATTERN
                    } else {
                        authManager.removeVaultPattern()
                        onVerified()
                    }
                } else {
                    showPatternError()
                }
            }
            VaultLockMode.SETUP_PATTERN -> {
                firstPattern = serialized
                patternNodes = emptyList()
                statusMessage = null
                isErrorMessage = false
                mode = VaultLockMode.CONFIRM_PATTERN
            }
            VaultLockMode.CONFIRM_PATTERN -> {
                if (serialized == firstPattern) {
                    if (authManager.setVaultPattern(serialized)) {
                        patternNodes = emptyList()
                        firstPattern = ""
                        if (!isModal) authManager.unlockManually()
                        onVerified()
                    }
                } else {
                    isPatternError = true
                    isErrorMessage = true
                    statusMessage = lang.pick(
                        "两次图案不一致，请重新绘制", "兩次圖案不一致，請重新繪製",
                        "Patterns do not match", "パターンが一致しません",
                        "패턴이 일치하지 않습니다", "Los patrones no coinciden",
                        "Schémas différents", "Muster stimmen nicht überein"
                    )
                    triggerShake()
                    scope.launch {
                        delay(500)
                        patternNodes = emptyList()
                        firstPattern = ""
                        isPatternError = false
                        mode = VaultLockMode.SETUP_PATTERN
                    }
                }
            }
        }
    }

    val headerIcon = when (mode) {
        VaultLockMode.SETUP_PATTERN, VaultLockMode.CONFIRM_PATTERN -> Icons.Default.Apps
        VaultLockMode.VERIFY_FOR_CHANGE, VaultLockMode.VERIFY_TO_REMOVE -> Icons.Default.VerifiedUser
        VaultLockMode.UNLOCK -> Icons.Default.Lock
    }

    val headerTitle = when (mode) {
        VaultLockMode.SETUP_PATTERN -> lang.pick("设置九宫格解锁图案", "設定九宮格解鎖圖案", "Set Unlock Pattern", "ロック解除パターンを設定", "잠금 해제 패턴 설정", "Crear patrón", "Créer un schéma", "Entsperrmuster festlegen")
        VaultLockMode.CONFIRM_PATTERN -> lang.pick("再次绘制图案以确认", "再次繪製圖案以確認", "Confirm Your Pattern", "もう一度パターンを描く", "패턴을 다시 그려 확인", "Confirma tu patrón", "Confirmez votre schéma", "Muster erneut zeichnen")
        VaultLockMode.VERIFY_FOR_CHANGE, VaultLockMode.VERIFY_TO_REMOVE -> lang.pick("验证当前解锁图案", "驗證目前解鎖圖案", "Verify Current Pattern", "現在のパターンを確認", "현재 패턴 확인", "Verificar patrón actual", "Vérifier le schéma actuel", "Aktuelles Muster prüfen")
        VaultLockMode.UNLOCK -> lang.pick("密码钥匙盒已锁定", "密碼鑰匙盒已鎖定", "Password Vault Locked", "パスワード金庫はロック中", "비밀번호 보관함 잠김", "Bóveda bloqueada", "Coffre-fort verrouillé", "Passwort-Tresor gesperrt")
    }

    val headerSubtitle = remember(mode, lockoutTick, lang) {
        if (isVerifying && authManager.isLockedOut) {
            val secs = authManager.remainingLockoutSeconds
            lang.pick(
                "绘错次数过多，请 $secs 秒后再试", "繪錯次數過多，請 $secs 秒後再試",
                "Too many attempts. Try again in ${secs}s", "試行回数が多すぎます。${secs}秒後にお試しください",
                "시도 횟수 초과. ${secs}초 후 다시 시도하세요", "Demasiados intentos. Espera ${secs}s",
                "Trop de tentatives. Réessayez dans ${secs}s", "Zu viele Versuche. In ${secs}s versuchen"
            )
        } else {
            when (mode) {
                VaultLockMode.SETUP_PATTERN -> lang.pick("至少连接 4 个圆点，每次进入密码盒均需绘制解锁", "至少連接 4 個圓點", "Connect at least 4 dots to protect your vault", "4つ以上の点を結んでください", "최소 4개의 점을 연결하세요", "Conecta al menos 4 puntos", "Reliez au moins 4 points", "Mindestens 4 Punkte verbinden")
                VaultLockMode.CONFIRM_PATTERN -> lang.pick("请画出刚才设置的相同图案", "請畫出相同圖案", "Draw the same pattern again", "同じパターンをもう一度描いてください", "방금 설정한 패턴을 다시 그리세요", "Dibuja el mismo patrón", "Dessinez le même schéma", "Dasselbe Muster zeichnen")
                VaultLockMode.VERIFY_FOR_CHANGE, VaultLockMode.VERIFY_TO_REMOVE -> lang.pick("验证后即可修改或移除图案", "驗證後即可修改或移除", "Verify to change or remove your pattern", "確認後に変更・削除できます", "확인 후 변경하거나 제거할 수 있습니다", "Verifica para cambiar o quitar", "Vérifiez pour modifier ou supprimer", "Bestätigen zum Ändern oder Entfernen")
                VaultLockMode.UNLOCK -> lang.pick("绘制九宫格图案进入密码盒", "繪製九宮格圖案進入密碼盒", "Draw your pattern to unlock", "パターンを描いてロック解除", "패턴을 그려 잠금 해제", "Dibuja tu patrón", "Dessinez votre schéma", "Muster zum Entsperren zeichnen")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .let { if (isModal) it.systemBarsPadding() else it }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isModal) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                TextButton(onClick = onCancel) {
                    Text(lang.cancelLabel, fontWeight = FontWeight.SemiBold, color = BentoColors.VaultViolet)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Glowing badge
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(BentoColors.VaultViolet.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(10.dp, CircleShape, spotColor = BentoColors.VaultViolet.copy(alpha = 0.25f))
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(headerIcon, contentDescription = null, tint = BentoColors.VaultViolet, modifier = Modifier.size(28.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(headerTitle, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = BentoColors.TextPrimaryLight, textAlign = TextAlign.Center)
            Text(
                text = headerSubtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (isVerifying && authManager.isLockedOut) BentoColors.UrgentCoral else BentoColors.TextSecondaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = statusMessage ?: " ",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isErrorMessage) BentoColors.UrgentCoral else BentoColors.VaultViolet,
            textAlign = TextAlign.Center,
            modifier = Modifier.heightIn(min = 18.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PatternLockCanvas(
            selectedNodes = patternNodes,
            isError = isPatternError,
            enabled = !(isVerifying && authManager.isLockedOut),
            onNodesChanged = { newList ->
                if (newList.size > patternNodes.size) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                }
                patternNodes = newList
            },
            onPatternFinished = { completed ->
                handleCompletedPattern(completed)
            },
            modifier = Modifier
                .size(280.dp)
                .offset(x = shakeOffset.value.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (mode == VaultLockMode.UNLOCK && authManager.canUseDeviceCredentialForReset && activity != null) {
            TextButton(onClick = {
                authManager.authenticateDeviceForReset(activity, lang) { ok ->
                    if (ok) {
                        patternNodes = emptyList()
                        firstPattern = ""
                        statusMessage = null
                        isErrorMessage = false
                        isPatternError = false
                        mode = VaultLockMode.SETUP_PATTERN
                    }
                }
            }) {
                Text(
                    text = lang.pick("忘记图案？验证手机密码重置", "忘記圖案？驗證手機密碼重設", "Forgot pattern? Reset with device PIN", "忘れた場合は端末PINでリセット", "패턴을 잊으셨나요? 기기 암호로 재설정", "¿Olvidaste tu patrón? Restablecer", "Schéma oublié ? Réinitialiser", "Muster vergessen? Zurücksetzen"),
                    color = BentoColors.TextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else if (!isModal && mode == VaultLockMode.CONFIRM_PATTERN) {
            TextButton(onClick = {
                patternNodes = emptyList()
                firstPattern = ""
                statusMessage = null
                isErrorMessage = false
                isPatternError = false
                mode = VaultLockMode.SETUP_PATTERN
            }) {
                Text(
                    text = lang.pick("重新绘制", "重新繪製", "Redraw Pattern", "描き直す", "다시 그리기", "Redibujar", "Redessiner", "Neu zeichnen"),
                    color = BentoColors.TextSecondaryLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PatternLockCanvas(
    selectedNodes: List<Int>,
    isError: Boolean,
    enabled: Boolean,
    onNodesChanged: (List<Int>) -> Unit,
    onPatternFinished: (List<Int>) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentDragPoint by remember { mutableStateOf<Offset?>(null) }
    val currentSelected by rememberUpdatedState(selectedNodes)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentIsError by rememberUpdatedState(isError)
    val currentOnChanged by rememberUpdatedState(onNodesChanged)
    val currentOnFinished by rememberUpdatedState(onPatternFinished)

    val activeColor = if (isError) BentoColors.UrgentCoral else BentoColors.VaultViolet

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (!currentEnabled || currentIsError) return@awaitEachGesture

                val side = minOf(size.width, size.height).toFloat()
                val pad = 28.dp.toPx()
                val step = (side - pad * 2f) / 2f
                val centers = List(9) { idx ->
                    val r = idx / 3
                    val c = idx % 3
                    Offset(pad + c * step, pad + r * step)
                }
                val hitRadius = step * 0.36f

                val working = mutableListOf<Int>()
                fun tryAddPoint(pt: Offset) {
                    for (idx in 0..8) {
                        if (working.contains(idx)) continue
                        val dist = hypot(pt.x - centers[idx].x, pt.y - centers[idx].y)
                        if (dist <= hitRadius) {
                            working.lastOrNull()?.let { last ->
                                midpointNode(last, idx)?.let { mid ->
                                    if (!working.contains(mid)) working.add(mid)
                                }
                            }
                            working.add(idx)
                            currentOnChanged(working.toList())
                            break
                        }
                    }
                }

                down.consume()
                currentDragPoint = down.position
                tryAddPoint(down.position)

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    change.consume()
                    currentDragPoint = change.position
                    tryAddPoint(change.position)
                }

                currentDragPoint = null
                if (working.isNotEmpty()) {
                    currentOnFinished(working.toList())
                }
            }
        }
    ) {
        val side = minOf(size.width, size.height)
        val pad = 28.dp.toPx()
        val step = (side - pad * 2f) / 2f
        val centers = List(9) { idx ->
            val r = idx / 3
            val c = idx % 3
            Offset(pad + c * step, pad + r * step)
        }

        if (currentSelected.isNotEmpty()) {
            val path = Path().apply {
                moveTo(centers[currentSelected.first()].x, centers[currentSelected.first()].y)
                currentSelected.drop(1).forEach { node ->
                    lineTo(centers[node].x, centers[node].y)
                }
                currentDragPoint?.takeIf { enabled }?.let { drag ->
                    lineTo(drag.x, drag.y)
                }
            }
            drawPath(
                path = path,
                color = activeColor.copy(alpha = 0.72f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        centers.forEachIndexed { idx, center ->
            val selected = currentSelected.contains(idx)
            val outerRadius = if (selected) 22.dp.toPx() else 16.dp.toPx()
            drawCircle(
                color = if (selected) activeColor.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.9f),
                radius = outerRadius,
                center = center
            )
            drawCircle(
                color = if (selected) activeColor else BentoColors.VaultViolet.copy(alpha = 0.34f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = if (selected) 2.2.dp.toPx() else 1.5.dp.toPx())
            )
            drawCircle(
                color = if (selected) activeColor else BentoColors.VaultViolet.copy(alpha = 0.52f),
                radius = if (selected) 8.5.dp.toPx() else 5.5.dp.toPx(),
                center = center
            )
        }
    }
}

private fun midpointNode(a: Int, b: Int): Int? {
    val ra = a / 3
    val ca = a % 3
    val rb = b / 3
    val cb = b % 3
    if ((ra + rb) % 2 == 0 && (ca + cb) % 2 == 0) {
        val mid = ((ra + rb) / 2) * 3 + ((ca + cb) / 2)
        if (mid != a && mid != b) return mid
    }
    return null
}
