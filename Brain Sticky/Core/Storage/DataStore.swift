//
//  DataStore.swift
//  MindOS
//
//  Created for MindOS - Personal Second Brain Super App.
//

import Foundation
import SwiftUI
import Combine

@MainActor
public final class DataStore: ObservableObject {
    public static let shared = DataStore()
    
    // MARK: - State Collections
    @Published public var todos: [TodoItem] = [] { didSet { saveTodos() } }
    @Published public var stickyNotes: [StickyNoteItem] = [] { didSet { saveNotes() } }
    @Published public var vaultItems: [VaultItem] = [] { didSet { saveVault() } }
    @Published public var groceryItems: [GroceryItem] = [] { didSet { saveGrocery() } }
    @Published public var wishlistItems: [WishlistItem] = [] { didSet { saveWishlist() } }
    
    // Frequent grocery catalog for fast adding
    @Published public var frequentGroceryList: [GroceryItem] = [] { didSet { saveFrequentGrocery() } }
    
    // 2 个自定义模块 (2 Customizable Feature Modules)
    @Published public var customModules: [CustomModuleCard] = [] { didSet { saveCustomModules() } }
    
    // 用户自定义并保存的常用习惯预设 (User Custom Habit Presets for fast selection)
    @Published public var userCustomHabitPresets: [CustomPresetItem] = [] { didSet { saveCustomPresets() } }
    
    // Global filter/search
    @Published public var searchText: String = ""
    private var isLoading = false
    
    private let fileManager = FileManager.default
    private var documentsDirectory: URL {
        fileManager.urls(for: .documentDirectory, in: .userDomainMask)[0]
    }
    
    public init() {
        loadAll()
    }
    
    // MARK: - Dashboard Computed Metrics
    public var pendingUrgentTodosCount: Int {
        todos.filter { !$0.isCompleted && $0.priority == .urgent }.count
    }
    
    public var activeStickyNotesCount: Int {
        stickyNotes.count
    }
    
    public var vaultCount: Int {
        vaultItems.count
    }
    
    public var groceryPendingCount: Int {
        groceryItems.filter { !$0.isBought }.count
    }
    
    public var groceryCompletedRatio: Double {
        guard !groceryItems.isEmpty else { return 0.0 }
        let bought = Double(groceryItems.filter { $0.isBought }.count)
        return bought / Double(groceryItems.count)
    }
    
    public var activePendingTodos: [TodoItem] {
        todos.filter { !$0.isCompleted }
    }

    public var activePendingGroceries: [GroceryItem] {
        groceryItems.filter { !$0.isBought }
    }

    public var activeCoolingWishlist: [WishlistItem] {
        wishlistItems.filter { !$0.isPurchased && !$0.isAbandoned }
    }

    public var activePendingHabits: [CustomEntryItem] {
        customModules.filter { $0.mode == "checkin" }.flatMap(\.entries).filter { !$0.isCheckedInToday }
    }

    public var totalActiveBrainLoadCount: Int {
        activePendingTodos.count +
        activePendingGroceries.count +
        activeCoolingWishlist.count +
        activePendingHabits.count
    }
    
    // MARK: - CRUD: Todos
    public func addTodo(_ item: TodoItem) {
        todos.insert(item, at: 0)
        NotificationManager.shared.scheduleTodoReminder(item: item)
        HapticManager.shared.impact(.medium)
    }
    
    public func toggleTodo(_ item: TodoItem) {
        if let idx = todos.firstIndex(where: { $0.id == item.id }) {
            todos[idx].isCompleted.toggle()
            if todos[idx].isCompleted {
                NotificationManager.shared.cancelTodoReminder(id: item.id)
                HapticManager.shared.notification(.success)
            } else {
                HapticManager.shared.selection()
            }
        }
    }
    
    
    public func updateTodo(_ item: TodoItem) {
        if let idx = todos.firstIndex(where: { $0.id == item.id }) {
            todos[idx] = item
            NotificationManager.shared.cancelTodoReminder(id: item.id)
            if !item.isCompleted && item.reminderMinutes != nil {
                NotificationManager.shared.scheduleTodoReminder(item: item)
            }
        }
    }

    public func deleteTodo(id: UUID) {
        todos.removeAll { $0.id == id }
        NotificationManager.shared.cancelTodoReminder(id: id)
        HapticManager.shared.impact(.light)
    }
    
    // MARK: - CRUD: Sticky Notes
    public func addStickyNote(_ item: StickyNoteItem) {
        stickyNotes.insert(item, at: 0)
        HapticManager.shared.impact(.medium)
    }
    
    public func updateStickyNote(_ item: StickyNoteItem) {
        if let idx = stickyNotes.firstIndex(where: { $0.id == item.id }) {
            stickyNotes[idx] = item
        }
    }
    
    public func deleteStickyNote(id: UUID) {
        stickyNotes.removeAll { $0.id == id }
        HapticManager.shared.impact(.light)
    }
    
    // MARK: - CRUD: Vault
    public func addVaultItem(_ item: VaultItem) {
        vaultItems.insert(item, at: 0)
        HapticManager.shared.impact(.medium)
    }
    
    public func updateVaultItem(_ item: VaultItem) {
        if let idx = vaultItems.firstIndex(where: { $0.id == item.id }) {
            vaultItems[idx] = item
            vaultItems[idx].updatedAt = Date()
        }
    }
    
    public func deleteVaultItem(id: UUID) {
        vaultItems.removeAll { $0.id == id }
        HapticManager.shared.impact(.light)
    }
    
    // MARK: - CRUD: Grocery
    public func addGroceryItem(_ item: GroceryItem) {
        groceryItems.insert(item, at: 0)
        let trimmed = item.name.trimmingCharacters(in: .whitespacesAndNewlines)
        if item.isFrequent && !trimmed.isEmpty && !frequentGroceryList.contains(where: { $0.name.trimmingCharacters(in: .whitespacesAndNewlines).caseInsensitiveCompare(trimmed) == .orderedSame }) {
            var copy = item
            copy.name = trimmed
            copy.isBought = false
            copy.isFrequent = true
            frequentGroceryList.append(copy)
        }
        HapticManager.shared.impact(.light)
    }
    
    public func toggleGroceryItem(_ item: GroceryItem) {
        if let idx = groceryItems.firstIndex(where: { $0.id == item.id }) {
            groceryItems[idx].isBought.toggle()
            HapticManager.shared.selection()
        }
    }
    
    public func clearCompletedGrocery() {
        groceryItems.removeAll { $0.isBought }
        HapticManager.shared.notification(.success)
    }
    
    
    public func updateGroceryItem(_ item: GroceryItem) {
        let trimmed = item.name.trimmingCharacters(in: .whitespacesAndNewlines)
        var sanitized = item
        if !trimmed.isEmpty {
            sanitized.name = trimmed
        }
        if let idx = groceryItems.firstIndex(where: { $0.id == sanitized.id }) {
            groceryItems[idx] = sanitized
        }
        if sanitized.isFrequent {
            addFrequentGrocery(sanitized)
        } else {
            frequentGroceryList.removeAll {
                $0.name.trimmingCharacters(in: .whitespacesAndNewlines).caseInsensitiveCompare(sanitized.name) == .orderedSame
            }
        }
    }

    public func deleteGroceryItem(id: UUID) {
        groceryItems.removeAll { $0.id == id }
        HapticManager.shared.impact(.light)
    }
    
    public func addFrequentGrocery(_ item: GroceryItem) {
        let trimmed = item.name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        if !frequentGroceryList.contains(where: { $0.name.lowercased() == trimmed.lowercased() }) {
            var newItem = item
            newItem.name = trimmed
            newItem.isFrequent = true
            frequentGroceryList.insert(newItem, at: 0)
            HapticManager.shared.notification(.success)
        }
    }
    
    public func removeFrequentGrocery(id: UUID) {
        frequentGroceryList.removeAll { $0.id == id }
        HapticManager.shared.impact(.light)
    }
    
    public func toggleFrequentStatus(for item: GroceryItem) {
        let trimmed = item.name.trimmingCharacters(in: .whitespacesAndNewlines)
        if let idx = frequentGroceryList.firstIndex(where: { $0.name.trimmingCharacters(in: .whitespacesAndNewlines).caseInsensitiveCompare(trimmed) == .orderedSame }) {
            frequentGroceryList.remove(at: idx)
        } else if !trimmed.isEmpty {
            var copy = item
            copy.name = trimmed
            copy.isBought = false
            copy.isFrequent = true
            frequentGroceryList.append(copy)
        }
        HapticManager.shared.selection()
    }
    
    // MARK: - CRUD: Wishlist
    public func addWishlistItem(_ item: WishlistItem) {
        wishlistItems.insert(item, at: 0)
        NotificationManager.shared.scheduleWishlistCoolOffAlert(item: item)
        HapticManager.shared.impact(.medium)
    }
    
    public func toggleWishlistPurchased(_ item: WishlistItem) {
        if let idx = wishlistItems.firstIndex(where: { $0.id == item.id }) {
            wishlistItems[idx].isPurchased.toggle()
            HapticManager.shared.notification(.success)
        }
    }
    
    
    public func updateWishlistItem(_ item: WishlistItem) {
        if let idx = wishlistItems.firstIndex(where: { $0.id == item.id }) {
            wishlistItems[idx] = item
        }
    }

    public func abandonWishlistItem(id: UUID) {
        if let idx = wishlistItems.firstIndex(where: { $0.id == id }) {
            wishlistItems[idx].isAbandoned = true
            wishlistItems[idx].isPurchased = false
            saveWishlist()
            HapticManager.shared.notification(.warning)
        }
    }
    
    public func restoreWishlistItem(id: UUID) {
        if let idx = wishlistItems.firstIndex(where: { $0.id == id }) {
            wishlistItems[idx].isAbandoned = false
            saveWishlist()
            HapticManager.shared.notification(.success)
        }
    }

    public func deleteWishlistItem(id: UUID) {
        wishlistItems.removeAll { $0.id == id }
        HapticManager.shared.impact(.light)
    }
    
    // MARK: - CRUD: Custom Modules (自定义模块 1 & 2)
    public func updateCustomModule(_ module: CustomModuleCard) {
        if let idx = customModules.firstIndex(where: { $0.id == module.id }) {
            customModules[idx] = module
        } else {
            customModules.append(module)
        }
        HapticManager.shared.impact(.light)
    }
    
    public func addEntryToModule(moduleId: String, entry: CustomEntryItem) {
        let trimmedTitle = entry.title.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedTitle.isEmpty else { return }
        if let idx = customModules.firstIndex(where: { $0.id == moduleId }) {
            if !customModules[idx].entries.contains(where: {
                $0.title.trimmingCharacters(in: .whitespacesAndNewlines).caseInsensitiveCompare(trimmedTitle) == .orderedSame
            }) {
                var cleanEntry = entry
                cleanEntry.title = trimmedTitle
                cleanEntry.detail = entry.detail.trimmingCharacters(in: .whitespacesAndNewlines)
                customModules[idx].entries.insert(cleanEntry, at: 0)
                saveCustomModules()
                HapticManager.shared.notification(.success)
            }
        }
    }

    private func isoDayString(for date: Date) -> String {
        let formatter = DateFormatter()
        formatter.calendar = Calendar(identifier: .gregorian)
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }

    public func refreshHabitStatesIfNeeded(now: Date = Date()) {
        var changed = false
        for mIdx in customModules.indices {
            for eIdx in customModules[mIdx].entries.indices {
                var entry = customModules[mIdx].entries[eIdx]
                let active = entry.isCheckedInActive(now: now)
                if active && (!entry.isCompleted || entry.count < 1) {
                    entry.isCompleted = true
                    entry.count = max(1, entry.count)
                    customModules[mIdx].entries[eIdx] = entry
                    changed = true
                } else if !active && (entry.isCompleted || entry.count != 0) {
                    entry.isCompleted = false
                    entry.count = 0
                    customModules[mIdx].entries[eIdx] = entry
                    changed = true
                }
            }
        }
        if changed {
            saveCustomModules()
        }
    }

    @discardableResult
    public func incrementEntryCountInModule(moduleId: String, entryId: UUID, now: Date = Date()) -> (success: Bool, message: String?) {
        if let mIdx = customModules.firstIndex(where: { $0.id == moduleId }),
           let eIdx = customModules[mIdx].entries.firstIndex(where: { $0.id == entryId }) {
            var entry = customModules[mIdx].entries[eIdx]

            // 若在 24 小时冷却周期内已完成打卡，则不可重复打卡
            if entry.isCheckedInActive(now: now) {
                HapticManager.shared.notification(.warning)
                return (false, nil)
            }

            let todayStr = isoDayString(for: now)
            let yesterdayDate = Calendar.current.date(byAdding: .day, value: -1, to: now) ?? now
            let yesterdayStr = isoDayString(for: yesterdayDate)

            entry.count = 1
            entry.isCompleted = true
            entry.lastCheckedInAt = now

            // 1. 模块级别按自然日去重累计总打卡天数（每满 30 天自动奖励一颗星）
            if !customModules[mIdx].checkInHistoryDates.contains(todayStr) {
                customModules[mIdx].checkInHistoryDates.append(todayStr)
                customModules[mIdx].totalCheckInDays += 1
            }

            // 2. 单个习惯项累计打卡天数与真实连续天数
            if !entry.historyDates.contains(todayStr) {
                if entry.historyDates.contains(yesterdayStr) {
                    entry.streakDays += 1
                } else {
                    entry.streakDays = 1
                }
                entry.historyDates.append(todayStr)
                entry.totalDays += 1
            } else {
                entry.streakDays = max(1, entry.streakDays)
            }

            customModules[mIdx].entries[eIdx] = entry
            saveCustomModules()
            HapticManager.shared.notification(.success)
            return (true, nil)
        }
        return (false, nil)
    }
    
    /// 测试与模拟专用：直接设置打卡模块的累计天数以验证 30 天里程碑与星星展示
    public func setModuleCheckInDaysForTesting(moduleId: String, days: Int) {
        if let mIdx = customModules.firstIndex(where: { $0.id == moduleId }) {
            customModules[mIdx].totalCheckInDays = max(0, days)
            saveCustomModules()
        }
    }
    
    public func toggleEntryInModule(moduleId: String, entryId: UUID) {
        incrementEntryCountInModule(moduleId: moduleId, entryId: entryId)
    }
    
    public func deleteEntryFromModule(moduleId: String, entryId: UUID) {
        if let mIdx = customModules.firstIndex(where: { $0.id == moduleId }) {
            customModules[mIdx].entries.removeAll { $0.id == entryId }
            HapticManager.shared.impact(.light)
        }
    }
    
    public func resetAllEntriesInModule(moduleId: String) {
        if let mIdx = customModules.firstIndex(where: { $0.id == moduleId }) {
            for i in 0..<customModules[mIdx].entries.count {
                customModules[mIdx].entries[i].isCompleted = false
                customModules[mIdx].entries[i].count = 0
                customModules[mIdx].entries[i].lastCheckedInAt = nil
            }
            HapticManager.shared.notification(.warning)
        }
    }

    public func clearAllEntriesInModule(moduleId: String) {
        if let mIdx = customModules.firstIndex(where: { $0.id == moduleId }) {
            customModules[mIdx].entries.removeAll()
            HapticManager.shared.notification(.warning)
        }
    }

    // 系统内置的常用习惯名称，用于严格去重，避免在“我的自定义打卡”中混入系统内置项目
    public static let builtinHabitNames: Set<String> = [
        // 简体 & 繁體中文
        "跑步", "喝水", "看书", "看書", "早睡", "早睡早起", "多邻国", "多鄰國", "吃药", "吃藥",
        "冥想", "在家做饭", "在家做飯", "在家吃饭", "记账", "記帳", "耐心带娃", "耐心帶娃",
        "照顾宠物", "照顧寵物", "整理房间", "整理房間", "锻炼身体", "鍛煉身體", "鍛鍊身體",
        "咖啡茶饮", "咖啡茶飲", "瑜伽",
        // English
        "run", "water", "read", "sleep", "duolingo", "meds", "meditate", "cook", "budget",
        "kids", "pet care", "tidy up", "yoga", "workout", "coffee/tea",
        // 日本語
        "ランニング", "朝ラン", "水分補給", "読書", "早寝", "服薬", "瞑想", "自炊", "家計簿",
        "子育て", "育児", "ペットの世話", "部屋の片付け", "お片付け", "ヨガ", "運動", "カフェ・お茶", "コーヒー・お茶",
        // 한국어
        "달리기", "러닝", "물 마시기", "독서", "일찍 자기", "듀오링고", "약 복용", "약 먹기", "명상",
        "집밥 먹기", "집밥", "가계부", "육아", "반려동물 돌보기", "반려동물", "방 정리", "요가", "운동하기", "운동", "커피/차",
        // Español
        "correr", "agua", "leer", "dormir", "medicina", "meditar", "cocinar", "gastos",
        "hijos", "mascotas", "ordenar", "ejercicio", "café/té",
        // Français
        "courir", "eau", "lire", "dormir tôt", "médicaments", "méditer", "cuisiner",
        "enfants", "animaux", "ranger", "sport", "café/thé",
        // Deutsch
        "laufen", "wasser", "lesen", "schlafen", "medizin", "meditieren", "kochen",
        "haushaltsbuch", "haushalt", "kinderzeit", "haustier", "aufräumen", "kaffee/tee",
        // 通用关键词
        "打卡", "倒数", "自定义", "自訂", "habits", "check-in", "習慣", "습관", "hábitos", "habitudes", "gewohnheiten", "custom"
    ]

    // MARK: - Custom Habit Presets CRUD
    public func addCustomHabitPreset(name: String, icon: String, detail: String = "") {
        let cleanName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanName.isEmpty else { return }

        // 严格去重：如果该项目属于系统内置常用习惯，绝不重复添加至自定义打卡列表中！
        if DataStore.builtinHabitNames.contains(cleanName.lowercased()) {
            return
        }

        if let idx = userCustomHabitPresets.firstIndex(where: { $0.name.caseInsensitiveCompare(cleanName) == .orderedSame }) {
            userCustomHabitPresets[idx].icon = icon
            userCustomHabitPresets[idx].defaultDetail = detail
        } else {
            userCustomHabitPresets.insert(CustomPresetItem(icon: icon, name: cleanName, label: cleanName, defaultDetail: detail), at: 0)
        }
        saveCustomPresets()
        HapticManager.shared.notification(.success)
    }
    
    public func removeCustomHabitPreset(id: UUID) {
        userCustomHabitPresets.removeAll { $0.id == id }
        saveCustomPresets()
        HapticManager.shared.impact(.light)
    }
    
    // MARK: - Persistence Engine
    private func saveTodos() {
        guard !isLoading else { return }
        save(todos, fileName: "todos.json")
        WidgetSync.sync(store: self)
    }
    private func saveNotes() {
        guard !isLoading else { return }
        save(stickyNotes, fileName: "notes.json")
    }
    private func saveVault() {
        guard !isLoading else { return }
        save(vaultItems, fileName: "vault.json")
    }
    private func saveGrocery() {
        guard !isLoading else { return }
        save(groceryItems, fileName: "grocery.json")
        WidgetSync.sync(store: self)
    }
    private func saveFrequentGrocery() {
        guard !isLoading else { return }
        save(frequentGroceryList, fileName: "frequent_grocery.json")
    }
    private func saveWishlist() {
        guard !isLoading else { return }
        save(wishlistItems, fileName: "wishlist.json")
        WidgetSync.sync(store: self)
    }
    private func saveCustomModules() {
        guard !isLoading else { return }
        save(customModules, fileName: "custom_modules.json")
        NotificationManager.shared.rescheduleHabitReminders(modules: customModules)
        WidgetSync.sync(store: self)
    }
    private func saveCustomPresets() {
        guard !isLoading else { return }
        save(userCustomHabitPresets, fileName: "custom_presets.json")
    }
    
    private func save<T: Encodable>(_ data: T, fileName: String) {
        let url = documentsDirectory.appendingPathComponent(fileName)
        do {
            let encoded = try JSONEncoder().encode(data)
            try encoded.write(to: url, options: .atomic)
        } catch {
            print("[DataStore] Failed to save \(fileName): \(error)")
        }
    }
    
    private func load<T: Decodable>(fileName: String) -> T? {
        let url = documentsDirectory.appendingPathComponent(fileName)
        guard fileManager.fileExists(atPath: url.path) else { return nil }
        do {
            let data = try Data(contentsOf: url)
            return try JSONDecoder().decode(T.self, from: data)
        } catch {
            print("[DataStore] Failed to load \(fileName): \(error)")
        }
        return nil
    }
    
    private func loadAll() {
        isLoading = true
        defer { isLoading = false }
        if let savedTodos: [TodoItem] = load(fileName: "todos.json") { todos = savedTodos }
        if let savedNotes: [StickyNoteItem] = load(fileName: "notes.json") { stickyNotes = savedNotes }
        if let savedVault: [VaultItem] = load(fileName: "vault.json") { vaultItems = savedVault }
        if let savedGrocery: [GroceryItem] = load(fileName: "grocery.json") { groceryItems = savedGrocery }
        if let savedFrequent: [GroceryItem] = load(fileName: "frequent_grocery.json") { frequentGroceryList = savedFrequent } else { frequentGroceryList = [] }
        if let savedWishlist: [WishlistItem] = load(fileName: "wishlist.json") { wishlistItems = savedWishlist }
        if let savedPresets: [CustomPresetItem] = load(fileName: "custom_presets.json") { userCustomHabitPresets = savedPresets }
        
        if let savedCustom: [CustomModuleCard] = load(fileName: "custom_modules.json") {
            customModules = savedCustom
        }
        // 初始化两个可自由定制的预设卡片 (打卡 & 倒数)
        if customModules.count < 2 {
            var modules = customModules
            if !modules.contains(where: { $0.id == "custom_1" }) {
                modules.append(CustomModuleCard(id: "custom_1", title: "打卡", icon: "🎯", colorHex: "#E0F2FE", entries: [], mode: "checkin"))
            }
            if !modules.contains(where: { $0.id == "custom_2" }) {
                modules.append(CustomModuleCard(id: "custom_2", title: "倒数", icon: "⏳", colorHex: "#FFE4E6", entries: [], mode: "countdown"))
            }
            customModules = modules
        }
        
        // 严格清除自定义习惯列表中任何与内置常用图标重复的内容，避免重复出现
        userCustomHabitPresets.removeAll { DataStore.builtinHabitNames.contains($0.name.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()) }
        
        // 彻底清除任何残留的历史测试数据（如 "Car wash" 等意外项目）
        for i in 0..<customModules.count {
            customModules[i].entries.removeAll { $0.title.lowercased() == "car wash" }
        }
        userCustomHabitPresets.removeAll { $0.name.lowercased() == "car wash" || $0.label.lowercased() == "car wash" }
        
        // 彻底清空历史默认假数据，确保默认库存为 0
        if !UserDefaults.standard.bool(forKey: "has_cleared_frequent_defaults_v2") {
            frequentGroceryList = []
            saveFrequentGrocery()
            UserDefaults.standard.set(true, forKey: "has_cleared_frequent_defaults_v2")
        }
        
        // 彻底清空打卡模块历史项目，确保默认为 0 条，用户自主挑选后放进去列成一列
        if !UserDefaults.standard.bool(forKey: "has_cleared_all_custom_entries_v5") {
            for i in 0..<customModules.count {
                customModules[i].entries.removeAll()
            }
            saveCustomModules()
            UserDefaults.standard.set(true, forKey: "has_cleared_all_custom_entries_v5")
        }
        
        // 彻底纠正历史脏数据 what a day
        if let idx = customModules.firstIndex(where: { $0.id == "custom_1" }) {
            let current = customModules[idx].title.lowercased().trimmingCharacters(in: .whitespacesAndNewlines)
            if current == "what a day" || current == "whataday" {
                customModules[idx].title = "打卡"
                customModules[idx].icon = "🎯"
                saveCustomModules()
            }
        }
        
        // 自动去重打卡清单中的重复同名项目（保留最新状态）
        for i in 0..<customModules.count {
            var seenTitles = Set<String>()
            var uniqueEntries: [CustomEntryItem] = []
            for entry in customModules[i].entries {
                let key = entry.title.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
                if !seenTitles.contains(key) {
                    seenTitles.insert(key)
                    uniqueEntries.append(entry)
                }
            }
            if uniqueEntries.count != customModules[i].entries.count {
                customModules[i].entries = uniqueEntries
                saveCustomModules()
            }
        }

        // 同步刷新跨天/过24小时的习惯状态
        refreshHabitStatesIfNeeded()
    }
    
    public func clearAllFrequentGrocery() {
        frequentGroceryList.removeAll()
        HapticManager.shared.notification(.warning)
    }
    
    // MARK: - 全局清空所有数据（彻底重置为默认纯净状态）
    public func clearAllData() {
        todos.removeAll()
        stickyNotes.removeAll()
        vaultItems.removeAll()
        groceryItems.removeAll()
        frequentGroceryList.removeAll()
        wishlistItems.removeAll()
        userCustomHabitPresets.removeAll()
        customModules = [
            CustomModuleCard(id: "custom_1", title: AppLanguageManager.shared.tr("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten"), icon: "🎯", colorHex: "#E0F2FE", entries: [], mode: "checkin"),
            CustomModuleCard(id: "custom_2", title: AppLanguageManager.shared.tr("倒数", "倒數", "Countdown", "カウントダウン", "디데이", "Cuenta atrás", "Compte à rebours", "Countdown"), icon: "⏳", colorHex: "#FFE4E6", entries: [], mode: "countdown")
        ]
        saveTodos()
        saveNotes()
        saveVault()
        saveGrocery()
        saveFrequentGrocery()
        saveWishlist()
        saveCustomPresets()
        saveCustomModules()
        HapticManager.shared.notification(.warning)
    }
    
    // MARK: - Preset Sample Data for First Launch (Disabled - Completely Clean & Empty by Default)
    public func seedSampleData() {
        clearAllData()
    }
}