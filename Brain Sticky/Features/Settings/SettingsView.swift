//
//  SettingsView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI
import UserNotifications

public struct SettingsView: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var authManager = BiometricAuthManager.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    @AppStorage("enableHaptics") private var enableHaptics: Bool = true
    @AppStorage("enableTimerVibration") private var enableTimerVibration: Bool = true
    @State private var isShowingResetAlert: Bool = false
    @State private var isShowingFeedbackCopiedAlert: Bool = false
    @State private var isShowingPasscodeSheet: Bool = false
    @State private var passcodeSheetMode: VaultLockMode = .setupPattern
    @State private var notificationStatus: UNAuthorizationStatus = .authorized
    
    public var body: some View {
        NavigationStack {
            List {
                // MARK: - 语言切换 (Language Switcher - Follow System + 29 Languages Grid)
                Section(header: Label(langManager.localized(.languageHeader), systemImage: "globe").font(.system(size: 11, weight: .bold, design: .rounded)).foregroundColor(BentoColors.omniElectric)) {
                    Button(action: {
                        withAnimation(.spring(response: 0.3, dampingFraction: 0.72)) {
                            langManager.useSystemLanguage()
                        }
                        HapticManager.shared.selection()
                    }) {
                        let isSys = langManager.isFollowingSystemLanguage
                        HStack(spacing: 8) {
                            Text("📱 \(langManager.followSystemLabel) (\(langManager.currentLanguage.shortLabel))")
                                .font(.system(size: 13, weight: isSys ? .bold : .medium, design: .rounded))
                                .lineLimit(1)
                                .minimumScaleFactor(0.85)
                            Spacer(minLength: 0)
                            if isSys {
                                Image(systemName: "checkmark.circle.fill")
                                    .font(.system(size: 14))
                                    .foregroundColor(BentoColors.omniElectric)
                            }
                        }
                        .padding(.horizontal, 12)
                        .padding(.vertical, 10)
                        .frame(maxWidth: .infinity)
                        .background(
                            RoundedRectangle(cornerRadius: 10, style: .continuous)
                                .fill(isSys ? BentoColors.omniElectric.opacity(0.14) : Color.secondary.opacity(0.08))
                        )
                        .foregroundColor(isSys ? BentoColors.omniElectric : .primary)
                    }
                    .buttonStyle(.plain)

                    LazyVGrid(columns: [GridItem(.flexible(), spacing: 8), GridItem(.flexible(), spacing: 8)], spacing: 8) {
                        ForEach(AppLanguage.allCases) { lang in
                            let isSelected = !langManager.isFollowingSystemLanguage && langManager.currentLanguage == lang
                            Button(action: {
                                withAnimation(.spring(response: 0.3, dampingFraction: 0.72)) {
                                    langManager.currentLanguage = lang
                                }
                                HapticManager.shared.selection()
                            }) {
                                HStack(spacing: 6) {
                                    Text(lang.displayName)
                                        .font(.system(size: 12, weight: isSelected ? .bold : .medium, design: .rounded))
                                        .lineLimit(1)
                                        .minimumScaleFactor(0.8)
                                    Spacer(minLength: 0)
                                    if isSelected {
                                        Image(systemName: "checkmark.circle.fill")
                                            .font(.system(size: 13))
                                            .foregroundColor(BentoColors.omniElectric)
                                    }
                                }
                                .padding(.horizontal, 10)
                                .padding(.vertical, 8)
                                .frame(maxWidth: .infinity)
                                .background(
                                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                                        .fill(isSelected ? BentoColors.omniElectric.opacity(0.14) : Color.secondary.opacity(0.08))
                                )
                                .foregroundColor(isSelected ? BentoColors.omniElectric : .primary)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .listRowInsets(EdgeInsets(top: 10, leading: 14, bottom: 10, trailing: 14))
                }
                
                // MARK: - 触感与到期震动提醒 (单开关极简设计)
                Section(header: Text(langManager.tr("触感与到期提醒", "觸感與到期提醒", "Haptics & Alerts", "触覚と期限アラート", "촉각 및 알림", "Háptica y alertas", "Haptique et alertes", "Haptik & Erinnerungen")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    Toggle(isOn: Binding(
                        get: { enableHaptics },
                        set: { newVal in
                            enableHaptics = newVal
                            enableTimerVibration = newVal
                        }
                    )) {
                        HStack(spacing: 10) {
                            Image(systemName: "iphone.radiowaves.left.and.right")
                                .foregroundColor(BentoColors.urgentCoral)
                            VStack(alignment: .leading, spacing: 2) {
                                Text(langManager.tr("触感与到期震动提醒", "觸感與到期震動提醒", "Haptics & Timer Vibration", "触覚とタイマー振動", "촉각 및 타이머 진동", "Háptica y vibración", "Haptique et vibration", "Haptik & Timer-Vibration"))
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                Text(langManager.tr("包含按键触觉反馈与待办定时到期震动报警", "包含按鍵觸覺回饋與待辦定時到期震動報警", "Includes button tap feedback and timer alert vibration", "タップ触覚と期限切れ振動アラートを含む", "탭 피드백 및 타이머 만료 진동 알림 포함", "Incluye respuesta táctil y vibración de alarmas", "Inclut le retour haptique et la vibration d'alarme", "Inklusive Tipp-Haptik & Timer-Vibrationsalarm"))
                                    .font(.system(size: 11, design: .rounded))
                                    .foregroundColor(.secondary)
                            }
                        }
                    }
                    
                    if notificationStatus == .denied {
                        Button(action: {
                            if let url = URL(string: UIApplication.openSettingsURLString) {
                                UIApplication.shared.open(url)
                            }
                        }) {
                            HStack(spacing: 8) {
                                Image(systemName: "exclamationmark.triangle.fill")
                                    .foregroundColor(.orange)
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(langManager.tr("系统通知权限未开启", "系統通知權限未開啟", "Notifications Disabled", "通知が無効です", "알림이 비활성화됨", "Notificaciones desactivadas", "Notifications désactivées", "Mitteilungen deaktiviert"))
                                        .font(.system(size: 13, weight: .semibold, design: .rounded))
                                        .foregroundColor(.orange)
                                    Text(langManager.tr("轻点前往系统设置开启，否则时间到了无法收到通知", "輕點前往系統設定開啟，否則時間到了無法收到通知", "Tap to enable in Settings to receive alerts", "設定で通知をオンにしてアラートを受信してください", "알림을 받으려면 설정에서 켜주세요", "Toca para activar en Ajustes y recibir avisos", "Appuyez pour activer dans les Réglages", "Tippen, um in Einstellungen Mitteilungen zu aktivieren"))
                                        .font(.system(size: 11, design: .rounded))
                                        .foregroundColor(.secondary)
                                }
                                Spacer()
                                Image(systemName: "chevron.right")
                                    .font(.system(size: 11))
                                    .foregroundColor(.secondary)
                            }
                        }
                    }
                }
                
                // MARK: - 密码盒安全锁 (Password Vault Lock: 3x3 Pattern Only)
                Section(header: Label(langManager.tr("密码盒安全锁", "密碼盒安全鎖", "Vault Security Lock", "パスワード金庫ロック", "비밀번호 보관함 잠금", "Bloqueo de bóveda", "Verrouillage du coffre", "Tresor-Sperre"), systemImage: "lock.shield.fill").font(.system(size: 11, weight: .bold, design: .rounded)).foregroundColor(BentoColors.vaultViolet)) {
                    Toggle(isOn: $authManager.requireVaultLock) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(langManager.tr("进入密码盒需解锁", "進入密碼盒需解鎖", "Require Unlock for Vault", "金庫を開く際に認証", "보관함 입장 시 잠금 해제", "Solicitar desbloqueo", "Déverrouillage requis", "Entsperren erforderlich"))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                            Text(langManager.tr("每次进入均需绘制九宫格图案解锁", "每次進入均需繪製九宮格圖案解鎖", "Draw 3×3 pattern every time you open Vault", "金庫を開くたびにパターンで解除", "보관함을 열 때마다 패턴으로 해제", "Dibuja tu patrón 3×3 cada vez", "Dessinez le schéma 3×3 à chaque accès", "Jedes Mal 3×3-Muster zeichnen"))
                                .font(.system(size: 11, design: .rounded))
                                .foregroundColor(.secondary)
                        }
                    }
                    
                    if authManager.requireVaultLock {
                        Toggle(isOn: $authManager.autoLockVaultOnBackground) {
                            Text(langManager.tr("切回后台自动锁定", "切回背景自動鎖定", "Auto-Lock in Background", "バックグラウンド時に自動ロック", "백그라운드 전환 시 자동 잠금", "Bloqueo automático en segundo plano", "Verrouillage auto en arrière-plan", "Im Hintergrund automatisch sperren"))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                        }
                        
                        Button(action: {
                            passcodeSheetMode = authManager.hasVaultPattern ? .verifyForChange : .setupPattern
                            isShowingPasscodeSheet = true
                        }) {
                            HStack {
                                Image(systemName: "circle.grid.3x3.fill")
                                    .foregroundColor(BentoColors.vaultViolet)
                                Text(
                                    authManager.hasVaultPattern
                                        ? langManager.tr("修改九宫格图案", "修改九宮格圖案", "Change Pattern Lock", "パターンを変更", "패턴 변경", "Cambiar patrón", "Modifier le schéma", "Muster ändern")
                                        : langManager.tr("设置九宫格图案", "設定九宮格圖案", "Set Pattern Lock (3×3)", "パターンを設定 (3×3)", "패턴 설정 (3×3)", "Crear patrón (3×3)", "Créer un schéma (3×3)", "Muster festlegen (3×3)")
                                )
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                                Spacer()
                                if authManager.hasVaultPattern {
                                    Text(langManager.tr("已设置", "已設定", "On", "設定済み", "설정됨", "Activo", "Activé", "Aktiv"))
                                        .font(.system(size: 12, weight: .semibold, design: .rounded))
                                        .foregroundColor(BentoColors.vaultViolet)
                                }
                            }
                        }
                        
                        if authManager.hasVaultPattern {
                            Button(role: .destructive, action: {
                                passcodeSheetMode = .verifyToRemove
                                isShowingPasscodeSheet = true
                            }) {
                                HStack {
                                    Image(systemName: "trash")
                                    Text(langManager.tr("移除九宫格图案", "移除九宮格圖案", "Remove Pattern Lock", "パターンロックを削除", "패턴 잠금 삭제", "Eliminar patrón", "Supprimer le schéma", "Muster entfernen"))
                                        .font(.system(size: 14, weight: .medium, design: .rounded))
                                }
                            }
                        }
                    }
                }
                
                Section(header: Text(langManager.localized(.dataHeader)).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    Button(role: .destructive, action: { isShowingResetAlert = true }) {
                        HStack {
                            Image(systemName: "trash")
                            Text(langManager.localized(.clearAllData))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                        }
                    }
                }
                
                Section(header: Text(langManager.localized(.aboutHeader)).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    HStack {
                        Text(langManager.localized(.version))
                            .font(.system(size: 14, weight: .medium, design: .rounded))
                        Spacer()
                        let versionText = "\(Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.9.4") (Build \(Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "1"))"
                        Text(versionText)
                            .font(.system(size: 13, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                    
                    Button(action: {
                        let versionStr = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.9.4"
                        let subject = "[Brain Sticky iOS v\(versionStr)] Feedback".addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? "Feedback"
                        if let url = URL(string: "mailto:ritajixiaojing@gmail.com?subject=\(subject)") {
                            UIApplication.shared.open(url) { success in
                                if !success {
                                    ShareManager.copyToClipboard("ritajixiaojing@gmail.com")
                                    isShowingFeedbackCopiedAlert = true
                                }
                            }
                        } else {
                            ShareManager.copyToClipboard("ritajixiaojing@gmail.com")
                            isShowingFeedbackCopiedAlert = true
                        }
                    }) {
                        HStack(spacing: 8) {
                            Image(systemName: "envelope.fill")
                                .foregroundColor(BentoColors.omniElectric)
                            Text(langManager.tr("提交反馈与建议 (ritajixiaojing@gmail.com)", "提交意見回饋 (ritajixiaojing@gmail.com)", "Send Feedback (ritajixiaojing@gmail.com)", "フィードバックを送信 (ritajixiaojing@gmail.com)", "피드백 보내기 (ritajixiaojing@gmail.com)", "Enviar comentarios (ritajixiaojing@gmail.com)", "Envoyer un avis (ritajixiaojing@gmail.com)", "Feedback senden (ritajixiaojing@gmail.com)"))
                                .font(.system(size: 13, weight: .medium, design: .rounded))
                                .foregroundColor(BentoColors.omniElectric)
                        }
                    }
                    
                    VStack(alignment: .leading, spacing: 6) {
                        Text(langManager.localized(.offlinePrivacyTitle))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                        Text(langManager.localized(.offlinePrivacyBody))
                            .font(.system(size: 11, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                    .padding(.vertical, 3)
                }
            }
            .listStyle(.insetGrouped)
            .navigationTitle(langManager.localized(.settingsTitle))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.done)) { dismiss() }
                        .font(.system(size: 15, weight: .medium))
                }
            }
            .alert(isPresented: $isShowingResetAlert) {
                Alert(
                    title: Text(langManager.tr("确定清空全部数据？", "確定清空全部資料？", "Clear all MindOS data?", "すべての MindOS データを消去しますか？", "모든 MindOS 데이터를 지우시겠습니까?", "¿Borrar todos los datos de MindOS?", "Effacer toutes les données MindOS ?", "Alle MindOS-Daten löschen?")),
                    message: Text(langManager.tr("此操作将清空所有待办、日常、密码、买菜、剁手与打卡记录，并恢复纯净状态。", "此操作將清空所有待辦、日常、密碼、買菜、購物欲與打卡記錄，並恢復純淨狀態。", "This will permanently clear all your todos, notes, passwords, grocery, wishlist, and check-in items.", "Todo・メモ・パスワード・買い物・欲しい物・習慣記録をすべて消去します。", "모든 할 일, 메모, 비밀번호, 장보기, 위시리스트, 체크인 기록이 영구 삭제됩니다.", "Esto borrará permanentemente todas tus tareas, notas, contraseñas, compras, deseos y hábitos.", "Cela supprimera définitivement vos tâches, notes, mots de passe, courses, envies et habitudes.", "Dies löscht dauerhaft alle Aufgaben, Notizen, Passwörter, Einkäufe, Wünsche & Gewohnheiten.")),
                    primaryButton: .destructive(Text(langManager.tr("确认清空", "確認清空", "Clear All", "すべて消去", "모두 지우기", "Borrar todo", "Tout effacer", "Alles löschen"))) {
                        store.clearAllData()
                    },
                    secondaryButton: .cancel(Text(langManager.localized(.cancel)))
                )
            }
            .alert(
                langManager.tr("已复制反馈邮箱", "已複製回饋信箱", "Feedback Email Copied", "連絡先メールをコピーしました", "피드백 이메일 복사됨", "Correo de contacto copiado", "E-mail de contact copié", "Feedback-E-Mail kopiert"),
                isPresented: $isShowingFeedbackCopiedAlert
            ) {
                Button(langManager.localized(.done), role: .cancel) {}
            } message: {
                Text(langManager.tr("已将 ritajixiaojing@gmail.com 复制到剪贴板，欢迎随时联系我们 ✨", "已將 ritajixiaojing@gmail.com 複製到剪貼簿，歡迎隨時聯繫我們 ✨", "ritajixiaojing@gmail.com has been copied to your clipboard ✨", "ritajixiaojing@gmail.com をクリップボードにコピーしました ✨", "ritajixiaojing@gmail.com 주소가 클립보드에 복사되었습니다 ✨", "ritajixiaojing@gmail.com se ha copiado al portapapeles ✨", "ritajixiaojing@gmail.com a été copié dans le presse-papiers ✨", "ritajixiaojing@gmail.com wurde in die Zwischenablage kopiert ✨"))
            }
            .sheet(isPresented: $isShowingPasscodeSheet) {
                VaultLockView(
                    initialMode: passcodeSheetMode,
                    isModal: true,
                    onVerified: {
                        isShowingPasscodeSheet = false
                    },
                    onCancel: {
                        isShowingPasscodeSheet = false
                    }
                )
            }
            .onAppear {
                authManager.refreshState()
                UNUserNotificationCenter.current().getNotificationSettings { settings in
                    let status = settings.authorizationStatus
                    Task { @MainActor in
                        self.notificationStatus = status
                    }
                }
            }
        }
    }
}