//
//  CustomModuleDetailView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Modular Custom Feature Engine.
//

import SwiftUI

// MARK: - Built-in Habit Presets
struct BuiltinHabitPreset: Identifiable {
    let id = UUID()
    let icon: String
    let name: String
    let labels: (zh: String, zhHant: String, en: String, ja: String, ko: String, es: String, fr: String, de: String)
    let details: (zh: String, zhHant: String, en: String, ja: String, ko: String, es: String, fr: String, de: String)

    var label: String {
        AppLanguageManager.shared.tr(labels.zh, labels.zhHant, labels.en, labels.ja, labels.ko, labels.es, labels.fr, labels.de)
    }

    var defaultDetail: String {
        AppLanguageManager.shared.tr(details.zh, details.zhHant, details.en, details.ja, details.ko, details.es, details.fr, details.de)
    }

    func matchesTitle(_ rawTitle: String) -> Bool {
        let clean = rawTitle.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let candidates = [name, labels.zh, labels.zhHant, labels.en, labels.ja, labels.ko, labels.es, labels.fr, labels.de]
        return candidates.contains { $0.trimmingCharacters(in: .whitespacesAndNewlines).lowercased() == clean }
    }
}

let defaultBuiltinHabitPresets: [BuiltinHabitPreset] = [
    BuiltinHabitPreset(icon: "🏃", name: "跑步", labels: ("跑步", "跑步", "Run", "ランニング", "달리기", "Correr", "Courir", "Laufen"), details: ("每日 30 分钟", "每日 30 分鐘", "30 mins daily", "毎日30分", "매일 30분", "30 min al día", "30 min par jour", "30 Min. täglich")),
    BuiltinHabitPreset(icon: "💧", name: "喝水", labels: ("喝水", "喝水", "Water", "水分補給", "물 마시기", "Agua", "Eau", "Wasser"), details: ("每日 2000ml", "每日 2000ml", "2000ml daily", "毎日2000ml", "매일 2000ml", "2000 ml al día", "2000 ml par jour", "2000 ml täglich")),
    BuiltinHabitPreset(icon: "📖", name: "看书", labels: ("看书", "看書", "Read", "読書", "독서", "Leer", "Lire", "Lesen"), details: ("开卷有益", "開卷有益", "20 pages a day", "毎日20ページ", "매일 20쪽 읽기", "20 páginas al día", "20 pages par jour", "20 Seiten täglich")),
    BuiltinHabitPreset(icon: "🌙", name: "早睡", labels: ("早睡", "早睡", "Sleep", "早寝", "일찍 자기", "Dormir", "Dormir tôt", "Schlafen"), details: ("23:00 前睡觉", "23:00 前睡覺", "Sleep by 23:00", "23時までに就寝", "23시 전 취침", "Dormir antes de 23:00", "Coucher avant 23h", "Vor 23 Uhr schlafen")),
    BuiltinHabitPreset(icon: "🦉", name: "多邻国", labels: ("多邻国", "多鄰國", "Duolingo", "Duolingo", "듀오링고", "Duolingo", "Duolingo", "Duolingo"), details: ("每日打卡一课", "每日打卡一課", "1 lesson daily", "毎日1レッスン", "매일 1레슨", "1 lección diaria", "1 leçon par jour", "1 Lektion täglich")),
    BuiltinHabitPreset(icon: "💊", name: "吃药", labels: ("吃药", "吃藥", "Meds", "服薬", "약 복용", "Medicina", "Médicaments", "Medizin"), details: ("按时服用", "按時服用", "Take on time", "時間通りに服用", "제때 복용하기", "Tomar a tiempo", "Prendre à l'heure", "Pünktlich nehmen")),
    BuiltinHabitPreset(icon: "🧘", name: "冥想", labels: ("冥想", "冥想", "Meditate", "瞑想", "명상", "Meditar", "Méditer", "Meditieren"), details: ("每日 10 分钟", "每日 10 分鐘", "10 mins daily", "毎日10分", "매일 10분", "10 min al día", "10 min par jour", "10 Min. täglich")),
    BuiltinHabitPreset(icon: "🍳", name: "在家做饭", labels: ("在家做饭", "在家做飯", "Cook", "自炊", "집밥 먹기", "Cocinar", "Cuisiner", "Kochen"), details: ("少吃外卖", "少吃外賣", "Less takeout", "外食を控える", "배달 줄이기", "Cocinar en casa", "Moins de plats livrés", "Selbst kochen")),
    BuiltinHabitPreset(icon: "💰", name: "记账", labels: ("记账", "記帳", "Budget", "家計簿", "가계부", "Gastos", "Budget", "Haushaltsbuch"), details: ("记录开销", "記錄開銷", "Track expenses", "支出を記録", "지출 기록하기", "Registrar gastos", "Suivre les dépenses", "Ausgaben notieren")),
    BuiltinHabitPreset(icon: "👶", name: "耐心带娃", labels: ("耐心带娃", "耐心帶娃", "Kids", "子育て", "육아", "Hijos", "Enfants", "Kinderzeit"), details: ("温柔陪伴", "溫柔陪伴", "Gentle parenting", "優しく寄り添う", "따뜻하게 돌보기", "Crianza con paciencia", "Parentalité douce", "Geduldig begleiten")),
    BuiltinHabitPreset(icon: "🐾", name: "照顾宠物", labels: ("照顾宠物", "照顧寵物", "Pet Care", "ペットの世話", "반려동물 돌보기", "Mascotas", "Animaux", "Haustier"), details: ("遛狗/喂猫/陪伴", "遛狗/餵貓/陪伴", "Walk dog / feed cat", "散歩・ごはん・遊び", "산책/간식/놀아주기", "Pasear / alimentar", "Promener / nourrir", "Gassi / Füttern")),
    BuiltinHabitPreset(icon: "🧹", name: "整理房间", labels: ("整理房间", "整理房間", "Tidy Up", "部屋の片付け", "방 정리", "Ordenar", "Ranger", "Aufräumen"), details: ("保持房间整洁", "保持房間整潔", "Keep room clean", "部屋をきれいに保つ", "깨끗한 방 유지", "Mantener orden", "Garder rangé", "Zimmer sauber halten")),
    BuiltinHabitPreset(icon: "🧘‍♀️", name: "瑜伽", labels: ("瑜伽", "瑜伽", "Yoga", "ヨガ", "요가", "Yoga", "Yoga", "Yoga"), details: ("身心舒展", "身心舒展", "Stretch & relax", "心身を伸ばす", "몸과 마음 스트레칭", "Estirar y relajar", "Étirements doux", "Dehnen & entspannen")),
    BuiltinHabitPreset(icon: "⛰️", name: "锻炼身体", labels: ("锻炼身体", "鍛鍊身體", "Workout", "運動", "운동하기", "Ejercicio", "Sport", "Workout"), details: ("爬山看海", "爬山看海", "Climb & explore", "体を動かす", "활력 넘치는 하루", "Entrenar y explorar", "Bouger & explorer", "Bewegen & erkunden")),
    BuiltinHabitPreset(icon: "☕️", name: "咖啡茶饮", labels: ("咖啡茶饮", "咖啡茶飲", "Coffee/Tea", "カフェ・お茶", "커피/차", "Café/Té", "Café/Thé", "Kaffee/Tee"), details: ("每日一杯", "每日一杯", "1 cup daily", "1日1杯", "하루 한 잔", "1 taza al día", "1 tasse par jour", "1 Tasse täglich"))
]

// MARK: - Custom Module Detail Screen
public struct CustomModuleDetailView: View {
    let moduleId: String
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @Environment(\.dismiss) private var dismiss
    
    @State private var isShowingEditModuleSheet = false
    @State private var isShowingCreateCustomHabitSheet = false
    @State private var isShowingClearAllItemsAlert = false
    @State private var entryToDelete: CustomEntryItem? = nil
    @State private var alreadyCheckedInAlertInfo: AlreadyCheckedInInfo? = nil
    @State private var newEntryTitle = ""
    @State private var newEntryIcon = "🎯"
    @State private var newEntryDetail = ""
    @State private var editingEntry: CustomEntryItem?
    @State private var habitReminderEnabled = NotificationManager.shared.isHabitReminderEnabled()
    @State private var habitReminderHour = NotificationManager.shared.habitReminderTime().hour
    @State private var habitReminderMinute = NotificationManager.shared.habitReminderTime().minute
    @State private var isShowingHabitTimeSheet = false
    @FocusState private var isInputFocused: Bool
    
    private var module: CustomModuleCard {
        store.customModules.first(where: { $0.id == moduleId }) ?? CustomModuleCard(id: moduleId, title: "打卡", icon: "🎯", mode: "checkin")
    }
    
    private var displayedModuleTitle: String {
        if moduleId == "custom_1" {
            let defaultNames = ["打卡", "what a day", "whataday", "Check-in", "Habit", "自定义"]
            if defaultNames.contains(module.title) {
                return langManager.localized(.habitTitle)
            }
        }
        return module.title
    }
    
    private var themeColor: Color {
        BentoColors.colorForHex(module.colorHex)
    }
    
    public init(moduleId: String) {
        self.moduleId = moduleId
    }
    
    public var body: some View {
        mainContentView
            .navigationTitle(displayedModuleTitle)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                trailingToolbarItems
            }
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .sheet(isPresented: $isShowingEditModuleSheet) {
                EditCustomModuleSheet(module: module)
            }
            .sheet(isPresented: $isShowingCreateCustomHabitSheet) {
                CreateCustomHabitSheet(moduleId: module.id)
            }
            .sheet(item: $editingEntry) { entry in
                EditCustomEntrySheet(moduleId: module.id, entry: entry)
            }
            .sheet(isPresented: $isShowingHabitTimeSheet) {
                HabitHourMinutePickerSheet(
                    selectedHour: $habitReminderHour,
                    selectedMinute: $habitReminderMinute,
                    onSave: { h, m in
                        habitReminderHour = h
                        habitReminderMinute = m
                        NotificationManager.shared.updateHabitReminderSettings(enabled: true, hour: h, minute: m)
                    }
                )
                .presentationDetents([.height(340)])
            }
            .modifier(CustomModuleAlertsModifier(
                alreadyCheckedInAlertInfo: $alreadyCheckedInAlertInfo,
                entryToDelete: $entryToDelete,
                isShowingClearAllItemsAlert: $isShowingClearAllItemsAlert,
                moduleId: module.id,
                store: store
            ))
    }
    
    @ViewBuilder
    private var mainContentView: some View {
        ZStack {
            CuteAmbientBackground()
            backgroundGlowView
            
            VStack(spacing: 0) {
                headerCard
                habitReminderBar
                presetsBar
                inputBar
                habitListView
            }
        }
    }

    @ViewBuilder
    private var habitReminderBar: some View {
        HStack(spacing: 10) {
            Image(systemName: habitReminderEnabled ? "sparkles" : "moon.zzz")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(habitReminderEnabled ? BentoColors.omniElectric : .secondary)

            VStack(alignment: .leading, spacing: 1) {
                Text(langManager.tr("打卡临期提醒", "打卡臨期提醒", "Daily Reminder", "毎日のリマインダー", "매일 체크인 알림", "Recordatorio diario", "Rappel quotidien", "Tägliche Erinnerung"))
                    .font(.system(size: 12, weight: .bold, design: .rounded))
                    .foregroundColor(.primary)
                Text(langManager.tr("每日提醒未完成打卡", "每日提醒未完成打卡", "Alerts when habits are unchecked", "未完了の習慣を通知", "미완료 습관이 있을 때 알림", "Avisa si quedan hábitos pendientes", "Alerte si des habitudes restent", "Erinnert bei offenen Gewohnheiten"))
                    .font(.system(size: 10, design: .rounded))
                    .foregroundColor(.secondary)
                    .lineLimit(1)
            }

            Spacer(minLength: 4)

            if habitReminderEnabled {
                Button {
                    isShowingHabitTimeSheet = true
                } label: {
                    Text(String(format: "%02d:%02d", habitReminderHour, habitReminderMinute))
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .foregroundColor(BentoColors.omniElectric)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(BentoColors.omniElectric.opacity(0.12))
                        .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
                .buttonStyle(.plain)
            }

            Toggle("", isOn: $habitReminderEnabled)
                .labelsHidden()
                .tint(BentoColors.omniElectric)
                .onChange(of: habitReminderEnabled) { _, on in
                    NotificationManager.shared.updateHabitReminderSettings(enabled: on, hour: habitReminderHour, minute: habitReminderMinute)
                }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 8)
        .background(Color.white.opacity(0.92))
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .shadow(color: BentoColors.omniElectric.opacity(0.08), radius: 6, x: 0, y: 2)
        .padding(.horizontal, 16)
        .padding(.bottom, 8)
    }
    
    @ViewBuilder
    private var backgroundGlowView: some View {
        VStack {
            Circle()
                .fill(themeColor.opacity(0.35))
                .frame(width: 360, height: 360)
                .blur(radius: 70)
                .offset(y: -120)
            Spacer()
        }
        .ignoresSafeArea()
    }
    
    @ToolbarContentBuilder
    private var trailingToolbarItems: some ToolbarContent {
        if !module.entries.isEmpty {
            ToolbarItem(placement: .primaryAction) {
                Menu {
                    Button(role: .destructive) {
                        isShowingClearAllItemsAlert = true
                    } label: {
                        let labelText: String = langManager.tr("清空所有打卡项目", "清空所有打卡項目", "Clear All Habits", "すべての習慣を削除", "모든 습관 비우기", "Vaciar todos los hábitos", "Vider toutes les habitudes", "Alle Gewohnheiten leeren")
                        Label(labelText, systemImage: "trash")
                    }
                } label: {
                    Image(systemName: "ellipsis.circle")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(BentoColors.omniElectric)
                }
            }
        }
    }
    
    @ViewBuilder
    private var habitListView: some View {
        if module.entries.isEmpty {
            emptyStateView
        } else {
            List {
                ForEach(module.entries) { item in
                    habitRow(for: item)
                }
            }
            .listStyle(.plain)
            .scrollContentBackground(.hidden)
        }
    }
    
    @ViewBuilder
    private func habitRow(for item: CustomEntryItem) -> some View {
        HabitItemRow(
            moduleId: module.id,
            item: item,
            themeColor: themeColor,
            onEdit: {
                editingEntry = item
            },
            onDeleteRequest: {
                entryToDelete = item
            },
            onAlreadyCheckedIn: { title, icon in
                alreadyCheckedInAlertInfo = AlreadyCheckedInInfo(title: title, icon: icon)
            }
        )
        .listRowBackground(Color.clear)
        .listRowSeparator(.hidden)
        .listRowInsets(EdgeInsets(top: 4, leading: 16, bottom: 4, trailing: 16))
    }
    
    @ViewBuilder
    private var emptyStateView: some View {
        VStack(spacing: 10) {
            Spacer()
            Text("🎯 🏃 💧 📖")
                .font(.system(size: 34))
            Text(langManager.tr("打卡清单已清空 ✨", "打卡清單已清空 ✨", "Habit list is empty ✨", "習慣リストは空です ✨", "습관 목록이 비어 있어요 ✨", "Lista de hábitos vacía ✨", "Liste d'habitudes vide ✨", "Gewohnheitsliste leer ✨"))
                .font(.system(size: 16, weight: .bold, design: .rounded))
                .foregroundColor(.primary)
            Text(langManager.tr("在上方快捷标签中轻点想要打卡的项目，或者点击「➕ 自定义目标」即可放进列表！", "在上方快捷標籤中輕點想要打卡的項目，或者點擊「➕ 自訂目標」即可放進列表！", "Tap tags above or add custom habits to start!", "上のタグをタップするか、カスタム習慣を追加してください！", "위 태그를 누르거나 새 습관을 추가해 시작하세요!", "Toca las etiquetas de arriba o añade un hábito personalizado ✨", "Appuyez sur les tags ou créez une habitude !", "Tippe oben auf Tags oder erstelle eine Gewohnheit!"))
                .font(.system(size: 13, design: .rounded))
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 32)
            Spacer()
        }
        .frame(maxWidth: .infinity)
    }
    
    private func progressWidth(totalWidth: CGFloat, completed: Int, total: Int) -> CGFloat {
        guard total > 0 else { return 0 }
        let ratio = CGFloat(completed) / CGFloat(total)
        return totalWidth * max(0, min(1, ratio))
    }
    
    @ViewBuilder
    private var headerCard: some View {
        VStack(spacing: 10) {
            HStack(spacing: 8) {
                Text(module.icon)
                    .font(.system(size: 26))
                
                CuteHollowTitleView(
                    text: displayedModuleTitle,
                    fontSize: 22,
                    strokeColor: Color(red: 120/255, green: 112/255, blue: 135/255),
                    strokeWidth: 1.3,
                    fillColor: Color.white
                )
                
                Spacer()
                
                // 右上角：每满 30 天奖励 1 个金色星星勋章 ⭐
                if module.starCount > 0 {
                    HStack(spacing: 2) {
                        ForEach(0..<min(module.starCount, 3), id: \.self) { _ in
                            Text("⭐️")
                                .font(.system(size: 13))
                        }
                        if module.starCount > 3 {
                            Text("x\(module.starCount)")
                                .font(.system(size: 11, weight: .heavy, design: .rounded))
                                .foregroundColor(Color(red: 235/255, green: 140/255, blue: 0/255))
                        }
                    }
                    .padding(.horizontal, 7)
                    .padding(.vertical, 4)
                    .background(Color(red: 255/255, green: 248/255, blue: 220/255))
                    .clipShape(Capsule())
                    .overlay(
                        Capsule()
                            .stroke(Color(red: 255/255, green: 215/255, blue: 0/255).opacity(0.8), lineWidth: 1.2)
                    )
                    .shadow(color: Color(red: 255/255, green: 215/255, blue: 0/255).opacity(0.3), radius: 3, x: 0, y: 1)
                }
                
                Button(action: { isShowingEditModuleSheet = true }) {
                    HStack(spacing: 4) {
                        Image(systemName: "paintpalette.fill")
                            .font(.system(size: 11, weight: .bold))
                        Text(langManager.tr("卡片主题", "卡片主題", "Theme", "テーマ", "테마", "Tema", "Thème", "Thema"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                    }
                    .foregroundColor(BentoColors.omniElectric)
                    .padding(.horizontal, 11)
                    .padding(.vertical, 6)
                    .background(Color.white.opacity(0.92))
                    .clipShape(Capsule())
                    .shadow(color: Color.black.opacity(0.04), radius: 3, x: 0, y: 1)
                }
                .bouncyTap()
            }
            
            let completedCount = module.entries.filter { $0.isCheckedInToday }.count
            let total = module.entries.count
            
            HStack(spacing: 8) {
                if total > 0 {
                    HStack(spacing: 6) {
                        Text(langManager.tr("今日打卡：", "今日打卡：", "Today:", "今日:", "오늘:", "Hoy:", "Aujourd'hui :", "Heute:"))
                            .font(.system(size: 13, weight: .medium, design: .rounded))
                            .foregroundColor(.secondary)
                        Text(langManager.tr("\(completedCount) / \(total) 已完成", "\(completedCount) / \(total) 已完成", "\(completedCount) / \(total) Done", "\(completedCount) / \(total) 達成", "\(completedCount) / \(total) 완료", "\(completedCount) / \(total) completados", "\(completedCount) / \(total) fait(s)", "\(completedCount) / \(total) erledigt"))
                            .font(.system(size: 14, weight: .heavy, design: .rounded))
                            .foregroundColor(completedCount == total ? BentoColors.groceryMint : BentoColors.omniElectric)
                    }
                    
                    Spacer()
                    
                    if module.totalCheckInDays > 0 {
                        Text(langManager.tr("累计打卡 \(module.totalCheckInDays) 天", "累計打卡 \(module.totalCheckInDays) 天", "Total \(module.totalCheckInDays)d", "累計 \(module.totalCheckInDays) 日", "누적 \(module.totalCheckInDays)일", "Total \(module.totalCheckInDays) d", "Total \(module.totalCheckInDays) j", "Gesamt \(module.totalCheckInDays) T."))
                            .font(.system(size: 11, weight: .bold, design: .rounded))
                            .foregroundColor(BentoColors.omniElectric)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 2.5)
                            .background(Color.white.opacity(0.75))
                            .clipShape(Capsule())
                    }
                } else {
                    Text(langManager.tr("点击下方快捷标签或自定义按钮，将想打卡的项目放进列表 ✨", "點擊下方快捷標籤或自訂按鈕，將想打卡的項目放進列表 ✨", "Tap tags below or add custom habits to start ✨", "下のタグやカスタムボタンで習慣を追加 ✨", "아래 태그나 직접 추가 버튼으로 습관을 넣어보세요 ✨", "Toca las etiquetas o añade un hábito para comenzar ✨", "Appuyez sur les tags ou créez une habitude ✨", "Tippe auf die Tags unten, um zu starten ✨"))
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                    Spacer()
                }
            }
            
            if total > 0 {
                GeometryReader { geo in
                    ZStack(alignment: .leading) {
                        Capsule()
                            .fill(Color.black.opacity(0.06))
                            .frame(height: 6)
                        Capsule()
                            .fill(
                                LinearGradient(
                                    colors: [themeColor, BentoColors.groceryMint],
                                    startPoint: .leading,
                                    endPoint: .trailing
                                )
                            )
                            .frame(width: progressWidth(totalWidth: geo.size.width, completed: completedCount, total: total), height: 6)
                    }
                }
                .frame(height: 6)
                .padding(.top, 2)
            }
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 14)
        .background(
            LinearGradient(
                colors: [
                    themeColor.opacity(0.45),
                    Color.white.opacity(0.94)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(themeColor.opacity(0.55), lineWidth: 1.5)
        )
        .shadow(color: themeColor.opacity(0.25), radius: 12, x: 0, y: 5)
        .padding(.horizontal, 16)
        .padding(.top, 8)
        .padding(.bottom, 6)
    }
    
    @ViewBuilder
    private var presetsBar: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(langManager.tr("点击下方快捷标签，直接放入打卡列表：", "點擊下方快捷標籤，直接放入打卡列表：", "Tap tags below to add to habit list:", "下のタグをタップしてリストに追加:", "아래 태그를 눌러 목록에 바로 추가:", "Toca para añadir a tus hábitos:", "Appuyez pour ajouter à la liste :", "Tippen zum Hinzufügen:"))
                    .font(.system(size: 11, weight: .bold, design: .rounded))
                    .foregroundColor(.secondary)
                Spacer()
            }
            .padding(.horizontal, 18)
            
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    Button(action: {
                        isShowingCreateCustomHabitSheet = true
                        HapticManager.shared.selection()
                    }) {
                        HStack(spacing: 4) {
                            Image(systemName: "plus.circle.fill")
                                .font(.system(size: 13, weight: .bold))
                            Text(langManager.tr("自定义目标", "自訂目標", "Custom", "カスタム目標", "직접 추가", "Personalizado", "Perso", "Eigenes Ziel"))
                                .font(.system(size: 12, weight: .heavy, design: .rounded))
                        }
                        .padding(.horizontal, 12)
                        .padding(.vertical, 7)
                        .background(BentoColors.omniElectric)
                        .foregroundColor(.white)
                        .clipShape(Capsule())
                        .shadow(color: BentoColors.omniElectric.opacity(0.3), radius: 4, x: 0, y: 2)
                    }
                    .bouncyTap(scale: 0.95)
                    
                    ForEach(store.userCustomHabitPresets) { customPreset in
                        let isAlreadyAdded = module.entries.contains(where: { $0.title.trimmingCharacters(in: .whitespacesAndNewlines) == customPreset.name.trimmingCharacters(in: .whitespacesAndNewlines) })
                        Button(action: {
                            guard !isAlreadyAdded else {
                                HapticManager.shared.notification(.warning)
                                return
                            }
                            selectPresetHabit(icon: customPreset.icon, name: customPreset.name, detail: customPreset.defaultDetail)
                        }) {
                            HStack(spacing: 4) {
                                Text(customPreset.icon)
                                    .font(.system(size: 14))
                                Text(customPreset.name)
                                    .font(.system(size: 12, weight: .bold, design: .rounded))
                                Text("✨")
                                    .font(.system(size: 9))
                                if isAlreadyAdded {
                                    Image(systemName: "checkmark")
                                        .font(.system(size: 10, weight: .heavy))
                                        .foregroundColor(BentoColors.groceryMint)
                                }
                            }
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(isAlreadyAdded ? Color.gray.opacity(0.16) : Color.white.opacity(0.92))
                            .foregroundColor(isAlreadyAdded ? .secondary : .primary)
                            .clipShape(Capsule())
                            .overlay(
                                Capsule()
                                    .stroke(isAlreadyAdded ? BentoColors.groceryMint.opacity(0.7) : Color.white.opacity(0.8), lineWidth: 1.2)
                            )
                            .shadow(color: Color.black.opacity(isAlreadyAdded ? 0 : 0.04), radius: 3, x: 0, y: 2)
                        }
                        .disabled(isAlreadyAdded)
                        .bouncyTap(scale: isAlreadyAdded ? 1.0 : 0.95)
                        .contextMenu {
                            Button(role: .destructive) {
                                store.removeCustomHabitPreset(id: customPreset.id)
                            } label: {
                                Label(langManager.tr("从常用栏移除", "從常用欄移除", "Remove from Presets", "プリセットから削除", "프리셋에서 제거", "Quitar de preajustes", "Retirer des favoris", "Aus Vorlagen entfernen"), systemImage: "trash")
                            }
                        }
                    }
                    
                    ForEach(defaultBuiltinHabitPresets) { preset in
                        let isAlreadyAdded = module.entries.contains { preset.matchesTitle($0.title) }
                        Button(action: {
                            guard !isAlreadyAdded else {
                                HapticManager.shared.notification(.warning)
                                return
                            }
                            selectPresetHabit(icon: preset.icon, name: preset.label, detail: preset.defaultDetail)
                        }) {
                            HStack(spacing: 4) {
                                Text(preset.icon)
                                    .font(.system(size: 14))
                                Text(preset.label)
                                    .font(.system(size: 12, weight: .bold, design: .rounded))
                                if isAlreadyAdded {
                                    Image(systemName: "checkmark")
                                        .font(.system(size: 10, weight: .heavy))
                                        .foregroundColor(BentoColors.groceryMint)
                                }
                            }
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(isAlreadyAdded ? Color.gray.opacity(0.16) : Color.white.opacity(0.92))
                            .foregroundColor(isAlreadyAdded ? .secondary : .primary)
                            .clipShape(Capsule())
                            .overlay(
                                Capsule()
                                    .stroke(isAlreadyAdded ? BentoColors.groceryMint.opacity(0.7) : Color.white.opacity(0.8), lineWidth: 1.2)
                            )
                            .shadow(color: Color.black.opacity(isAlreadyAdded ? 0 : 0.04), radius: 3, x: 0, y: 2)
                        }
                        .disabled(isAlreadyAdded)
                        .bouncyTap(scale: isAlreadyAdded ? 1.0 : 0.95)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 4)
            }
        }
        .padding(.vertical, 4)
    }
    
    @ViewBuilder
    private var inputBar: some View {
        HStack(spacing: 8) {
            Menu {
                if !store.userCustomHabitPresets.isEmpty {
                    Section(header: Text(langManager.tr("我的自定义打卡 ✨", "我的自訂打卡 ✨", "Custom Habits ✨", "マイ習慣 ✨", "내 맞춤 습관 ✨", "Hábitos personalizados ✨", "Mes habitudes ✨", "Meine Gewohnheiten ✨"))) {
                        ForEach(store.userCustomHabitPresets) { customPreset in
                            Button("\(customPreset.icon) \(customPreset.name)") {
                                newEntryIcon = customPreset.icon
                                newEntryTitle = customPreset.name
                                newEntryDetail = customPreset.defaultDetail
                                HapticManager.shared.selection()
                            }
                        }
                    }
                }
                
                Section(header: Text(langManager.tr("常用图标", "常用圖示", "Common Icons", "よく使うアイコン", "자주 쓰는 아이콘", "Iconos frecuentes", "Icônes fréquentes", "Häufige Symbole"))) {
                    ForEach(defaultBuiltinHabitPresets) { preset in
                        Button("\(preset.icon) \(preset.label)") {
                            newEntryIcon = preset.icon
                            if newEntryTitle.isEmpty || defaultBuiltinHabitPresets.contains(where: { $0.name == newEntryTitle }) {
                                newEntryTitle = preset.name
                                newEntryDetail = preset.defaultDetail
                            }
                            HapticManager.shared.selection()
                        }
                    }
                }
            } label: {
                HStack(spacing: 3) {
                    Text(newEntryIcon)
                        .font(.system(size: 18))
                    Image(systemName: "chevron.down")
                        .font(.system(size: 8, weight: .bold))
                        .foregroundColor(.secondary)
                }
                .padding(.horizontal, 8)
                .padding(.vertical, 7)
                .background(themeColor.opacity(0.25))
                .clipShape(Capsule())
            }
            .bouncyTap(scale: 0.95)
            
            VStack(alignment: .leading, spacing: 2) {
                TextField(
                    langManager.tr("输入任何习惯目标 (如 练琴、瑜伽)...", "輸入任何習慣目標 (如 練琴、瑜伽)...", "Enter habit (e.g. Piano, Yoga)...", "習慣名を入力（例: ピアノ、ヨガ）...", "습관 입력 (예: 피아노, 요가)...", "Escribe un hábito (ej. piano, yoga)...", "Nom de l'habitude (ex. piano, yoga)...", "Gewohnheit eingeben (z. B. Klavier, Yoga)..."),
                    text: $newEntryTitle
                )
                .font(.system(size: 15, weight: .bold, design: .rounded))
                .focused($isInputFocused)
                .submitLabel(.done)
                .onChange(of: newEntryTitle) { oldValue, newValue in
                    if newEntryIcon == "🎯" {
                        let suggested = CustomEntryItem.suggestIcon(for: newValue)
                        if suggested != "🎯" {
                            newEntryIcon = suggested
                        }
                    }
                }
                .onSubmit(quickAddEntry)
                
                TextField(
                    langManager.tr("备注/目标 (如 每日15分钟, 睡前完成)...", "備註/目標 (如 每日15分鐘, 睡前完成)...", "Notes (e.g. 15 mins daily, before sleep)...", "メモ・目標（例: 毎日15分、寝る前）...", "메모/목표 (예: 매일 15분, 취침 전)...", "Notas (ej. 15 min al día, antes de dormir)...", "Notes (ex. 15 min/jour, avant dodo)...", "Notizen (z. B. 15 Min. täglich)..."),
                    text: $newEntryDetail
                )
                .font(.system(size: 11, design: .rounded))
                .foregroundColor(.secondary)
            }
            
            HStack(spacing: 6) {
                Button(action: quickAddEntry) {
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 30))
                        .foregroundColor(newEntryTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? BentoColors.omniElectric.opacity(0.35) : BentoColors.omniElectric)
                }
                .bouncyTap()
                .disabled(newEntryTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                
                Button(action: quickMinusAction) {
                    Image(systemName: "minus.circle.fill")
                        .font(.system(size: 30))
                        .foregroundColor((newEntryTitle.isEmpty && module.entries.isEmpty) ? BentoColors.urgentCoral.opacity(0.3) : BentoColors.urgentCoral)
                }
                .bouncyTap(scale: 0.88)
                .disabled(newEntryTitle.isEmpty && module.entries.isEmpty)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 8)
        .background(Color.white.opacity(0.95))
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(Color.white.opacity(0.85), lineWidth: 1.2)
        )
        .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.1), radius: 8, x: 0, y: 3)
        .padding(.horizontal, 16)
        .padding(.vertical, 4)
    }
    
    // 快捷从预设栏点选加入单列打卡列表 (点击过的项目打勾，再次点击功能不可用；打卡只能在列表内点击打卡+1)
    private func selectPresetHabit(icon: String, name: String, detail: String) {
        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
        if module.entries.contains(where: { $0.title.trimmingCharacters(in: .whitespacesAndNewlines) == trimmed }) {
            // 已添加过该项目：功能不可用，不重复添加，也不代为打卡
            HapticManager.shared.notification(.warning)
            return
        }
        
        // 首次点选：放入打卡列表（未打卡状态），等待用户点击「打卡 +1」
        let entry = CustomEntryItem(title: trimmed, icon: icon, detail: detail, isCompleted: false)
        withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
            store.addEntryToModule(moduleId: module.id, entry: entry)
        }
        HapticManager.shared.notification(.success)
    }
    
    private func quickAddEntry() {
        let title = newEntryTitle.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !title.isEmpty else { return }

        if module.entries.contains(where: { $0.title.trimmingCharacters(in: .whitespacesAndNewlines).caseInsensitiveCompare(title) == .orderedSame }) {
            // 已存在相同打卡项，不可重复添加
            HapticManager.shared.notification(.warning)
            newEntryTitle = ""
            newEntryDetail = ""
            isInputFocused = false
            return
        }

        let cleanDetail = newEntryDetail.trimmingCharacters(in: .whitespacesAndNewlines)
        let entry = CustomEntryItem(
            title: title,
            icon: newEntryIcon,
            detail: cleanDetail,
            isCompleted: false
        )

        // 自动将自定义目标加入到快捷常用习惯栏中
        store.addCustomHabitPreset(name: title, icon: newEntryIcon, detail: cleanDetail)

        withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
            store.addEntryToModule(moduleId: module.id, entry: entry)
        }
        newEntryTitle = ""
        newEntryDetail = ""
        isInputFocused = false
    }
    
    private func quickMinusAction() {
        if !newEntryTitle.isEmpty {
            withAnimation(.spring(response: 0.25, dampingFraction: 0.7)) {
                newEntryTitle = ""
                newEntryDetail = ""
            }
            HapticManager.shared.impact(.light)
        } else if let last = module.entries.last {
            withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
                store.deleteEntryFromModule(moduleId: module.id, entryId: last.id)
            }
            HapticManager.shared.notification(.warning)
        }
    }
}

// MARK: - Create Custom Habit Sheet (真正自由自定义新目标，并自动同步到快捷选择栏)
struct CreateCustomHabitSheet: View {
    let moduleId: String
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    @State private var habitTitle = ""
    @State private var habitIcon = "🎯"
    @State private var habitDetail = ""
    @FocusState private var isTitleFocused: Bool
    
    private let emojiGrid = [
        "🎯", "✨", "🧘", "🎸", "🎹", "🎨", "📚", "🏃", 
        "🏊", "🚴", "🥗", "🍵", "🥤", "🌙", "☀️", "💡", 
        "🧴", "🍳", "🌱", "🧹", "🎧", "✍️", "🧗", "🪥", 
        "💊", "❤️", "🐾", "💰", "👶", "💧", "🦉", "🔥"
    ]
    
    var body: some View {
        NavigationStack {
            Form {
                Section(header: Text(langManager.tr("自定义习惯名称（将自动出现在常用习惯栏）", "自訂習慣名稱（將自動出現在常用習慣欄）", "Habit Name (Auto-added to Presets)", "習慣名（よく使う欄にも保存されます）", "습관 이름 (상단 프리셋에 자동 저장)", "Nombre del hábito (se guardará arriba)", "Nom (ajouté aux favoris)", "Name (wird oben gespeichert)")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    HStack(spacing: 12) {
                        Text(habitIcon)
                            .font(.system(size: 28))
                            .frame(width: 44, height: 44)
                            .background(BentoColors.omniElectric.opacity(0.12))
                            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                        
                        TextField(
                            langManager.tr("例如: 练琴、背诗、跳绳、早起瑜伽...", "例如: 練琴、背詩、跳繩、早起瑜伽...", "e.g. Piano, Reading, Yoga...", "例: ピアノ、読書、縄跳び、朝ヨガ...", "예: 피아노, 독서, 줄넘기, 아침 요가...", "ej. Piano, Lectura, Yoga...", "ex. Piano, Lecture, Yoga...", "z. B. Klavier, Lesen, Yoga..."),
                            text: $habitTitle
                        )
                        .font(.system(size: 16, weight: .bold, design: .rounded))
                        .focused($isTitleFocused)
                        .onChange(of: habitTitle) { oldValue, newValue in
                            if habitIcon == "🎯" {
                                let suggested = CustomEntryItem.suggestIcon(for: newValue)
                                if suggested != "🎯" {
                                    habitIcon = suggested
                                }
                            }
                        }
                    }
                }
                
                Section(header: Text(langManager.tr("选择专属可爱 Icon", "選擇專屬可愛圖示", "Choose Cute Icon", "アイコンを選ぶ", "아이콘 선택", "Elige un icono", "Choisir une icône", "Symbol wählen")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 6), spacing: 10) {
                        ForEach(emojiGrid, id: \.self) { emoji in
                            Button(action: {
                                habitIcon = emoji
                                HapticManager.shared.selection()
                            }) {
                                Text(emoji)
                                    .font(.system(size: 22))
                                    .frame(width: 44, height: 44)
                                    .background(habitIcon == emoji ? BentoColors.omniElectric.opacity(0.2) : Color.black.opacity(0.04))
                                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                                            .stroke(habitIcon == emoji ? BentoColors.omniElectric : Color.clear, lineWidth: 2)
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.vertical, 6)
                }
                
                Section(header: Text(langManager.tr("备注或目标频次（选填）", "備註或目標頻次（選填）", "Notes or Frequency (Optional)", "メモ・頻度（任意）", "메모 또는 빈도 (선택)", "Notas o frecuencia (opcional)", "Notes ou fréquence (optionnel)", "Notiz oder Häufigkeit (optional)")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    TextField(
                        langManager.tr("例如: 每日 15 分钟、每周 3 次、睡前完成", "例如: 每日 15 分鐘、每週 3 次、睡前完成", "e.g. 15 mins daily, 3 times a week", "例: 毎日15分、週3回、就寝前", "예: 매일 15분, 주 3회, 취침 전", "ej. 15 min al día, 3 veces por semana", "ex. 15 min/jour, 3 fois/semaine", "z. B. 15 Min. täglich, 3×/Woche"),
                        text: $habitDetail
                    )
                    .font(.system(size: 14, design: .rounded))
                }
            }
            .navigationTitle(langManager.tr("自定义打卡目标", "自訂打卡目標", "Custom Habit Goal", "カスタム習慣目標", "맞춤 습관 목표", "Hábito personalizado", "Habitude personnalisée", "Eigenes Gewohnheitsziel"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.tr("保存并添加", "儲存並新增", "Save & Add", "保存して追加", "저장 및 추가", "Guardar y añadir", "Enregistrer et ajouter", "Speichern & hinzufügen")) {
                        let title = habitTitle.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !title.isEmpty else { return }
                        if let mod = store.customModules.first(where: { $0.id == moduleId }),
                           mod.entries.contains(where: { $0.title == title }) {
                            // 已存在此项，同步更新预设即可
                            store.addCustomHabitPreset(name: title, icon: habitIcon, detail: habitDetail)
                            dismiss()
                            return
                        }
                        let entry = CustomEntryItem(
                            title: title,
                            icon: habitIcon,
                            detail: habitDetail,
                            isCompleted: false
                        )
                        // 1. 添加到打卡条目
                        store.addEntryToModule(moduleId: moduleId, entry: entry)
                        // 2. 自动同步到常用习惯选择栏
                        store.addCustomHabitPreset(name: title, icon: habitIcon, detail: habitDetail)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .bold))
                    .disabled(habitTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
            }
            .onAppear {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                    isTitleFocused = true
                }
            }
        }
    }
}

// MARK: - Habit Item Row (支持【今日已打卡】锁定与点击弹窗提示)
struct HabitItemRow: View {
    let moduleId: String
    let item: CustomEntryItem
    let themeColor: Color
    var onEdit: () -> Void
    var onDeleteRequest: () -> Void
    var onAlreadyCheckedIn: (String, String) -> Void
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    private var isCheckedInToday: Bool {
        item.isCheckedInToday
    }
    
    var body: some View {
        HStack(spacing: 12) {
            // 左侧：专属可爱 Icon
            Text(item.icon)
                .font(.system(size: 22))
                .frame(width: 42, height: 42)
                .background(isCheckedInToday ? BentoColors.groceryMint.opacity(0.18) : themeColor.opacity(0.35))
                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                .onTapGesture { onEdit() }
            
            // 中间：习惯标题与描述备注
            VStack(alignment: .leading, spacing: 3) {
                HStack(spacing: 6) {
                    Text(item.title)
                        .font(.system(size: 16, weight: .bold, design: .rounded))
                        .strikethrough(isCheckedInToday, color: .secondary)
                        .foregroundColor(isCheckedInToday ? .secondary : .primary)
                    
                    if item.totalDays > 0 {
                        Text(langManager.tr("已坚持\(item.totalDays)天", "已堅持\(item.totalDays)天", "\(item.totalDays)d", "\(item.totalDays)日連続", "\(item.totalDays)일 달성", "\(item.totalDays) d", "\(item.totalDays) j", "\(item.totalDays) T."))
                            .font(.system(size: 10, weight: .bold, design: .rounded))
                            .foregroundColor(BentoColors.omniElectric)
                            .padding(.horizontal, 5)
                            .padding(.vertical, 1.5)
                            .background(BentoColors.omniElectric.opacity(0.12))
                            .clipShape(Capsule())
                    }
                }
                
                if !item.detail.isEmpty {
                    Text(item.detail)
                        .font(.system(size: 12, design: .rounded))
                        .foregroundColor(.secondary)
                }
            }
            .onTapGesture { onEdit() }
            
            Spacer()
            
            // 右侧：打卡按钮 (点击打卡显示今日已打卡，就不能再点了，点了就显示弹出窗口)
            Button(action: {
                if isCheckedInToday {
                    onAlreadyCheckedIn(item.title, item.icon)
                } else {
                    withAnimation(.spring(response: 0.32, dampingFraction: 0.65)) {
                        let result = store.incrementEntryCountInModule(moduleId: moduleId, entryId: item.id)
                        if !result.success {
                            onAlreadyCheckedIn(item.title, item.icon)
                        }
                    }
                }
            }) {
                if isCheckedInToday {
                    HStack(spacing: 5) {
                        Image(systemName: "checkmark.seal.fill")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(BentoColors.groceryMint)
                        Text(langManager.tr("今日已打卡", "今日已打卡", "Done Today", "今日達成", "오늘 완료", "Hecho hoy", "Fait aujourd'hui", "Heute erledigt"))
                            .font(.system(size: 12, weight: .heavy, design: .rounded))
                            .foregroundColor(BentoColors.groceryMint)
                    }
                    .padding(.horizontal, 11)
                    .padding(.vertical, 7)
                    .background(BentoColors.groceryMint.opacity(0.15))
                    .clipShape(Capsule())
                    .overlay(
                        Capsule().stroke(BentoColors.groceryMint.opacity(0.35), lineWidth: 1.2)
                    )
                } else {
                    HStack(spacing: 4) {
                        Image(systemName: "plus.circle.fill")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(themeColor)
                        Text(langManager.tr("打卡 +1", "打卡 +1", "Check-in +1", "達成 +1", "체크인 +1", "Marcar +1", "Valider +1", "Abhaken +1"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(.primary)
                    }
                    .padding(.horizontal, 11)
                    .padding(.vertical, 7)
                    .background(themeColor.opacity(0.28))
                    .clipShape(Capsule())
                    .overlay(
                        Capsule().stroke(themeColor.opacity(0.55), lineWidth: 1)
                    )
                }
            }
            .buttonStyle(.plain)
            .bouncyTap(scale: 0.9)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(Color.white.opacity(0.94))
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(isCheckedInToday ? Color.white.opacity(0.85) : themeColor.opacity(0.3), lineWidth: 1.0)
        )
        .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.08), radius: 6, x: 0, y: 2)
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button(role: .destructive) {
                onDeleteRequest()
            } label: {
                Label(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
            }
        }
    }
}

// MARK: - Edit Custom Entry Sheet
struct EditCustomEntrySheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    let moduleId: String
    @State var entry: CustomEntryItem
    
    private let emojiGrid = [
        "🎯", "✨", "🧘", "🎸", "🎹", "🎨", "📚", "🏃", 
        "🏊", "🚴", "🥗", "🍵", "🥤", "🌙", "☀️", "💡", 
        "🧴", "🍳", "🌱", "🧹", "🎧", "✍️", "🧗", "🪥", 
        "💊", "❤️", "🐾", "💰", "👶", "💧", "🦉", "🔥"
    ]
    
    var body: some View {
        NavigationStack {
            Form {
                Section(header: Text(langManager.tr("专属 Icon 与名称", "專屬圖示與名稱", "Icon & Name", "アイコンと名前", "아이콘 및 이름", "Icono y nombre", "Icône et nom", "Symbol & Name")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    HStack(spacing: 12) {
                        Text(entry.icon)
                            .font(.system(size: 28))
                            .frame(width: 44, height: 44)
                            .background(BentoColors.omniElectric.opacity(0.12))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        
                        TextField(langManager.tr("打卡习惯名称", "打卡習慣名稱", "Habit Name", "習慣名", "습관 이름", "Nombre del hábito", "Nom de l'habitude", "Gewohnheitsname"), text: $entry.title)
                            .font(.system(size: 16, weight: .bold, design: .rounded))
                    }
                    
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(emojiGrid, id: \.self) { emoji in
                                Button(action: {
                                    entry.icon = emoji
                                    HapticManager.shared.selection()
                                }) {
                                    Text(emoji)
                                        .font(.system(size: 20))
                                        .padding(6)
                                        .background(entry.icon == emoji ? BentoColors.omniElectric.opacity(0.2) : Color.clear)
                                        .clipShape(RoundedRectangle(cornerRadius: 8))
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.vertical, 4)
                    }
                }
                
                Section(header: Text(langManager.tr("备注或目标", "備註或目標", "Notes or Goal", "メモ・目標", "메모 또는 목표", "Notas o meta", "Notes ou objectif", "Notizen oder Ziel")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    TextField(langManager.tr("例如: 每日 15 分钟、每周 3 次", "例如: 每日 15 分鐘、每週 3 次", "e.g. 15 mins daily, 3 times a week", "例: 毎日15分、週3回", "예: 매일 15분, 주 3회", "ej. 15 min al día, 3 veces por semana", "ex. 15 min/jour, 3 fois/sem.", "z. B. 15 Min. täglich, 3×/Woche"), text: $entry.detail)
                        .font(.system(size: 14, design: .rounded))
                }
                
                Section {
                    Button(role: .destructive) {
                        store.deleteEntryFromModule(moduleId: moduleId, entryId: entry.id)
                        dismiss()
                    } label: {
                        HStack {
                            Spacer()
                            Text(langManager.tr("删除此打卡项", "刪除此打卡項", "Delete Habit", "この習慣を削除", "이 습관 삭제", "Eliminar hábito", "Supprimer l'habitude", "Gewohnheit löschen"))
                            Spacer()
                        }
                    }
                }
            }
            .navigationTitle(langManager.tr("修改习惯项", "修改習慣項", "Edit Habit", "習慣を編集", "습관 수정", "Editar hábito", "Modifier l'habitude", "Gewohnheit bearbeiten"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.save)) {
                        let cleanTitle = entry.title.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !cleanTitle.isEmpty else { return }
                        var updated = entry
                        updated.title = cleanTitle
                        updated.detail = entry.detail.trimmingCharacters(in: .whitespacesAndNewlines)
                        if let mIdx = store.customModules.firstIndex(where: { $0.id == moduleId }),
                           let eIdx = store.customModules[mIdx].entries.firstIndex(where: { $0.id == updated.id }) {
                            store.customModules[mIdx].entries[eIdx] = updated
                            store.addCustomHabitPreset(name: updated.title, icon: updated.icon, detail: updated.detail)
                            HapticManager.shared.notification(.success)
                        }
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .bold))
                    .disabled(entry.title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
            }
        }
    }
}

// MARK: - 极简轻量版 Edit Custom Module Sheet (只保留模块名称与卡片主题色)
struct EditCustomModuleSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    @State var module: CustomModuleCard
    
    private var colorPresets: [(String, String)] {
        [
            ("#E0F2FE", langManager.tr("晴空蓝", "晴空藍", "Sky Blue", "スカイブルー", "스카이 블루", "Azul cielo", "Bleu ciel", "Himmelblau")),
            ("#DCFCE7", langManager.tr("薄荷绿", "薄荷綠", "Mint", "ミント", "민트", "Menta", "Menthe", "Minze")),
            ("#FFE4E6", langManager.tr("樱花粉", "櫻花粉", "Sakura", "サクラ", "사쿠라 핑크", "Sakura", "Sakura", "Kirschblüte")),
            ("#FEF3C7", langManager.tr("暖阳黄", "暖陽黃", "Sun Yellow", "サンイエロー", "선 옐로우", "Amarillo sol", "Jaune soleil", "Sonnengelb")),
            ("#F3E8FF", langManager.tr("薰衣草", "薰衣草", "Lavender", "ラベンダー", "라벤더", "Lavanda", "Lavande", "Lavendel")),
            ("#FFEDD5", langManager.tr("蜜桃橙", "蜜桃橙", "Peach", "ピーチ", "피치", "Durazno", "Pêche", "Pfirsich")),
            ("#ECFCCB", langManager.tr("抹茶绿", "抹茶綠", "Matcha", "抹茶", "말차 그린", "Matcha", "Matcha", "Matcha")),
            ("#FCE7F3", langManager.tr("蔷薇粉", "薔薇粉", "Rose", "ローズ", "로즈", "Rosa", "Rose", "Rose"))
        ]
    }
    
    private let emojiGrid = [
        "🎯", "✨", "🧘", "🎸", "🎹", "🎨", "📚", "🏃", 
        "🏊", "🚴", "🥗", "🍵", "🥤", "🌙", "☀️", "💡", 
        "🧴", "🍳", "🌱", "🧹", "🎧", "✍️", "🧗", "🪥", 
        "💊", "❤️", "🐾", "💰", "👶", "💧", "🦉", "🔥"
    ]
    
    var body: some View {
        NavigationStack {
            Form {
                // 1. 模块名称
                Section(header: Text(langManager.tr("模块名称与图标", "模組名稱與圖示", "Module Name & Icon", "モジュール名とアイコン", "모듈 이름 및 아이콘", "Nombre e icono", "Nom et icône", "Modulname & Symbol")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    HStack(spacing: 12) {
                        Text(module.icon)
                            .font(.system(size: 28))
                            .frame(width: 44, height: 44)
                            .background(BentoColors.colorForHex(module.colorHex).opacity(0.35))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        
                        TextField(
                            langManager.tr("输入模块名称 (如 打卡、好习惯)", "輸入模組名稱 (如 打卡、好習慣)", "Module Name (e.g. Habits)", "モジュール名（例: 習慣）", "모듈 이름 입력 (예: 습관)", "Nombre del módulo (ej. Hábitos)", "Nom du module (ex. Habitudes)", "Modulname (z. B. Gewohnheiten)"),
                            text: $module.title
                        )
                        .font(.system(size: 16, weight: .bold, design: .rounded))
                        
                        if !module.title.isEmpty {
                            Button(action: {
                                module.title = ""
                                HapticManager.shared.impact(.light)
                            }) {
                                Image(systemName: "xmark.circle.fill")
                                    .foregroundColor(.secondary)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(emojiGrid, id: \.self) { emoji in
                                Button(action: {
                                    module.icon = emoji
                                    if module.title == "打卡" || module.title == "自定义" || module.title == "Check-in" || module.title == "Habits" {
                                        module.title = "" // 选了某个图标后，名称留空白让用户自己输入
                                    }
                                    HapticManager.shared.selection()
                                }) {
                                    Text(emoji)
                                        .font(.system(size: 22))
                                        .padding(6)
                                        .background(module.icon == emoji ? BentoColors.omniElectric.opacity(0.18) : Color.clear)
                                        .clipShape(RoundedRectangle(cornerRadius: 8))
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.vertical, 4)
                    }
                }
                
                // 2. 卡片主题色
                Section(header: Text(langManager.tr("卡片主题色", "卡片主題色", "Card Theme Color", "カードテーマ色", "카드 테마 색상", "Color del tema", "Couleur du thème", "Karten-Themenfarbe")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 10), count: 4), spacing: 12) {
                        ForEach(colorPresets, id: \.0) { hex, name in
                            VStack(spacing: 4) {
                                ZStack {
                                    Circle()
                                        .fill(BentoColors.colorForHex(hex))
                                        .frame(width: 42, height: 42)
                                        .shadow(color: BentoColors.colorForHex(hex).opacity(0.4), radius: 4, x: 0, y: 2)
                                    
                                    if module.colorHex.uppercased() == hex.uppercased() {
                                        Image(systemName: "checkmark")
                                            .font(.system(size: 14, weight: .heavy))
                                            .foregroundColor(Color.black.opacity(0.65))
                                    }
                                }
                                .overlay(
                                    Circle()
                                        .stroke(module.colorHex.uppercased() == hex.uppercased() ? Color.primary : Color.white, lineWidth: 2)
                                )
                                
                                Text(name)
                                    .font(.system(size: 11, weight: .semibold, design: .rounded))
                                    .foregroundColor(.secondary)
                            }
                            .onTapGesture {
                                module.colorHex = hex
                                HapticManager.shared.selection()
                            }
                        }
                    }
                    .padding(.vertical, 6)
                }
            }
            .navigationTitle(langManager.tr("卡片主题", "卡片主題", "Card Theme", "カードテーマ", "카드 테마", "Tema de tarjeta", "Thème de carte", "Kartenthema"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.save)) {
                        let finalTitle = module.title.trimmingCharacters(in: .whitespacesAndNewlines)
                        module.title = finalTitle.isEmpty ? langManager.tr("打卡", "打卡", "Habits", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten") : finalTitle
                        store.updateCustomModule(module)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .bold))
                }
            }
            .onAppear {
                if module.title == "打卡" || module.title == "自定义" || module.title == "Check-in" || module.title == "Habits" {
                    module.title = "" // 留空白，方便用户直接输入自定义文字
                }
            }
        }
    }
}

// MARK: - Bento Custom Card for Dashboard (首页 6 大模块之一，清晰显现所选主题色)
public struct BentoCustomCardView: View {
    let slotId: String
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    private var module: CustomModuleCard {
        store.customModules.first(where: { $0.id == slotId }) ?? CustomModuleCard(id: slotId, title: "打卡")
    }
    
    private var displayedTitle: String {
        if slotId == "custom_1" {
            let defaultNames = ["打卡", "what a day", "whataday", "Check-in", "Habit", "自定义"]
            if defaultNames.contains(module.title) {
                return langManager.localized(.habitTitle)
            }
        }
        return module.title
    }
    
    private var cardThemeColor: Color {
        BentoColors.colorForHex(module.colorHex)
    }
    
    public init(slotId: String) {
        self.slotId = slotId
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            // Header
            HStack(spacing: 8) {
                Text(module.icon)
                    .font(.system(size: 16))
                    .frame(width: 28, height: 28)
                    .background(Color.white.opacity(0.65))
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                
                CuteHollowTitleView(
                    text: displayedTitle,
                    fontSize: 15,
                    strokeColor: Color(red: 120/255, green: 112/255, blue: 135/255),
                    strokeWidth: 1.1,
                    fillColor: Color.white
                )
                
                Spacer()
                
                // 右上角：每满 30 天奖励 1 个金色星星勋章 ⭐
                if module.starCount > 0 {
                    HStack(spacing: 2) {
                        ForEach(0..<min(module.starCount, 3), id: \.self) { _ in
                            Text("⭐️")
                                .font(.system(size: 11))
                        }
                        if module.starCount > 3 {
                            Text("x\(module.starCount)")
                                .font(.system(size: 10, weight: .heavy, design: .rounded))
                                .foregroundColor(Color(red: 235/255, green: 140/255, blue: 0/255))
                        }
                    }
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2.5)
                    .background(Color(red: 255/255, green: 248/255, blue: 220/255))
                    .clipShape(Capsule())
                    .overlay(
                        Capsule()
                            .stroke(Color(red: 255/255, green: 215/255, blue: 0/255).opacity(0.8), lineWidth: 1)
                    )
                    .shadow(color: Color(red: 255/255, green: 200/255, blue: 0/255).opacity(0.25), radius: 2, x: 0, y: 1)
                }
                
                if module.entries.count > 0 {
                    let completed = module.entries.filter { $0.isCheckedInToday }.count
                    Text("\(completed)/\(module.entries.count)")
                        .font(.system(size: 12, weight: .heavy, design: .rounded))
                        .foregroundColor(completed == module.entries.count ? BentoColors.groceryMint : BentoColors.omniElectric)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(Color.white.opacity(0.85))
                        .clipShape(Capsule())
                }
            }

            // Content
            VStack(alignment: .leading, spacing: 6) {
                if module.entries.isEmpty {
                    Text(langManager.localized(.emptyHabit))
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                        .frame(minHeight: 70, alignment: .topLeading)
                } else {
                    // 首页展示真实的习惯项与完成状态词语
                    ForEach(module.entries.prefix(2)) { item in
                        HStack(spacing: 4) {
                            Text(item.icon)
                                .font(.system(size: 13))
                            Text(item.title)
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.primary)
                                .lineLimit(1)

                            Spacer()

                            if item.isCheckedInToday {
                                Text(langManager.localized(.statusCompleted))
                                    .font(.system(size: 11, weight: .heavy, design: .rounded))
                                    .foregroundColor(BentoColors.groceryMint)
                            } else {
                                Text(langManager.localized(.statusPending))
                                    .font(.system(size: 11, weight: .bold, design: .rounded))
                                    .foregroundColor(.secondary)
                            }
                        }
                    }

                    // 进度条
                    let total = module.entries.count
                    let completed = module.entries.filter { $0.isCheckedInToday }.count
                    GeometryReader { geo in
                        ZStack(alignment: .leading) {
                            Capsule()
                                .fill(Color.black.opacity(0.06))
                                .frame(height: 5)
                            Capsule()
                                .fill(BentoColors.groceryMint)
                                .frame(width: geo.size.width * CGFloat(total > 0 ? Double(completed) / Double(total) : 0), height: 5)
                        }
                    }
                    .frame(height: 5)
                    .padding(.top, 4)
                }
            }
            .frame(minHeight: 70, alignment: .topLeading)
        }
        .padding(16)
        .frame(maxWidth: .infinity, minHeight: 152, alignment: .topLeading)
        .background(
            LinearGradient(
                colors: [
                    cardThemeColor.opacity(0.42),
                    Color.white.opacity(0.94)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(cardThemeColor.opacity(0.5), lineWidth: 1.2)
        )
        .shadow(color: cardThemeColor.opacity(0.2), radius: 10, x: 0, y: 4)
        .shadow(color: Color.black.opacity(0.03), radius: 2, x: 0, y: 1)
    }
}

// MARK: - Custom Module Alerts Modifier
struct CustomModuleAlertsModifier: ViewModifier {
    @Binding var alreadyCheckedInAlertInfo: AlreadyCheckedInInfo?
    @Binding var entryToDelete: CustomEntryItem?
    @Binding var isShowingClearAllItemsAlert: Bool
    let moduleId: String
    @ObservedObject var store: DataStore
    @ObservedObject var langManager = AppLanguageManager.shared

    func body(content: Content) -> some View {
        content
            .alert(
                langManager.tr("今日已打卡", "今日已打卡", "Already Checked In Today", "今日はチェックイン済", "오늘 이미 체크인함", "Ya completado hoy", "Déjà validé aujourd'hui", "Heute schon abgehakt"),
                isPresented: Binding(
                    get: { alreadyCheckedInAlertInfo != nil },
                    set: { if !$0 { alreadyCheckedInAlertInfo = nil } }
                ),
                presenting: alreadyCheckedInAlertInfo
            ) { _ in
                Button(langManager.tr("我知道了", "我知道了", "OK", "わかりました", "확인", "Aceptar", "Compris", "Verstanden"), role: .cancel) {
                    alreadyCheckedInAlertInfo = nil
                }
            } message: { info in
                Text(langManager.tr(
                    "「\(info.icon) \(info.title)」今日已打卡，不可重复打卡 ✨",
                    "「\(info.icon) \(info.title)」今日已打卡，不可重複打卡 ✨",
                    "\"\(info.title)\" has already been checked in today!",
                    "「\(info.title)」は本日チェックイン済みです ✨",
                    "\"\(info.title)\" 항목은 오늘 이미 체크인했습니다 ✨",
                    "\"\(info.title)\" ya fue completado hoy ✨",
                    "« \(info.title) » a déjà été validé aujourd'hui ✨",
                    "„\(info.title)“ wurde heute bereits abgehakt ✨"
                ))
            }
            .alert(
                langManager.tr("确认删除此打卡项？", "確認刪除此打卡項？", "Delete Habit Item?", "この習慣を削除しますか？", "이 습관을 삭제할까요?", "¿Eliminar hábito?", "Supprimer cette habitude ?", "Gewohnheit löschen?"),
                isPresented: Binding(
                    get: { entryToDelete != nil },
                    set: { if !$0 { entryToDelete = nil } }
                ),
                presenting: entryToDelete
            ) { item in
                Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                    withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
                        store.deleteEntryFromModule(moduleId: moduleId, entryId: item.id)
                    }
                    entryToDelete = nil
                }
                Button(langManager.tr("取消", "取消", "Cancel", "キャンセル", "취소", "Cancelar", "Annuler", "Abbrechen"), role: .cancel) {
                    entryToDelete = nil
                }
            } message: { item in
                Text(langManager.tr(
                    "确定要删除「\(item.icon) \(item.title)」吗？此操作无法撤销。",
                    "確定要刪除「\(item.icon) \(item.title)」嗎？此操作無法復原。",
                    "Are you sure you want to delete \"\(item.title)\"?",
                    "「\(item.title)」を削除しますか？元に戻せません。",
                    "\"\(item.title)\" 항목을 삭제하시겠습니까?",
                    "¿Seguro que quieres eliminar \"\(item.title)\"?",
                    "Voulez-vous vraiment supprimer « \(item.title) » ?",
                    "„\(item.title)“ wirklich löschen?"
                ))
            }
            .alert(
                langManager.tr("确认清空打卡列表中的所有项目？", "確認清空打卡列表中的所有項目？", "Clear all items in habit list?", "習慣リストのすべての項目を削除しますか？", "습관 목록의 모든 항목을 비울까요?", "¿Vaciar todos los hábitos?", "Vider toute la liste d'habitudes ?", "Alle Gewohnheiten leeren?"),
                isPresented: $isShowingClearAllItemsAlert
            ) {
                Button(langManager.tr("清空全部", "清空全部", "Clear All", "すべて消去", "모두 비우기", "Vaciar todo", "Tout vider", "Alles leeren"), role: .destructive) {
                    withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
                        store.clearAllEntriesInModule(moduleId: moduleId)
                    }
                }
                Button(langManager.tr("取消", "取消", "Cancel", "キャンセル", "취소", "Cancelar", "Annuler", "Abbrechen"), role: .cancel) {}
            } message: {
                Text(langManager.tr(
                    "此操作会删除当前列表中的全部项目，方便您重新从上方点选或自定义添加。",
                    "此操作會刪除目前列表中的全部項目，方便您重新從上方點選或自訂新增。",
                    "This will delete all items in the current habit list.",
                    "現在のリスト内のすべての習慣を削除します。",
                    "현재 목록에 있는 모든 습관 항목이 삭제됩니다.",
                    "Se eliminarán todos los elementos de esta lista.",
                    "Tous les éléments de cette liste seront supprimés.",
                    "Alle Einträge in dieser Liste werden gelöscht."
                ))
            }
    }
}

private struct HabitHourMinutePickerSheet: View {
    @Binding var selectedHour: Int
    @Binding var selectedMinute: Int
    let onSave: (Int, Int) -> Void

    @ObservedObject private var langManager = AppLanguageManager.shared
    @Environment(\.dismiss) private var dismiss
    @State private var draftHour: Int = 20
    @State private var draftMinute: Int = 0

    var body: some View {
        VStack(spacing: 12) {
            HStack {
                Button(langManager.tr("取消", "取消", "Cancel", "キャンセル", "취소", "Cancelar", "Annuler", "Abbrechen")) {
                    dismiss()
                }
                .foregroundColor(.secondary)

                Spacer()

                Text(langManager.tr("打卡临期提醒", "打卡臨期提醒", "Daily Reminder", "毎日のリマインダー", "매일 체크인 알림", "Recordatorio diario", "Rappel quotidien", "Tägliche Erinnerung"))
                    .font(.system(size: 15, weight: .bold, design: .rounded))

                Spacer()

                Button(langManager.tr("确定", "確定", "OK", "OK", "확인", "Aceptar", "OK", "OK")) {
                    onSave(draftHour, draftMinute)
                    dismiss()
                }
                .font(.system(size: 15, weight: .bold, design: .rounded))
                .foregroundColor(BentoColors.omniElectric)
            }
            .padding(.horizontal, 20)
            .padding(.top, 16)

            Text(String(format: "%02d:%02d", draftHour, draftMinute))
                .font(.system(size: 26, weight: .heavy, design: .rounded))
                .foregroundColor(BentoColors.omniElectric)

            HStack(spacing: 8) {
                VStack(spacing: 4) {
                    Text(langManager.tr("时", "時", "Hour", "時", "시", "Hora", "Heure", "Std"))
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .foregroundColor(.secondary)
                    Button {
                        withAnimation { draftHour = (draftHour + 23) % 24 }
                    } label: {
                        Image(systemName: "chevron.up")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(BentoColors.omniElectric)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 4)
                            .background(BentoColors.omniElectric.opacity(0.10))
                            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
                    }
                    .buttonStyle(.plain)
                    Picker("", selection: $draftHour) {
                        ForEach(0..<24, id: \.self) { h in
                            Text(String(format: "%02d", h)).tag(h)
                        }
                    }
                    .pickerStyle(.wheel)
                    .frame(height: 130)
                    .clipped()
                    Button {
                        withAnimation { draftHour = (draftHour + 1) % 24 }
                    } label: {
                        Image(systemName: "chevron.down")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(BentoColors.omniElectric)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 4)
                            .background(BentoColors.omniElectric.opacity(0.10))
                            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
                    }
                    .buttonStyle(.plain)
                }

                Text(":")
                    .font(.system(size: 22, weight: .bold, design: .rounded))
                    .foregroundColor(BentoColors.omniElectric)
                    .padding(.top, 16)

                VStack(spacing: 4) {
                    Text(langManager.tr("分", "分", "Min", "分", "분", "Min", "Min", "Min"))
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .foregroundColor(.secondary)
                    Button {
                        withAnimation { draftMinute = (draftMinute + 59) % 60 }
                    } label: {
                        Image(systemName: "chevron.up")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(BentoColors.omniElectric)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 4)
                            .background(BentoColors.omniElectric.opacity(0.10))
                            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
                    }
                    .buttonStyle(.plain)
                    Picker("", selection: $draftMinute) {
                        ForEach(0..<60, id: \.self) { m in
                            Text(String(format: "%02d", m)).tag(m)
                        }
                    }
                    .pickerStyle(.wheel)
                    .frame(height: 130)
                    .clipped()
                    Button {
                        withAnimation { draftMinute = (draftMinute + 1) % 60 }
                    } label: {
                        Image(systemName: "chevron.down")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(BentoColors.omniElectric)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 4)
                            .background(BentoColors.omniElectric.opacity(0.10))
                            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 20)
            Spacer(minLength: 0)
        }
        .onAppear {
            draftHour = selectedHour
            draftMinute = selectedMinute
        }
    }
}


