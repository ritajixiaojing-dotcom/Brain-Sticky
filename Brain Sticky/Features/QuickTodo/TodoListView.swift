//
//  TodoListView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI

public struct TodoListView: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State private var filterMode: TodoFilter = .all
    @State private var newTodoText: String = ""
    @State private var selectedPriority: TodoPriority = .urgent
    @State private var quickMinutes: Int? = 15
    @State private var customMinutes: Int? = nil
    @State private var isShowingCustomMinutesAlert: Bool = false
    @State private var customMinutesInput: String = ""
    @State private var editingItem: TodoItem? = nil
    
    private var customButtonTitle: String {
        if let custom = customMinutes, quickMinutes == custom {
            return langManager.tr("自定义(\(custom)分)", "自訂(\(custom)分)", "Custom(\(custom)m)", "カスタム(\(custom)分)", "직접(\(custom)분)", "Pers.(\(custom)m)", "Perso(\(custom)m)", "Eigen(\(custom)m)")
        }
        return langManager.tr("自定义", "自訂", "Custom", "カスタム", "직접 입력", "Personalizado", "Perso", "Eigene")
    }
    
    enum TodoFilter: String, CaseIterable {
        case all = "全部"
        case urgent = "紧急"
        case normal = "日常"
        case someday = "随缘"
        
        func title(lang: AppLanguage) -> String {
            switch self {
            case .all: return lang.pick("全部", "全部", "All", "すべて", "전체", "Todo", "Tout", "Alle")
            case .urgent: return lang.pick("紧急", "緊急", "Urgent", "緊急", "긴급", "Urgente", "Urgent", "Dringend")
            case .normal: return lang == .chinese ? "日常" : lang.pick("普通", "普通", "Normal", "通常", "보통", "Normal", "Normal", "Normal")
            case .someday: return lang.pick("随缘", "隨緣", "Someday", "いつか", "언젠가", "Algún día", "Un jour", "Irgendwann")
            }
        }
    }
    
    var filteredTodos: [TodoItem] {
        store.todos.filter { item in
            switch filterMode {
            case .all: return true
            case .urgent: return item.priority == .urgent
            case .normal: return item.priority == .normal
            case .someday: return item.priority == .someday
            }
        }
    }
    
    @State private var itemToDelete: TodoItem? = nil
    @State private var isShowingDeleteAlert: Bool = false
    
    public var body: some View {
        VStack(spacing: 0) {
            // MARK: - 快速添加
            VStack(spacing: 8) {
                HStack(spacing: 8) {
                    Image(systemName: "bolt.horizontal.fill")
                        .foregroundColor(BentoColors.urgentCoral)
                        .font(.system(size: 14, weight: .bold))
                    
                    TextField(
                        langManager.tr("待办 (如: 关火、取快递，支持换行)...", "待辦 (如: 關火、取快遞，支援換行)...", "Todo (e.g. Turn off stove, parcel)...", "Todo（例: 火を止める、荷物受取）...", "할 일 (예: 불 끄기, 택배 찾기)...", "Tarea (ej. apagar estufa, recoger paquete)...", "Tâche (ex. éteindre gaz, colis)...", "Aufgabe (z. B. Herd aus, Paket abholen)..."),
                        text: $newTodoText,
                        axis: .vertical
                    )
                    .lineLimit(1...4)
                    .font(.system(size: 14, weight: .medium, design: .rounded))
                    .submitLabel(.done)
                    .onSubmit(addQuickTodo)
                    .onChange(of: newTodoText) { oldValue, newValue in
                        if newValue.contains("\n") {
                            let lines = newValue.components(separatedBy: .newlines)
                                .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
                                .filter { !$0.isEmpty }
                            
                            if lines.count > 1 {
                                newTodoText = ""
                                for line in lines {
                                    let item = TodoItem(
                                        title: line,
                                        priority: selectedPriority,
                                        reminderMinutes: quickMinutes
                                    )
                                    store.addTodo(item)
                                }
                                HapticManager.shared.notification(.success)
                            } else if let single = lines.first {
                                newTodoText = single
                                addQuickTodo()
                            } else {
                                newTodoText = ""
                            }
                        }
                    }
                    
                    if !newTodoText.isEmpty {
                        Button(action: addQuickTodo) {
                            Image(systemName: "arrow.up.circle.fill")
                                .font(.system(size: 22))
                                .foregroundColor(BentoColors.urgentCoral)
                        }
                        .bouncyTap()
                    }
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
                .background(BentoColors.bgSecondary)
                .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                
                // 定时预设 (5分 15分 30分 60分 无限 自定义) 与 优先级选择 (紧急 日常 随缘 保留) - 13pt 不加粗
                let minuteLabels: [(Int?, String)] = [
                    (5, langManager.tr("5分", "5分", "5m", "5分", "5분", "5m", "5m", "5m")),
                    (15, langManager.tr("15分", "15分", "15m", "15分", "15분", "15m", "15m", "15m")),
                    (30, langManager.tr("30分", "30分", "30m", "30分", "30분", "30m", "30m", "30m")),
                    (60, langManager.tr("60分", "60分", "60m", "60分", "60분", "60m", "60m", "60m")),
                    (nil as Int?, langManager.tr("无限", "無限", "No Limit", "無制限", "무제한", "Sin límite", "Illimité", "Ohne Limit"))
                ]
                
                HStack(spacing: 8) {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 6) {
                            ForEach(minuteLabels, id: \.1) { option in
                                let isSelected = (option.0 == nil ? quickMinutes == nil : (quickMinutes == option.0 && (customMinutes == nil || quickMinutes != customMinutes)))
                                Button(action: {
                                    quickMinutes = option.0
                                    HapticManager.shared.selection()
                                }) {
                                    Text(option.1)
                                        .font(.system(size: 13, weight: .medium, design: .rounded))
                                        .padding(.horizontal, 9)
                                        .padding(.vertical, 5)
                                        .background(isSelected ? BentoColors.urgentCoral : BentoColors.bgCard)
                                        .foregroundColor(isSelected ? .white : .secondary)
                                        .clipShape(Capsule())
                                }
                                .bouncyTap(scale: 0.95)
                            }
                            
                            // 自定义
                            let isCustomActive = (customMinutes != nil && quickMinutes == customMinutes)
                            Button(action: {
                                if isCustomActive {
                                    customMinutesInput = "\(customMinutes ?? 45)"
                                    isShowingCustomMinutesAlert = true
                                } else if let custom = customMinutes {
                                    quickMinutes = custom
                                    HapticManager.shared.selection()
                                } else {
                                    customMinutesInput = ""
                                    isShowingCustomMinutesAlert = true
                                }
                            }) {
                                Text(customButtonTitle)
                                    .font(.system(size: 13, weight: .medium, design: .rounded))
                                    .padding(.horizontal, 9)
                                    .padding(.vertical, 5)
                                    .background(isCustomActive ? BentoColors.urgentCoral : BentoColors.bgCard)
                                    .foregroundColor(isCustomActive ? .white : .secondary)
                                    .clipShape(Capsule())
                            }
                            .bouncyTap(scale: 0.95)
                        }
                        .padding(.vertical, 2)
                    }
                    
                    // 右边保留: 紧急 | 日常 | 随缘 (13pt 不加粗)
                    Menu {
                        ForEach(TodoPriority.allCases, id: \.self) { p in
                            Button(action: {
                                selectedPriority = p
                                HapticManager.shared.selection()
                            }) {
                                HStack {
                                    Text(p.localized(lang: langManager.currentLanguage))
                                    if selectedPriority == p {
                                        Image(systemName: "checkmark")
                                    }
                                }
                            }
                        }
                    } label: {
                        HStack(spacing: 4) {
                            Circle()
                                .fill(selectedPriority.color)
                                .frame(width: 6, height: 6)
                            Text(selectedPriority.localized(lang: langManager.currentLanguage))
                                .font(.system(size: 13, weight: .medium, design: .rounded))
                                .foregroundColor(selectedPriority.color)
                            Image(systemName: "chevron.up.chevron.down")
                                .font(.system(size: 9, weight: .medium))
                                .foregroundColor(selectedPriority.color)
                        }
                        .padding(.horizontal, 9)
                        .padding(.vertical, 5)
                        .background(selectedPriority.color.opacity(0.14))
                        .clipShape(Capsule())
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 6)
            .background(BentoColors.bgPrimary)
            
            // MARK: - 状态筛选 (全部 | 紧急 | 日常 | 随缘 | 完成)
            Picker("Filter", selection: $filterMode) {
                ForEach(TodoFilter.allCases, id: \.self) { f in
                    Text(f.title(lang: langManager.currentLanguage)).tag(f)
                }
            }
            .pickerStyle(.segmented)
            .padding(.horizontal, 16)
            .padding(.vertical, 6)
            
            // MARK: - 列表
            List {
                if filteredTodos.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "sparkles")
                            .font(.system(size: 32))
                            .foregroundColor(BentoColors.urgentCoral)
                            .padding(.top, 30)
                        Text(langManager.tr("无待办 🎈", "無待辦 🎈", "No Todos 🎈", "Todo はありません 🎈", "할 일 없음 🎈", "Sin tareas 🎈", "Aucune tâche 🎈", "Keine Aufgaben 🎈"))
                            .font(.system(size: 13, weight: .medium, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                    .frame(maxWidth: .infinity)
                    .listRowBackground(Color.clear)
                } else {
                    ForEach(filteredTodos) { item in
                        TodoItemRow(
                            langManager: langManager,
                            item: item,
                            onToggle: {
                                store.toggleTodo(item)
                            },
                            onEdit: {
                                editingItem = item
                            },
                            onDeleteRequest: {
                                itemToDelete = item
                                isShowingDeleteAlert = true
                            }
                        )
                    }
                }
            }
            .listStyle(.insetGrouped)
            .scrollDismissesKeyboard(.interactively)
        }
        .background(BentoColors.bgPrimary.ignoresSafeArea())
        .navigationTitle(langManager.localized(.todoTitle))
        .navigationBarTitleDisplayMode(.inline)
        .alert(
            langManager.tr("确认删除待办？", "確認刪除待辦？", "Delete Todo?", "Todo を削除しますか？", "할 일을 삭제할까요?", "¿Eliminar tarea?", "Supprimer la tâche ?", "Aufgabe löschen?"),
            isPresented: $isShowingDeleteAlert
        ) {
            Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                if let item = itemToDelete {
                    withAnimation {
                        store.deleteTodo(id: item.id)
                    }
                }
                itemToDelete = nil
            }
            Button(langManager.localized(.cancel), role: .cancel) {
                itemToDelete = nil
            }
        } message: {
            if let item = itemToDelete {
                Text(langManager.tr("确定要删除待办「\(item.title)」吗？", "確定要刪除待辦「\(item.title)」嗎？", "Are you sure you want to delete \"\(item.title)\"?", "「\(item.title)」を削除してもよろしいですか？", "\"\(item.title)\" 할 일을 삭제할까요?", "¿Seguro que quieres eliminar \"\(item.title)\"?", "Voulez-vous vraiment supprimer « \(item.title) » ?", "Möchtest du „\(item.title)“ wirklich löschen?"))
            }
        }
        .alert(
            langManager.tr("自定义提醒时间", "自訂提醒時間", "Custom Reminder Time", "カスタム通知時間", "사용자 지정 알림 시간", "Recordatorio personalizado", "Rappel personnalisé", "Benutzerdefinierter Timer"),
            isPresented: $isShowingCustomMinutesAlert
        ) {
            TextField(
                langManager.tr("输入分钟数 (如 45, 90, 120)", "輸入分鐘數 (如 45, 90, 120)", "Enter minutes (e.g. 45, 90)", "分数を入力 (例: 45, 90)", "분 입력 (예: 45, 90)", "Ingresa minutos (ej. 45, 90)", "Entrez les minutes (ex. 45, 90)", "Minuten eingeben (z. B. 45, 90)"),
                text: $customMinutesInput
            )
            .keyboardType(.numberPad)
            Button(langManager.tr("确定", "確定", "OK", "決定", "확인", "Aceptar", "OK", "OK")) {
                let clean = customMinutesInput.trimmingCharacters(in: .whitespacesAndNewlines)
                if let mins = Int(clean), mins > 0 {
                    customMinutes = mins
                    quickMinutes = mins
                    HapticManager.shared.notification(.success)
                }
            }
            Button(langManager.localized(.cancel), role: .cancel) {}
        } message: {
            Text(langManager.tr("请输入多少分钟后通过通知提醒您", "請輸入多少分鐘後透過通知提醒您", "Please enter the number of minutes until you are reminded", "何分後に通知で知らせるか入力してください", "몇 분 후에 알림을 받을지 입력하세요", "Ingresa los minutos para recibir la notificación", "Indiquez dans combien de minutes vous rappeler", "Bitte gib an, in wie vielen Minuten erinnert wird"))
        }
        .sheet(item: $editingItem) { item in
            EditTodoSheet(item: item)
        }
    }
    
    private func addQuickTodo() {
        let text = newTodoText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        
        let item = TodoItem(
            title: text,
            priority: selectedPriority,
            reminderMinutes: quickMinutes
        )
        store.addTodo(item)
        newTodoText = ""
    }
}

// MARK: - Todo Item Row
struct TodoItemRow: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager: AppLanguageManager
    let item: TodoItem
    let onToggle: () -> Void
    let onEdit: () -> Void
    let onDeleteRequest: () -> Void
    
    var body: some View {
        HStack(spacing: 10) {
            Button(action: {
                withAnimation(.spring()) {
                    onToggle()
                }
            }) {
                Image(systemName: item.isCompleted ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 20))
                    .foregroundColor(item.isCompleted ? BentoColors.groceryMint : (item.priority == .urgent ? BentoColors.urgentCoral : .secondary))
            }
            .buttonStyle(.plain)
            
            VStack(alignment: .leading, spacing: 2) {
                Text(item.title)
                    .font(.system(size: 14, weight: .medium, design: .rounded))
                    .strikethrough(item.isCompleted, color: .secondary)
                    .foregroundColor(item.isCompleted ? .secondary : .primary)
                    .fixedSize(horizontal: false, vertical: true)
                
                if let mins = item.reminderMinutes {
                    let targetDate = item.createdAt.addingTimeInterval(Double(mins * 60))
                    let isExpired = Date() >= targetDate && !item.isCompleted
                    
                    HStack(spacing: 3) {
                        Image(systemName: isExpired ? "bell.badge.fill" : "alarm.fill")
                            .font(.system(size: 9))
                        Text(isExpired ? langManager.tr("已到期 📳", "已到期 📳", "Time's up 📳", "時間です 📳", "시간 만료 📳", "Tiempo cumplido 📳", "Temps écoulé 📳", "Zeit abgelaufen 📳") : langManager.tr("\(mins)分后 📳", "\(mins)分後 📳", "\(mins)m 📳", "\(mins)分後 📳", "\(mins)분 후 📳", "En \(mins)m 📳", "Dans \(mins)m 📳", "In \(mins)m 📳"))
                            .font(.system(size: 10, weight: .bold, design: .rounded))
                    }
                    .foregroundColor(isExpired ? BentoColors.urgentCoral : .orange)
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background((isExpired ? BentoColors.urgentCoral : Color.orange).opacity(0.12))
                    .clipShape(Capsule())
                }
            }
            
            Spacer()
            
            // ⚡ 帮我办 / 分享给别人 (支持微信 / WhatsApp)
            Button(action: {
                ShareManager.shareText("⚡【请你帮我办件事】\n\(item.title)\n\n拜托啦！谢谢你～\n— 来自 脑雾收集站 (Brain Sticky)", title: "⚡ 帮我办待办事项")
            }) {
                Image(systemName: "square.and.arrow.up")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundColor(BentoColors.urgentCoral)
                    .padding(4)
            }
            .buttonStyle(.plain)
            
            Button(action: onEdit) {
                Image(systemName: "pencil")
                    .font(.system(size: 12))
                    .foregroundColor(.secondary)
                    .padding(4)
            }
            .buttonStyle(.plain)
        }
        .padding(.vertical, 3)
        .contentShape(Rectangle())
        .onTapGesture {
            onEdit()
        }
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button(role: .destructive) {
                onDeleteRequest()
            } label: {
                Label(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
            }
        }
    }
}

// MARK: - 专属待办录入弹窗 (AddTodoSheet)
struct AddTodoSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    @State private var title: String = ""
    @State private var selectedPriority: TodoPriority = .urgent
    @State private var reminderMinutes: Int? = 15
    @State private var customMinutes: Int? = nil
    @State private var isShowingCustomMinutesAlert: Bool = false
    @State private var customMinutesInput: String = ""
    
    private var customButtonTitle: String {
        if let custom = customMinutes, reminderMinutes == custom {
            return langManager.tr("自定义(\(custom)分)", "自訂(\(custom)分)", "Custom(\(custom)m)", "カスタム(\(custom)分)", "직접(\(custom)분)", "Pers.(\(custom)m)", "Perso(\(custom)m)", "Eigen(\(custom)m)")
        }
        return langManager.tr("自定义", "自訂", "Custom", "カスタム", "직접 입력", "Personalizado", "Perso", "Eigene")
    }
    
    var isSubmitDisabled: Bool {
        title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }
    
    var body: some View {
        NavigationStack {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 14) {
                    VStack(alignment: .leading, spacing: 14) {
                        // 待办内容
                        VStack(alignment: .leading, spacing: 6) {
                            Text(langManager.tr("待办内容", "待辦內容", "Todo Details", "Todo の詳細", "할 일 내용", "Detalles de la tarea", "Détails de la tâche", "Aufgabendetails"))
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.secondary)
                            
                            TextField(
                                langManager.tr("如: 关火、取快递、提交方案...", "如: 關火、取快遞、提交方案...", "e.g. Turn off stove, pick up parcel...", "例: 火を止める、荷物受取、資料提出...", "예: 가스불 끄기, 택배 수령, 보고서 제출...", "ej. Apagar estufa, recoger paquete...", "ex. Éteindre le feu, récupérer un colis...", "z. B. Herd ausmachen, Paket abholen..."),
                                text: $title,
                                axis: .vertical
                            )
                            .lineLimit(1...4)
                            .font(.system(size: 15, weight: .medium, design: .rounded))
                            .submitLabel(.done)
                            .onChange(of: title) { _, newValue in
                                if newValue.contains("\n") {
                                    title = newValue.replacingOccurrences(of: "\n", with: " ")
                                }
                            }
                            .padding(11)
                            .background(BentoColors.bgCard)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                        }
                        
                        // 优先级 (紧急 | 日常 | 随缘) - 字体变大
                        VStack(alignment: .leading, spacing: 6) {
                            Text(langManager.tr("优先级", "優先級", "Priority", "優先度", "우선순위", "Prioridad", "Priorité", "Priorität"))
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.secondary)
                            
                            HStack(spacing: 8) {
                                ForEach(TodoPriority.allCases, id: \.self) { priority in
                                    Button(action: {
                                        selectedPriority = priority
                                        HapticManager.shared.selection()
                                    }) {
                                        Text(priority.localized(lang: langManager.currentLanguage))
                                            .font(.system(size: 15, weight: .bold, design: .rounded))
                                            .frame(maxWidth: .infinity)
                                            .padding(.vertical, 8)
                                            .background(selectedPriority == priority ? priority.color : BentoColors.bgCard)
                                            .foregroundColor(selectedPriority == priority ? .white : .primary)
                                            .clipShape(RoundedRectangle(cornerRadius: 10))
                                    }
                                    .bouncyTap(scale: 0.96)
                                }
                            }
                        }
                        
                        // 提醒定时 (5分 15分 30分 60分 无限 自定义) - 字体变大
                        VStack(alignment: .leading, spacing: 6) {
                            Text(langManager.tr("提醒定时", "提醒定時", "Reminder Timer", "タイマー通知", "알림 타이머", "Temporizador", "Minuteur de rappel", "Erinnerungs-Timer"))
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.secondary)
                            
                            let minuteOptions: [(Int?, String)] = [
                                (5, langManager.tr("5分", "5分", "5m", "5分", "5분", "5m", "5m", "5m")),
                                (15, langManager.tr("15分", "15分", "15m", "15分", "15분", "15m", "15m", "15m")),
                                (30, langManager.tr("30分", "30分", "30m", "30分", "30분", "30m", "30m", "30m")),
                                (60, langManager.tr("60分", "60分", "60m", "60分", "60분", "60m", "60m", "60m")),
                                (nil as Int?, langManager.tr("无限", "無限", "No Limit", "無制限", "무제한", "Sin límite", "Illimité", "Ohne Limit"))
                            ]
                            
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 6) {
                                    ForEach(minuteOptions, id: \.1) { option in
                                        let isSelected = (option.0 == nil ? reminderMinutes == nil : (reminderMinutes == option.0 && (customMinutes == nil || reminderMinutes != customMinutes)))
                                        Button(action: {
                                            reminderMinutes = option.0
                                            HapticManager.shared.selection()
                                        }) {
                                            Text(option.1)
                                                .font(.system(size: 13, weight: .medium, design: .rounded))
                                                .padding(.horizontal, 9)
                                                .padding(.vertical, 6)
                                                .background(isSelected ? BentoColors.urgentCoral : BentoColors.bgCard)
                                                .foregroundColor(isSelected ? .white : .primary)
                                                .clipShape(RoundedRectangle(cornerRadius: 8))
                                        }
                                        .bouncyTap(scale: 0.96)
                                    }
                                    
                                    // 自定义
                                    let isCustomActive = (customMinutes != nil && reminderMinutes == customMinutes)
                                    Button(action: {
                                        if isCustomActive {
                                            customMinutesInput = "\(customMinutes ?? 45)"
                                            isShowingCustomMinutesAlert = true
                                        } else if let custom = customMinutes {
                                            reminderMinutes = custom
                                            HapticManager.shared.selection()
                                        } else {
                                            customMinutesInput = ""
                                            isShowingCustomMinutesAlert = true
                                        }
                                    }) {
                                        Text(customButtonTitle)
                                            .font(.system(size: 13, weight: .medium, design: .rounded))
                                            .padding(.horizontal, 9)
                                            .padding(.vertical, 6)
                                            .background(isCustomActive ? BentoColors.urgentCoral : BentoColors.bgCard)
                                            .foregroundColor(isCustomActive ? .white : .primary)
                                            .clipShape(RoundedRectangle(cornerRadius: 8))
                                    }
                                    .bouncyTap(scale: 0.96)
                                }
                                .padding(.vertical, 2)
                            }
                        }
                    }
                    .padding(16)
                    .background(BentoColors.bgSecondary)
                    .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                    .padding(.horizontal, 16)
                    .padding(.top, 10)
                    
                    // 保存按键
                    Button(action: {
                        let item = TodoItem(
                            title: title.trimmingCharacters(in: .whitespacesAndNewlines),
                            priority: selectedPriority,
                            reminderMinutes: reminderMinutes
                        )
                        store.addTodo(item)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }) {
                        Text(langManager.localized(.save))
                            .font(.system(size: 16, weight: .heavy, design: .rounded))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 13)
                            .background(
                                isSubmitDisabled ? Color.gray.opacity(0.25) : BentoColors.urgentCoral
                            )
                            .foregroundColor(.white)
                            .clipShape(Capsule())
                            .shadow(color: isSubmitDisabled ? .clear : BentoColors.urgentCoral.opacity(0.35), radius: 8, y: 4)
                    }
                    .disabled(isSubmitDisabled)
                    .bouncyTap()
                    .padding(.horizontal, 16)
                    .padding(.top, 4)
                    .padding(.bottom, 20)
                }
            }
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .background(BentoColors.bgPrimary.ignoresSafeArea())
            .navigationTitle(langManager.tr("新建待办", "新增待辦", "New Todo", "新規 Todo", "새 할 일", "Nueva tarea", "Nouvelle tâche", "Neue Aufgabe"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                        .font(.system(size: 15, weight: .medium))
                }
            }
            .alert(
                langManager.tr("自定义提醒时间", "自訂提醒時間", "Custom Reminder Time", "カスタム通知時間", "사용자 지정 알림 시간", "Recordatorio personalizado", "Rappel personnalisé", "Benutzerdefinierter Timer"),
                isPresented: $isShowingCustomMinutesAlert
            ) {
                TextField(
                    langManager.tr("输入分钟数 (如 45, 90, 120)", "輸入分鐘數 (如 45, 90, 120)", "Enter minutes (e.g. 45, 90)", "分数を入力 (例: 45, 90)", "분 입력 (예: 45, 90)", "Ingresa minutos (ej. 45, 90)", "Entrez les minutes (ex. 45, 90)", "Minuten eingeben (z. B. 45, 90)"),
                    text: $customMinutesInput
                )
                .keyboardType(.numberPad)
                Button(langManager.tr("确定", "確定", "OK", "決定", "확인", "Aceptar", "OK", "OK")) {
                    let clean = customMinutesInput.trimmingCharacters(in: .whitespacesAndNewlines)
                    if let mins = Int(clean), mins > 0 {
                        customMinutes = mins
                        reminderMinutes = mins
                        HapticManager.shared.notification(.success)
                    }
                }
                Button(langManager.localized(.cancel), role: .cancel) {}
            } message: {
                Text(langManager.tr("请输入多少分钟后通过通知提醒您", "請輸入多少分鐘後透過通知提醒您", "Please enter the number of minutes until you are reminded", "何分後に通知で知らせるか入力してください", "몇 분 후에 알림을 받을지 입력하세요", "Ingresa los minutos para recibir la notificación", "Indiquez dans combien de minutes vous rappeler", "Bitte gib an, in wie vielen Minuten erinnert wird"))
            }
        }
    }
}

// MARK: - Edit Todo Sheet
struct EditTodoSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State var item: TodoItem
    @State private var isShowingDeleteConfirm: Bool = false
    
    private func reminderText(for mins: Int?) -> String {
        guard let mins = mins else {
            return langManager.tr("无提醒", "無提醒", "No reminder", "通知なし", "알림 없음", "Sin recordatorio", "Aucun rappel", "Keine Erinnerung")
        }
        switch mins {
        case 5: return langManager.tr("5分钟后", "5分鐘後", "In 5 min", "5分後", "5분 후", "En 5 min", "Dans 5 min", "In 5 Min.")
        case 15: return langManager.tr("15分钟后", "15分鐘後", "In 15 min", "15分後", "15분 후", "En 15 min", "Dans 15 min", "In 15 Min.")
        case 30: return langManager.tr("30分钟后", "30分鐘後", "In 30 min", "30分後", "30분 후", "En 30 min", "Dans 30 min", "In 30 Min.")
        case 60: return langManager.tr("1小时后", "1小時後", "In 1 hour", "1時間後", "1시간 후", "En 1 h", "Dans 1 h", "In 1 Std.")
        case 120: return langManager.tr("2小时后", "2小時後", "In 2 hours", "2時間後", "2시간 후", "En 2 h", "Dans 2 h", "In 2 Std.")
        case 480: return langManager.tr("今晚", "今晚", "Tonight", "今夜", "오늘 밤", "Esta noche", "Ce soir", "Heute Abend")
        case 1440: return langManager.tr("明天", "明天", "Tomorrow", "明日", "내일", "Mañana", "Demain", "Morgen")
        default: return langManager.tr("\(mins)分钟后", "\(mins)分鐘後", "In \(mins) min", "\(mins)分後", "\(mins)분 후", "En \(mins) min", "Dans \(mins) min", "In \(mins) Min.")
        }
    }
    
    var body: some View {
        NavigationStack {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 16) {
                    // 内容编辑卡片
                    VStack(alignment: .leading, spacing: 8) {
                        Text(langManager.tr("待办内容", "待辦內容", "Todo text", "Todo の内容", "할 일 내용", "Contenido", "Texte de la tâche", "Aufgabentext"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(.secondary)
                        
                        TextField(
                            langManager.tr("待办内容...", "待辦內容...", "Todo text...", "Todo を入力...", "할 일 입력...", "Escribe la tarea...", "Écrire la tâche...", "Aufgabe eingeben..."),
                            text: $item.title,
                            axis: .vertical
                        )
                        .lineLimit(1...4)
                        .font(.system(size: 15, weight: .medium, design: .rounded))
                        .submitLabel(.done)
                        .onChange(of: item.title) { _, newValue in
                            if newValue.contains("\n") {
                                item.title = newValue.replacingOccurrences(of: "\n", with: " ")
                            }
                        }
                        .padding(12)
                        .background(BentoColors.bgCard)
                        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                    }
                    .padding(14)
                    .background(BentoColors.bgSecondary)
                    .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
                    
                    // 属性选择卡片 (下拉菜单)
                    VStack(spacing: 12) {
                        // 优先级下拉菜单
                        HStack {
                            Label(
                                langManager.tr("优先级", "優先級", "Priority", "優先度", "우선순위", "Prioridad", "Priorité", "Priorität"),
                                systemImage: "flag.fill"
                            )
                            .font(.system(size: 14, weight: .semibold, design: .rounded))
                            .foregroundColor(.primary)
                            
                            Spacer()
                            
                            Menu {
                                ForEach(TodoPriority.allCases, id: \.self) { p in
                                    Button {
                                        item.priority = p
                                        HapticManager.shared.selection()
                                    } label: {
                                        HStack {
                                            Text(p.localized(lang: langManager.currentLanguage))
                                            if item.priority == p {
                                                Image(systemName: "checkmark")
                                            }
                                        }
                                    }
                                }
                            } label: {
                                HStack(spacing: 6) {
                                    Circle()
                                        .fill(item.priority.color)
                                        .frame(width: 8, height: 8)
                                    Text(item.priority.localized(lang: langManager.currentLanguage))
                                        .font(.system(size: 14, weight: .bold, design: .rounded))
                                        .foregroundColor(item.priority.color)
                                    Image(systemName: "chevron.up.chevron.down")
                                        .font(.system(size: 11, weight: .bold))
                                        .foregroundColor(.secondary)
                                }
                                .padding(.horizontal, 12)
                                .padding(.vertical, 8)
                                .background(item.priority.color.opacity(0.12))
                                .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                            }
                        }
                        
                        Divider()
                            .padding(.vertical, 2)
                        
                        // 提醒时间下拉菜单
                        HStack {
                            Label(
                                langManager.tr("提醒时间", "提醒時間", "Reminder", "通知時刻", "알림 시간", "Recordatorio", "Rappel", "Erinnerung"),
                                systemImage: "bell.fill"
                            )
                            .font(.system(size: 14, weight: .semibold, design: .rounded))
                            .foregroundColor(.primary)
                            
                            Spacer()
                            
                            Menu {
                                let options: [(Int?, String)] = [
                                    (nil, langManager.tr("无提醒", "無提醒", "No reminder", "通知なし", "알림 없음", "Sin recordatorio", "Aucun rappel", "Keine Erinnerung")),
                                    (5, langManager.tr("5分钟后", "5分鐘後", "In 5 min", "5分後", "5분 후", "En 5 min", "Dans 5 min", "In 5 Min.")),
                                    (15, langManager.tr("15分钟后", "15分鐘後", "In 15 min", "15分後", "15분 후", "En 15 min", "Dans 15 min", "In 15 Min.")),
                                    (30, langManager.tr("30分钟后", "30分鐘後", "In 30 min", "30分後", "30분 후", "En 30 min", "Dans 30 min", "In 30 Min.")),
                                    (60, langManager.tr("1小时后", "1小時後", "In 1 hour", "1時間後", "1시간 후", "En 1 h", "Dans 1 h", "In 1 Std.")),
                                    (120, langManager.tr("2小时后", "2小時後", "In 2 hours", "2時間後", "2시간 후", "En 2 h", "Dans 2 h", "In 2 Std.")),
                                    (480, langManager.tr("今晚", "今晚", "Tonight", "今夜", "오늘 밤", "Esta noche", "Ce soir", "Heute Abend")),
                                    (1440, langManager.tr("明天", "明天", "Tomorrow", "明日", "내일", "Mañana", "Demain", "Morgen"))
                                ]
                                ForEach(options, id: \.1) { opt in
                                    Button {
                                        item.reminderMinutes = opt.0
                                        HapticManager.shared.selection()
                                    } label: {
                                        HStack {
                                            Text(opt.1)
                                            if item.reminderMinutes == opt.0 {
                                                Image(systemName: "checkmark")
                                            }
                                        }
                                    }
                                }
                            } label: {
                                HStack(spacing: 6) {
                                    Image(systemName: item.reminderMinutes == nil ? "bell.slash" : "bell.fill")
                                        .font(.system(size: 11))
                                        .foregroundColor(item.reminderMinutes == nil ? .secondary : BentoColors.urgentCoral)
                                    Text(reminderText(for: item.reminderMinutes))
                                        .font(.system(size: 14, weight: .bold, design: .rounded))
                                        .foregroundColor(item.reminderMinutes == nil ? .secondary : BentoColors.urgentCoral)
                                    Image(systemName: "chevron.up.chevron.down")
                                        .font(.system(size: 11, weight: .bold))
                                        .foregroundColor(.secondary)
                                }
                                .padding(.horizontal, 12)
                                .padding(.vertical, 8)
                                .background((item.reminderMinutes == nil ? Color.gray : BentoColors.urgentCoral).opacity(0.12))
                                .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                            }
                        }
                    }
                    .padding(14)
                    .background(BentoColors.bgSecondary)
                    .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
                    
                    // 分享托付按钮 (支持微信、WhatsApp 等)
                    Button(action: {
                        ShareManager.shareText("⚡【请你帮我办件事】\n\(item.title)\n\n拜托啦！谢谢你～\n— 来自 脑雾收集站 (Brain Sticky)", title: "⚡ 帮我办待办事项")
                    }) {
                        HStack {
                            Spacer()
                            Label(langManager.tr("⚡ 分享给朋友帮办", "⚡ 分享給朋友幫辦", "⚡ Delegate Todo", "⚡ 友達に共有して依頼", "⚡ 친구에게 공유하기", "⚡ Compartir tarea", "⚡ Déléguer la tâche", "⚡ Aufgabe teilen"), systemImage: "square.and.arrow.up")
                                .font(.system(size: 14, weight: .bold, design: .rounded))
                                .foregroundColor(BentoColors.urgentCoral)
                            Spacer()
                        }
                        .padding(.vertical, 12)
                        .background(BentoColors.bgSecondary)
                        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                    }
                    .buttonStyle(.plain)
                    
                    // 删除按钮
                    Button(role: .destructive) {
                        isShowingDeleteConfirm = true
                    } label: {
                        HStack {
                            Spacer()
                            Image(systemName: "trash")
                            Text(langManager.tr("删除待办", "刪除待辦", "Delete Todo", "Todo を削除", "할 일 삭제", "Eliminar tarea", "Supprimer la tâche", "Aufgabe löschen"))
                            Spacer()
                        }
                        .font(.system(size: 14, weight: .semibold, design: .rounded))
                        .foregroundColor(.red)
                        .padding(.vertical, 12)
                        .background(Color.red.opacity(0.1))
                        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                    }
                }
                .padding(16)
            }
            .background(BentoColors.bgPrimary.ignoresSafeArea())
            .navigationTitle(langManager.tr("修改待办", "修改待辦", "Edit Todo", "Todo を編集", "할 일 수정", "Editar tarea", "Modifier la tâche", "Aufgabe bearbeiten"))
            .navigationBarTitleDisplayMode(.inline)
            .alert(
                langManager.tr("确认删除待办？", "確認刪除待辦？", "Delete Todo?", "Todo を削除しますか？", "할 일을 삭제할까요?", "¿Eliminar tarea?", "Supprimer la tâche ?", "Aufgabe löschen?"),
                isPresented: $isShowingDeleteConfirm
            ) {
                Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                    store.deleteTodo(id: item.id)
                    dismiss()
                }
                Button(langManager.localized(.cancel), role: .cancel) {}
            } message: {
                Text(langManager.tr("确定要删除此待办吗？", "確定要刪除此待辦嗎？", "Are you sure you want to delete this todo?", "この Todo を削除してもよろしいですか？", "이 할 일을 삭제할까요?", "¿Seguro que quieres eliminar esta tarea?", "Voulez-vous vraiment supprimer cette tâche ?", "Möchtest du diese Aufgabe wirklich löschen?"))
            }
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                        .font(.system(size: 15, weight: .medium))
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.save)) {
                        store.updateTodo(item)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(BentoColors.urgentCoral)
                }
            }
        }
    }
}