//
//  VaultLockView.swift
//  Brain Sticky
//
//  Pastel-styled Password Vault lock screen using only the 3x3 gesture pattern.
//

import SwiftUI
import Combine

public enum VaultLockMode: Equatable {
    case unlock
    case verifyForChange
    case verifyToRemove
    case setupPattern
    case confirmPattern(String)
}

public struct VaultLockView: View {
    @ObservedObject var authManager = BiometricAuthManager.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    private let initialMode: VaultLockMode?
    private let isModal: Bool
    private let onVerified: (() -> Void)?
    private let onCancel: (() -> Void)?
    
    @State private var mode: VaultLockMode
    @State private var patternNodes: [Int] = []
    @State private var isPatternError: Bool = false
    @State private var statusMessage: String? = nil
    @State private var isErrorMessage: Bool = false
    @State private var shakeOffset: CGFloat = 0
    @State private var lockoutTick: Int = 0
    
    private let lockoutTimer = Timer.publish(every: 1, on: .main, in: .common).autoconnect()
    
    public init(
        initialMode: VaultLockMode? = nil,
        isModal: Bool = false,
        onVerified: (() -> Void)? = nil,
        onCancel: (() -> Void)? = nil
    ) {
        self.initialMode = initialMode
        self.isModal = isModal
        self.onVerified = onVerified
        self.onCancel = onCancel
        let mgr = BiometricAuthManager.shared
        let resolvedMode = initialMode ?? (mgr.hasVaultPattern ? .unlock : .setupPattern)
        self._mode = State(initialValue: resolvedMode)
    }
    
    private var isVerifying: Bool {
        switch mode {
        case .unlock, .verifyForChange, .verifyToRemove:
            return true
        default:
            return false
        }
    }
    
    private var headerIconName: String {
        switch mode {
        case .setupPattern, .confirmPattern:
            return "circle.grid.3x3.fill"
        case .verifyForChange, .verifyToRemove:
            return "checkmark.shield.fill"
        case .unlock:
            return "lock.shield.fill"
        }
    }
    
    private var headerTitle: String {
        switch mode {
        case .setupPattern:
            return langManager.tr("设置九宫格解锁图案", "設定九宮格解鎖圖案", "Set Unlock Pattern", "ロック解除パターンを設定", "잠금 해제 패턴 설정", "Crear patrón", "Créer un schéma", "Entsperrmuster festlegen")
        case .confirmPattern:
            return langManager.tr("再次绘制图案以确认", "再次繪製圖案以確認", "Confirm Your Pattern", "もう一度パターンを描く", "패턴을 다시 그려 확인", "Confirma tu patrón", "Confirmez votre schéma", "Muster erneut zeichnen")
        case .verifyForChange, .verifyToRemove:
            return langManager.tr("验证当前解锁图案", "驗證目前解鎖圖案", "Verify Current Pattern", "現在のパターンを確認", "현재 패턴 확인", "Verificar patrón actual", "Vérifier le schéma actuel", "Aktuelles Muster prüfen")
        case .unlock:
            return langManager.tr("密码钥匙盒已锁定", "密碼鑰匙盒已鎖定", "Password Vault Locked", "パスワード金庫はロック中", "비밀번호 보관함 잠김", "Bóveda bloqueada", "Coffre-fort verrouillé", "Passwort-Tresor gesperrt")
        }
    }
    
    private var headerSubtitle: String {
        let _ = lockoutTick
        if isVerifying && authManager.isLockedOut {
            let secs = authManager.remainingLockoutSeconds
            return langManager.tr(
                "绘错次数过多，请 \(secs) 秒后再试",
                "繪錯次數過多，請 \(secs) 秒後再試",
                "Too many attempts. Try again in \(secs)s",
                "試行回数が多すぎます。\(secs)秒後にお試しください",
                "시도 횟수 초과. \(secs)초 후 다시 시도하세요",
                "Demasiados intentos. Espera \(secs)s",
                "Trop de tentatives. Réessayez dans \(secs)s",
                "Zu viele Versuche. In \(secs)s erneut versuchen"
            )
        }
        switch mode {
        case .setupPattern:
            return langManager.tr("至少连接 4 个圆点，每次进入密码盒均需绘制解锁", "至少連接 4 個圓點", "Connect at least 4 dots to protect your vault", "4つ以上の点を結んでください", "최소 4개의 점을 연결하세요", "Conecta al menos 4 puntos", "Reliez au moins 4 points", "Mindestens 4 Punkte verbinden")
        case .confirmPattern:
            return langManager.tr("请画出刚才设置的相同图案", "請畫出剛才設定的相同圖案", "Draw the same pattern again", "同じパターンをもう一度描いてください", "방금 설정한 패턴을 다시 그리세요", "Dibuja el mismo patrón", "Dessinez le même schéma", "Dasselbe Muster zeichnen")
        case .verifyForChange, .verifyToRemove:
            return langManager.tr("验证后即可修改或移除图案", "驗證後即可修改或移除圖案", "Verify to change or remove your pattern", "確認後に変更・削除できます", "확인 후 변경하거나 제거할 수 있습니다", "Verifica para cambiar o quitar", "Vérifiez pour modifier ou supprimer", "Bestätigen zum Ändern oder Entfernen")
        case .unlock:
            return langManager.tr("绘制九宫格图案进入密码盒", "繪製九宮格圖案進入密碼盒", "Draw your pattern to unlock", "パターンを描いてロック解除", "패턴을 그려 잠금 해제", "Dibuja tu patrón para abrir", "Dessinez votre schéma", "Muster zum Entsperren zeichnen")
        }
    }
    
    public var body: some View {
        ZStack {
            CuteAmbientBackground()
            
            VStack(spacing: 18) {
                if isModal {
                    HStack {
                        Button(langManager.localized(.cancel)) {
                            onCancel?()
                        }
                        .font(.system(size: 15, weight: .semibold, design: .rounded))
                        .foregroundColor(BentoColors.vaultViolet)
                        Spacer()
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 12)
                } else {
                    Spacer().frame(height: 36)
                }
                
                // MARK: - Glowing Icon Badge
                ZStack {
                    Circle()
                        .fill(BentoColors.vaultViolet.opacity(0.14))
                        .frame(width: 82, height: 82)
                    Circle()
                        .fill(Color.white.opacity(0.92))
                        .frame(width: 64, height: 64)
                        .shadow(color: BentoColors.vaultViolet.opacity(0.22), radius: 12, x: 0, y: 6)
                    Image(systemName: headerIconName)
                        .font(.system(size: 27, weight: .bold))
                        .foregroundColor(BentoColors.vaultViolet)
                }
                
                VStack(spacing: 6) {
                    Text(headerTitle)
                        .font(.system(size: 21, weight: .heavy, design: .rounded))
                        .foregroundColor(.primary)
                    
                    Text(headerSubtitle)
                        .font(.system(size: 13, weight: .medium, design: .rounded))
                        .foregroundColor((isVerifying && authManager.isLockedOut) ? BentoColors.urgentCoral : .secondary)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 24)
                }
                
                Text(statusMessage ?? " ")
                    .font(.system(size: 12, weight: .semibold, design: .rounded))
                    .foregroundColor(isErrorMessage ? BentoColors.urgentCoral : BentoColors.vaultViolet)
                    .frame(minHeight: 18)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 24)
                
                PatternLockCanvas(
                    selectedNodes: $patternNodes,
                    isError: isPatternError,
                    enabled: !(isVerifying && authManager.isLockedOut),
                    onPatternFinished: { nodes in
                        handleCompletedPattern(nodes)
                    }
                )
                .frame(width: 276, height: 276)
                .offset(x: shakeOffset)
                .animation(.easeInOut(duration: 0.05), value: shakeOffset)
                .padding(.vertical, 6)
                
                if mode == .unlock && authManager.canUseDeviceCredentialForReset {
                    Button(action: triggerResetWithDeviceCredential) {
                        Text(langManager.tr("忘记图案？验证手机密码重置", "忘記圖案？驗證手機密碼重設", "Forgot pattern? Reset with device passcode", "忘れた場合は端末パスコードでリセット", "패턴을 잊으셨나요? 기기 암호로 재설정", "¿Olvidaste tu patrón? Restablecer", "Schéma oublié ? Réinitialiser", "Muster vergessen? Zurücksetzen"))
                            .font(.system(size: 12, weight: .medium, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                    .padding(.top, 4)
                } else if !isModal && isConfirming {
                    Button(action: {
                        patternNodes = []
                        statusMessage = nil
                        isErrorMessage = false
                        isPatternError = false
                        switchMode(.setupPattern)
                    }) {
                        Text(langManager.tr("重新绘制", "重新繪製", "Redraw Pattern", "描き直す", "다시 그리기", "Redibujar", "Redessiner", "Neu zeichnen"))
                            .font(.system(size: 13, weight: .semibold, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                    .padding(.top, 4)
                }
                
                Spacer(minLength: 16)
            }
            .transaction { $0.animation = nil }
        }
        .onAppear {
            authManager.refreshState()
            if initialMode == nil {
                switchMode(authManager.hasVaultPattern ? .unlock : .setupPattern)
            }
        }
        .onReceive(lockoutTimer) { _ in
            if authManager.isLockedOut {
                lockoutTick += 1
            } else if lockoutTick > 0 {
                lockoutTick = 0
                if isErrorMessage {
                    statusMessage = nil
                    isErrorMessage = false
                }
            }
        }
    }
    
    private var isConfirming: Bool {
        if case .confirmPattern = mode { return true }
        return false
    }
    
    private func switchMode(_ newMode: VaultLockMode) {
        var transaction = Transaction()
        transaction.disablesAnimations = true
        withTransaction(transaction) {
            mode = newMode
        }
    }
    
    private func handleCompletedPattern(_ nodes: [Int]) {
        if nodes.count < 4 {
            isPatternError = true
            isErrorMessage = true
            statusMessage = langManager.tr("至少连接 4 个圆点，请重绘", "至少連接 4 個圓點，請重繪", "Connect at least 4 dots", "4つ以上の点を結んでください", "최소 4개 점을 연결하세요", "Conecta al menos 4 puntos", "Reliez au moins 4 points", "Mindestens 4 Punkte verbinden")
            triggerShake()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
                patternNodes = []
                isPatternError = false
            }
            return
        }
        
        let serialized = nodes.map(String.init).joined(separator: "-")
        switch mode {
        case .unlock:
            if authManager.verifyVaultPattern(serialized, unlockOnSuccess: true) {
                patternNodes = []
                onVerified?()
            } else {
                showPatternError()
            }
        case .verifyForChange, .verifyToRemove:
            if authManager.verifyVaultPattern(serialized, unlockOnSuccess: false) {
                patternNodes = []
                statusMessage = nil
                isErrorMessage = false
                if mode == .verifyForChange {
                    switchMode(.setupPattern)
                } else {
                    authManager.removeVaultPattern()
                    onVerified?()
                }
            } else {
                showPatternError()
            }
        case .setupPattern:
            patternNodes = []
            statusMessage = nil
            isErrorMessage = false
            switchMode(.confirmPattern(serialized))
        case .confirmPattern(let firstPattern):
            if serialized == firstPattern {
                if authManager.setVaultPattern(serialized) {
                    patternNodes = []
                    if !isModal { authManager.unlockManually() }
                    onVerified?()
                } else {
                    isPatternError = true
                    isErrorMessage = true
                    statusMessage = langManager.tr("图案保存失败，请重试", "圖案儲存失敗，請重試", "Could not save pattern", "保存に失敗しました", "저장할 수 없습니다", "Error al guardar", "Erreur d'enregistrement", "Speichern fehlgeschlagen")
                    triggerShake()
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
                        patternNodes = []
                        isPatternError = false
                    }
                }
            } else {
                isPatternError = true
                isErrorMessage = true
                statusMessage = langManager.tr("两次图案不一致，请重新绘制", "兩次圖案不一致，請重新繪製", "Patterns do not match", "パターンが一致しません", "패턴이 일치하지 않습니다", "Los patrones no coinciden", "Schémas différents", "Muster stimmen nicht überein")
                triggerShake()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                    patternNodes = []
                    isPatternError = false
                    switchMode(.setupPattern)
                }
            }
        }
    }
    
    private func showPatternError() {
        isErrorMessage = true
        isPatternError = true
        if authManager.isLockedOut {
            statusMessage = langManager.tr(
                "绘错 5 次，已暂停 \(authManager.remainingLockoutSeconds) 秒",
                "繪錯 5 次，已暫停 \(authManager.remainingLockoutSeconds) 秒",
                "Locked for \(authManager.remainingLockoutSeconds)s after 5 wrong tries",
                "5回失敗のため\(authManager.remainingLockoutSeconds)秒ロック中",
                "5회 오류로 \(authManager.remainingLockoutSeconds)초 잠김",
                "Bloqueado \(authManager.remainingLockoutSeconds)s",
                "Bloqué \(authManager.remainingLockoutSeconds)s",
                "\(authManager.remainingLockoutSeconds)s gesperrt"
            )
        } else {
            statusMessage = langManager.tr("图案不正确，请重试", "圖案不正確，請重試", "Incorrect pattern, try again", "パターンが違います", "패턴이 올바르지 않습니다", "Patrón incorrecto", "Schéma incorrect", "Falsches Muster")
        }
        triggerShake()
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.45) {
            patternNodes = []
            isPatternError = false
        }
    }
    
    private func triggerResetWithDeviceCredential() {
        authManager.authenticateDeviceForReset { success in
            if success {
                var transaction = Transaction()
                transaction.disablesAnimations = true
                withTransaction(transaction) {
                    patternNodes = []
                    statusMessage = nil
                    isErrorMessage = false
                    isPatternError = false
                    mode = .setupPattern
                    authManager.removeVaultPattern()
                }
            }
        }
    }
    
    private func triggerShake() {
        shakeOffset = -12
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) { shakeOffset = 12 }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.10) { shakeOffset = -8 }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) { shakeOffset = 6 }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.20) { shakeOffset = 0 }
    }
}

// MARK: - Interactive 3x3 Pattern Grid
private struct PatternLockCanvas: View {
    @Binding var selectedNodes: [Int]
    let isError: Bool
    let enabled: Bool
    let onPatternFinished: ([Int]) -> Void
    
    @State private var currentDragPoint: CGPoint? = nil
    
    var body: some View {
        GeometryReader { geo in
            let size = min(geo.size.width, geo.size.height)
            let padding: CGFloat = 28
            let step = (size - padding * 2) / 2.0
            let centers: [CGPoint] = (0..<9).map { idx in
                let r = CGFloat(idx / 3)
                let c = CGFloat(idx % 3)
                return CGPoint(x: padding + c * step, y: padding + r * step)
            }
            let activeColor = isError ? BentoColors.urgentCoral : BentoColors.vaultViolet
            
            Canvas { context, _ in
                if !selectedNodes.isEmpty {
                    var path = Path()
                    path.move(to: centers[selectedNodes[0]])
                    for node in selectedNodes.dropFirst() {
                        path.addLine(to: centers[node])
                    }
                    if let drag = currentDragPoint, enabled {
                        path.addLine(to: drag)
                    }
                    context.stroke(
                        path,
                        with: .color(activeColor.opacity(0.72)),
                        style: StrokeStyle(lineWidth: 6, lineCap: .round, lineJoin: .round)
                    )
                }
                
                for idx in 0..<9 {
                    let center = centers[idx]
                    let isSelected = selectedNodes.contains(idx)
                    
                    let outerRadius: CGFloat = isSelected ? 22 : 16
                    let outerRect = CGRect(
                        x: center.x - outerRadius,
                        y: center.y - outerRadius,
                        width: outerRadius * 2,
                        height: outerRadius * 2
                    )
                    context.fill(
                        Path(ellipseIn: outerRect),
                        with: .color(isSelected ? activeColor.opacity(0.18) : Color.white.opacity(0.9))
                    )
                    context.stroke(
                        Path(ellipseIn: outerRect),
                        with: .color(isSelected ? activeColor : BentoColors.vaultViolet.opacity(0.34)),
                        lineWidth: isSelected ? 2.2 : 1.5
                    )
                    
                    let innerRadius: CGFloat = isSelected ? 8.5 : 5.5
                    let innerRect = CGRect(
                        x: center.x - innerRadius,
                        y: center.y - innerRadius,
                        width: innerRadius * 2,
                        height: innerRadius * 2
                    )
                    context.fill(
                        Path(ellipseIn: innerRect),
                        with: .color(isSelected ? activeColor : BentoColors.vaultViolet.opacity(0.52))
                    )
                }
            }
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { value in
                        guard enabled, !isError else { return }
                        let pt = value.location
                        currentDragPoint = pt
                        let hitRadius = step * 0.36
                        for idx in 0..<9 {
                            if selectedNodes.contains(idx) { continue }
                            let c = centers[idx]
                            let dist = hypot(pt.x - c.x, pt.y - c.y)
                            if dist <= hitRadius {
                                if let last = selectedNodes.last, let mid = midpointNode(between: last, and: idx), !selectedNodes.contains(mid) {
                                    selectedNodes.append(mid)
                                }
                                selectedNodes.append(idx)
                                HapticManager.shared.selection()
                                break
                            }
                        }
                    }
                    .onEnded { _ in
                        currentDragPoint = nil
                        guard enabled, !selectedNodes.isEmpty else { return }
                        onPatternFinished(selectedNodes)
                    }
            )
        }
    }
    
    private func midpointNode(between a: Int, and b: Int) -> Int? {
        let ra = a / 3, ca = a % 3
        let rb = b / 3, cb = b % 3
        if (ra + rb) % 2 == 0 && (ca + cb) % 2 == 0 {
            let rm = (ra + rb) / 2
            let cm = (ca + cb) / 2
            let mid = rm * 3 + cm
            if mid != a && mid != b { return mid }
        }
        return nil
    }
}
