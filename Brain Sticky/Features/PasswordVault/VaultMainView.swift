//
//  VaultMainView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI

public struct VaultMainView: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @ObservedObject var authManager = BiometricAuthManager.shared
    
    @State private var isShowingAddSheet: Bool = false
    @State private var editingItem: VaultItem? = nil
    @State private var largeDisplayItem: VaultItem? = nil
    @State private var toastMessage: String? = nil
    @State private var itemToDelete: VaultItem? = nil
    
    public var body: some View {
        Group {
            if authManager.requireVaultLock && !authManager.isVaultUnlocked {
                VaultLockView()
            } else {
                unlockedVaultContent
            }
        }
        .navigationTitle(langManager.localized(.vaultTitle))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if authManager.requireVaultLock && authManager.isVaultUnlocked {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: {
                        withAnimation(.easeInOut(duration: 0.2)) {
                            authManager.lockVault(withHaptic: true)
                        }
                    }) {
                        Image(systemName: "lock.fill")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(BentoColors.vaultViolet)
                    }
                    .accessibilityLabel(langManager.tr("锁定密码盒", "鎖定密碼盒", "Lock Vault", "金庫をロック", "보관함 잠그기", "Bloquear bóveda", "Verrouiller le coffre", "Tresor sperren"))
                }
            }
        }
        .onDisappear {
            // Re-lock when navigating away from the vault (do not lock while presenting inner sheets)
            if authManager.requireVaultLock && !isShowingAddSheet && editingItem == nil && largeDisplayItem == nil {
                authManager.lockVault()
            }
        }
        .onChange(of: authManager.isVaultUnlocked) { _, unlocked in
            if !unlocked {
                isShowingAddSheet = false
                editingItem = nil
                largeDisplayItem = nil
            }
        }
    }
    
    @ViewBuilder
    private var unlockedVaultContent: some View {
        VStack(spacing: 0) {
            // MARK: - 统一快速新建密码栏 (常驻置顶，与日常/待办/买菜保持统一优雅风格)
            Button(action: {
                isShowingAddSheet = true
                HapticManager.shared.impact(.medium)
            }) {
                HStack(spacing: 10) {
                    Text("🔐")
                        .font(.system(size: 16))
                    Text(langManager.tr("✨ 新建钥匙与密码账号...", "✨ 新增鑰匙與密碼帳號...", "✨ Add new secret or password...", "✨ 新しいパスワード・鍵を追加...", "✨ 새 비밀번호 또는 키 추가...", "✨ Añadir clave o contraseña...", "✨ Ajouter un mot de passe ou une clé...", "✨ Neues Passwort / neuen Schlüssel hinzufügen..."))
                        .font(.system(size: 14, weight: .semibold, design: .rounded))
                        .foregroundColor(.primary.opacity(0.85))
                    Spacer()
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(BentoColors.vaultViolet)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
                .background(Color.white)
                .contentShape(Rectangle())
                .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                .shadow(color: BentoColors.vaultViolet.opacity(0.12), radius: 8, x: 0, y: 3)
            }
            .buttonStyle(BouncyButtonStyle())
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 6)
            
            List {
                if store.vaultItems.isEmpty {
                    emptyStateView
                } else {
                    ForEach(store.vaultItems) { item in
                        vaultRow(for: item)
                    }
                }
            }
            .listStyle(.plain)
            .scrollContentBackground(.hidden)
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
        }
        .dismissKeyboardOnTap()
        .background(BentoColors.bgPrimary.ignoresSafeArea())
        .alert(
            langManager.tr("确认删除此密码记录？", "確定刪除此密碼記錄？", "Delete Password?", "このパスワードを削除しますか？", "이 비밀번호를 삭제하시겠습니까?", "¿Eliminar contraseña?", "Supprimer ce mot de passe ?", "Passwort löschen?"),
            isPresented: Binding(
                get: { itemToDelete != nil },
                set: { if !$0 { itemToDelete = nil } }
            ),
            presenting: itemToDelete
        ) { item in
            Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                withAnimation(.spring()) {
                    store.deleteVaultItem(id: item.id)
                }
                itemToDelete = nil
            }
            Button(langManager.localized(.cancel), role: .cancel) {
                itemToDelete = nil
            }
        } message: { item in
            Text(langManager.tr("确定要删除「\(item.title)」的密码记录吗？此操作无法撤销。", "確定要刪除「\(item.title)」的密碼記錄嗎？此操作無法復原。", "Are you sure you want to delete \"\(item.title)\"?", "「\(item.title)」を削除しますか？元に戻せません。", "\"\(item.title)\" 항목을 삭제하시겠습니까? 복구할 수 없습니다.", "¿Seguro que quieres eliminar \"\(item.title)\"?", "Voulez-vous vraiment supprimer « \(item.title) » ?", "Möchtest du „\(item.title)“ wirklich löschen?"))
        }
        .overlay(
            VStack {
                if let msg = toastMessage {
                    Text(msg)
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .foregroundColor(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(Color.black.opacity(0.85))
                        .clipShape(Capsule())
                        .padding(.top, 12)
                }
                Spacer()
            }
            .animation(.spring(), value: toastMessage)
        )
        .sheet(isPresented: $isShowingAddSheet) {
            AddVaultSheet()
        }
        .sheet(item: $editingItem) { item in
            EditVaultSheet(item: item)
        }
        .sheet(item: $largeDisplayItem) { item in
            VaultLargeDisplaySheet(item: item)
        }
    }
    
    @ViewBuilder
    private func vaultRow(for item: VaultItem) -> some View {
        VaultItemCardRow(
            item: item,
            onCopy: { text in
                UIPasteboard.general.string = text
                showToast(langManager.tr("已复制", "已複製", "Copied", "コピーしました", "복사됨", "Copiado", "Copié", "Kopiert"))
                HapticManager.shared.notification(.success)
            },
            onEdit: {
                editingItem = item
            },
            onLargeDisplay: {
                largeDisplayItem = item
            }
        )
        .listRowBackground(Color.clear)
        .listRowSeparator(.hidden)
        .listRowInsets(EdgeInsets(top: 5, leading: 16, bottom: 5, trailing: 16))
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button(role: .destructive) {
                itemToDelete = item
            } label: {
                Label(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
            }
        }
        .swipeActions(edge: .leading) {
            Button {
                editingItem = item
            } label: {
                Label(langManager.tr("修改", "修改", "Edit", "編集", "수정", "Editar", "Modifier", "Bearbeiten"), systemImage: "pencil")
            }
            .tint(BentoColors.vaultViolet)
        }
        .contextMenu {
            vaultRowContextMenu(for: item)
        }
    }
    
    @ViewBuilder
    private var emptyStateView: some View {
        Button(action: {
            isShowingAddSheet = true
            HapticManager.shared.impact(.light)
        }) {
            VStack(spacing: 14) {
                Image(systemName: "lock.shield")
                    .font(.system(size: 42))
                    .foregroundColor(BentoColors.vaultViolet.opacity(0.65))
                    .padding(.top, 60)
                
                Text(langManager.tr("钥匙密码已妥善安放 🔒", "鑰匙密碼已妥善安放 🔒", "All Passwords Secured 🔒", "パスワードは安全に保管中です 🔒", "비밀번호가 안전하게 보관됨 🔒", "Contraseñas seguras 🔒", "Mots de passe sécurisés 🔒", "Alle Passwörter sicher verwahrt 🔒"))
                    .font(.system(size: 15, weight: .bold, design: .rounded))
                    .foregroundColor(.primary.opacity(0.8))
                
                Text(langManager.tr("轻点上方栏目，安全记录您的账号与密码 ✨", "輕點上方欄位，安全記錄您的帳號與密碼 ✨", "Tap the bar above to add a password ✨", "上のバーをタップしてパスワードを安全に保存 ✨", "위 입력란을 눌러 계정과 비밀번호를 안전하게 저장하세요 ✨", "Toca arriba para añadir una contraseña ✨", "Appuyez ci-dessus pour ajouter un mot de passe ✨", "Tippe oben, um ein Passwort sicher zu speichern ✨"))
                    .font(.system(size: 13, design: .rounded))
                    .foregroundColor(.secondary)
                    .multilineTextAlignment(.center)
            }
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .listRowBackground(Color.clear)
        .listRowSeparator(.hidden)
    }
    
    @ViewBuilder
    private func vaultRowContextMenu(for item: VaultItem) -> some View {
        Button(action: {
            UIPasteboard.general.string = item.secretValue
            showToast(langManager.tr("已复制", "已複製", "Copied", "コピーしました", "복사됨", "Copiado", "Copié", "Kopiert"))
            HapticManager.shared.notification(.success)
        }) {
            Label(langManager.tr("复制密码", "複製密碼", "Copy Password", "パスワードをコピー", "비밀번호 복사", "Copiar contraseña", "Copier le mot de passe", "Passwort kopieren"), systemImage: "doc.on.doc")
        }
        
        Button(action: {
            editingItem = item
        }) {
            Label(langManager.tr("修改", "修改", "Edit", "編集", "수정", "Editar", "Modifier", "Bearbeiten"), systemImage: "pencil")
        }
        
        Button(role: .destructive, action: {
            itemToDelete = item
        }) {
            Label(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
        }
    }
    
    private func showToast(_ message: String) {
        toastMessage = message
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            if toastMessage == message { toastMessage = nil }
        }
    }
}

// MARK: - 极简密码卡片 (默认闭眼隐藏，支持睁眼/闭眼切换，主题/密码/备注支持自动换行)
struct VaultItemCardRow: View {
    @ObservedObject var store = DataStore.shared
    @State var item: VaultItem
    @State private var isRevealed: Bool = false
    var onCopy: (String) -> Void
    var onEdit: () -> Void
    var onLargeDisplay: () -> Void
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .top, spacing: 6) {
                Text(item.title)
                    .font(.system(size: 15, weight: .bold, design: .rounded))
                    .fixedSize(horizontal: false, vertical: true)
                
                Spacer()
                
                Button(action: onEdit) {
                    Image(systemName: "pencil")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(.secondary)
                        .padding(4)
                }
                .buttonStyle(.plain)
            }
            
            if !item.accountOrKey.isEmpty {
                Text(item.accountOrKey)
                    .font(.system(size: 12, weight: .medium, design: .rounded))
                    .foregroundColor(.secondary)
                    .fixedSize(horizontal: false, vertical: true)
            }
            
            // 密码框 (默认隐藏，支持睁闭眼切换与放大展示，密码支持自动换行)
            HStack(alignment: .center, spacing: 10) {
                Text(isRevealed ? item.secretValue : "••••••••")
                    .font(.system(size: 16, weight: .bold, design: .monospaced))
                    .foregroundColor(isRevealed ? .primary : .secondary)
                    .fixedSize(horizontal: false, vertical: true)
                    .lineLimit(nil)
                
                Spacer()
                
                // 睁眼/闭眼切换按键
                Button(action: {
                    withAnimation(.easeInOut(duration: 0.15)) {
                        isRevealed.toggle()
                        HapticManager.shared.selection()
                    }
                }) {
                    Image(systemName: isRevealed ? "eye.fill" : "eye.slash.fill")
                        .font(.system(size: 14))
                        .foregroundColor(isRevealed ? BentoColors.vaultViolet : .secondary)
                        .padding(4)
                }
                .buttonStyle(.plain)
                
                // 复制按键
                Button(action: { onCopy(item.secretValue) }) {
                    Image(systemName: "doc.on.doc.fill")
                        .font(.system(size: 13))
                        .foregroundColor(BentoColors.vaultViolet)
                        .padding(4)
                }
                .buttonStyle(.plain)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(BentoColors.bgCard)
            .clipShape(RoundedRectangle(cornerRadius: 10))
            .onTapGesture {
                onLargeDisplay()
            }
            
            // 备注栏 (有备注时优雅呈现，支持自动折行)
            if !item.notes.isEmpty {
                Text(item.notes)
                    .font(.system(size: 13, weight: .regular, design: .rounded))
                    .foregroundColor(.secondary)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 2)
            }
        }
        .padding(14)
        .background(BentoColors.bgSecondary)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

// MARK: - 专属密码录入弹窗 (AddVaultSheet)
struct AddVaultSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    @State private var titleText: String = ""
    @State private var vaultSecret: String = ""
    @State private var notesText: String = ""
    
    var isSubmitDisabled: Bool {
        titleText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ||
        vaultSecret.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }
    
    var body: some View {
        NavigationStack {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 14) {
                    // 主题 (支持自动换行)
                    VStack(alignment: .leading, spacing: 6) {
                        Text(langManager.tr("主题", "主題", "Subject", "件名", "제목", "Asunto", "Objet", "Betreff"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(.secondary)
                        
                        TextField(
                            langManager.tr("如: 门锁 / WiFi / 证件", "如: 門鎖 / WiFi / 證件", "e.g. Door Lock / WiFi / ID", "例: 玄関ロック / Wi-Fi / 証明書", "예: 도어락 / WiFi / 신분증", "ej. Cerradura / Wi-Fi / DNI", "ex. Serrure / Wi-Fi / Passeport", "z. B. Türschloss / WLAN / Ausweis"),
                            text: $titleText,
                            axis: .vertical
                        )
                        .lineLimit(1...4)
                        .font(.system(size: 15, weight: .medium, design: .rounded))
                        .padding(11)
                        .background(BentoColors.bgCard)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    
                    // 密码 (支持自动换行)
                    VStack(alignment: .leading, spacing: 6) {
                        Text(langManager.tr("密码 / 密钥", "密碼 / 金鑰", "Secret / Password", "パスワード / 鍵", "비밀번호 / 키", "Clave / contraseña", "Mot de passe / Clé", "Passwort / Schlüssel"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(.secondary)
                        
                        TextField(
                            langManager.tr("如: 081290# / 123456", "如: 081290# / 123456", "e.g. 081290# / 123456", "例: 081290# / 123456", "예: 081290# / 123456", "ej. 081290# / 123456", "ex. 081290# / 123456", "z. B. 081290# / 123456"),
                            text: $vaultSecret,
                            axis: .vertical
                        )
                        .lineLimit(1...4)
                        .font(.system(size: 15, weight: .bold, design: .monospaced))
                        .padding(11)
                        .background(BentoColors.bgCard)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    
                    // 备注栏 (支持多行自动换行)
                    VStack(alignment: .leading, spacing: 6) {
                        Text(langManager.tr("备注", "備註", "Notes", "メモ", "메모", "Notas", "Notes", "Notizen"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(.secondary)
                        
                        TextField(
                            langManager.tr("如: 备忘说明、使用提示或重置方法...", "如: 備忘說明、使用提示或重設方法...", "e.g. Additional remarks, usage hints...", "例: 補足メモ、ヒント、リセット方法...", "예: 추가 메모, 사용 팁 또는 초기화 방법...", "ej. Notas adicionales, consejos de uso...", "ex. Remarques, astuces d'utilisation...", "z. B. Hinweise oder Rücksetz-Tipps..."),
                            text: $notesText,
                            axis: .vertical
                        )
                        .lineLimit(2...6)
                        .font(.system(size: 14, weight: .medium, design: .rounded))
                        .padding(11)
                        .background(BentoColors.bgCard)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    
                    // 存入按键
                    Button(action: {
                        let item = VaultItem(
                            title: titleText.trimmingCharacters(in: .whitespacesAndNewlines),
                            category: .custom,
                            secretValue: vaultSecret.trimmingCharacters(in: .whitespacesAndNewlines),
                            notes: notesText.trimmingCharacters(in: .whitespacesAndNewlines)
                        )
                        store.addVaultItem(item)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }) {
                        Text(langManager.localized(.save))
                            .font(.system(size: 16, weight: .heavy, design: .rounded))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 13)
                            .background(
                                isSubmitDisabled ? Color.gray.opacity(0.25) : BentoColors.vaultViolet
                            )
                            .foregroundColor(.white)
                            .clipShape(Capsule())
                            .shadow(color: isSubmitDisabled ? .clear : BentoColors.vaultViolet.opacity(0.35), radius: 8, y: 4)
                    }
                    .disabled(isSubmitDisabled)
                    .bouncyTap()
                    .padding(.top, 6)
                }
                .padding(16)
                .background(BentoColors.bgSecondary)
                .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .padding(.horizontal, 16)
                .padding(.top, 14)
            }
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .background(BentoColors.bgPrimary.ignoresSafeArea())
            .navigationTitle(langManager.tr("新建密码", "新增密碼", "New Secret", "新規パスワード", "새 비밀번호", "Nueva contraseña", "Nouveau mot de passe", "Neues Passwort"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
            }
        }
    }
}

// MARK: - 修改密码弹窗 (支持主题/密码/备注多行自动换行)
struct EditVaultSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @ObservedObject var authManager = BiometricAuthManager.shared
    @State var item: VaultItem
    
    var body: some View {
        NavigationStack {
            Form {
                Section(header: Text(langManager.tr("主题与密码", "主題與密碼", "Subject & Secret", "件名とパスワード", "제목 및 비밀번호", "Asunto y clave", "Objet et secret", "Betreff & Passwort")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    TextField(langManager.tr("主题", "主題", "Subject", "件名", "제목", "Asunto", "Objet", "Betreff"), text: $item.title, axis: .vertical)
                        .lineLimit(1...4)
                    TextField(langManager.tr("密码", "密碼", "Secret", "パスワード", "비밀번호", "Contraseña", "Secret", "Passwort"), text: $item.secretValue, axis: .vertical)
                        .lineLimit(1...4)
                }
                
                Section(header: Text(langManager.tr("备注", "備註", "Notes", "メモ", "메모", "Notas", "Notes", "Notizen")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    TextField(langManager.tr("备注说明...", "備註說明...", "Additional notes...", "追加メモ...", "추가 메모...", "Notas adicionales...", "Notes supplémentaires...", "Zusätzliche Notizen..."), text: $item.notes, axis: .vertical)
                        .lineLimit(2...6)
                }
                
                Section {
                    Button(role: .destructive) {
                        store.deleteVaultItem(id: item.id)
                        dismiss()
                    } label: {
                        HStack {
                            Spacer()
                            Text(langManager.tr("删除此项", "刪除此項", "Delete Secret", "削除する", "항목 삭제", "Eliminar contraseña", "Supprimer", "Eintrag löschen"))
                            Spacer()
                        }
                    }
                }
            }
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .navigationTitle(langManager.tr("修改密码", "修改密碼", "Edit Secret", "パスワードを編集", "비밀번호 수정", "Editar contraseña", "Modifier le mot de passe", "Passwort bearbeiten"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.save)) {
                        var updated = item
                        updated.title = item.title.trimmingCharacters(in: .whitespacesAndNewlines)
                        updated.secretValue = item.secretValue.trimmingCharacters(in: .whitespacesAndNewlines)
                        updated.notes = item.notes.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !updated.title.isEmpty, !updated.secretValue.isEmpty else { return }
                        store.updateVaultItem(updated)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }
                    .disabled(
                        item.title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ||
                        item.secretValue.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
                    )
                }
            }
        }
    }
}

// MARK: - 大字查看
struct VaultLargeDisplaySheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var langManager = AppLanguageManager.shared
    let item: VaultItem
    
    var body: some View {
        NavigationStack {
            VStack(spacing: 16) {
                Spacer()
                
                Text(item.title)
                    .font(.system(size: 18, weight: .bold, design: .rounded))
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.horizontal, 20)
                
                Text(item.secretValue)
                    .font(.system(size: 30, weight: .heavy, design: .monospaced))
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(20)
                    .frame(maxWidth: .infinity)
                    .background(BentoColors.vaultViolet.opacity(0.12))
                    .clipShape(RoundedRectangle(cornerRadius: 20))
                    .padding(.horizontal, 20)
                
                if !item.notes.isEmpty {
                    Text(item.notes)
                        .font(.system(size: 14, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                        .multilineTextAlignment(.center)
                        .fixedSize(horizontal: false, vertical: true)
                        .padding(.horizontal, 24)
                }
                
                Button(action: {
                    UIPasteboard.general.string = item.secretValue
                    HapticManager.shared.notification(.success)
                    dismiss()
                }) {
                    Text(langManager.tr("复制", "複製", "Copy", "コピー", "복사", "Copiar", "Copier", "Kopieren"))
                        .font(.system(size: 15, weight: .bold, design: .rounded))
                        .padding(.horizontal, 28)
                        .padding(.vertical, 10)
                        .background(BentoColors.vaultViolet)
                        .foregroundColor(.white)
                        .clipShape(Capsule())
                }
                .bouncyTap()
                
                Spacer()
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.tr("关闭", "關閉", "Close", "閉じる", "닫기", "Cerrar", "Fermer", "Schließen")) { dismiss() }
                }
            }
        }
    }
}