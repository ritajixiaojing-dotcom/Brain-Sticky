//
//  MindOSModels.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import Foundation
import SwiftUI

// MARK: - 极简双字分区
public enum OmniCategory: String, Codable, CaseIterable, Identifiable {
    case urgentTodo = "待办"
    case stickyNote = "日常"
    case passwordVault = "密码"
    case grocery = "买菜"
    case wishlist = "剁手"
    
    public var id: String { rawValue }
    
    public var icon: String {
        switch self {
        case .urgentTodo: return "checklist"
        case .stickyNote: return "sparkles"
        case .passwordVault: return "lock.fill"
        case .grocery: return "cart.fill"
        case .wishlist: return "gift.fill"
        }
    }
    
    public var themeColor: Color {
        switch self {
        case .urgentTodo: return BentoColors.urgentCoral
        case .stickyNote: return BentoColors.noteAmber
        case .passwordVault: return BentoColors.vaultViolet
        case .grocery: return BentoColors.groceryMint
        case .wishlist: return BentoColors.wishlistRuby
        }
    }
}

// MARK: - 1. 待办 (Todos)
public enum TodoPriority: String, Codable, CaseIterable {
    case urgent = "紧急"
    case normal = "日常"
    case someday = "随缘"
    
    public var color: Color {
        switch self {
        case .urgent: return BentoColors.urgentCoral
        case .normal: return BentoColors.noteAmber
        case .someday: return BentoColors.omniElectric
        }
    }
    
    public func localized(lang: AppLanguage = AppLanguageManager.shared.currentLanguage) -> String {
        switch self {
        case .urgent: return lang.pick("紧急", "緊急", "Urgent", "緊急", "긴급", "Urgente", "Urgent", "Dringend")
        case .normal: return lang == .chinese ? "日常" : lang.pick("普通", "普通", "Normal", "通常", "보통", "Normal", "Normal", "Normal")
        case .someday: return lang.pick("随缘", "隨緣", "Someday", "いつか", "언젠가", "Algún día", "Un jour", "Irgendwann")
        }
    }
}

public struct TodoItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var title: String
    public var isCompleted: Bool
    public var dueDate: Date?
    public var priority: TodoPriority
    public var reminderMinutes: Int?
    public var createdAt: Date
    
    public init(
        id: UUID = UUID(),
        title: String,
        isCompleted: Bool = false,
        dueDate: Date? = nil,
        priority: TodoPriority = .normal,
        reminderMinutes: Int? = nil,
        createdAt: Date = Date()
    ) {
        self.id = id
        self.title = title
        self.isCompleted = isCompleted
        self.dueDate = dueDate
        self.priority = priority
        self.reminderMinutes = reminderMinutes
        self.createdAt = createdAt
    }
}

// MARK: - 2. 点滴 (Moments & Drops)
public struct StickyNoteItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var content: String
    public var moodEmoji: String
    public var colorHex: String
    public var textColorHex: String?
    public var isPinned: Bool
    public var isEphemeral: Bool
    public var createdAt: Date
    
    public init(
        id: UUID = UUID(),
        content: String,
        moodEmoji: String = "💡",
        colorHex: String = "#FFF7D1",
        textColorHex: String? = "#1E293B",
        isPinned: Bool = false,
        isEphemeral: Bool = false,
        createdAt: Date = Date()
    ) {
        self.id = id
        self.content = content
        self.moodEmoji = moodEmoji
        self.colorHex = colorHex
        self.textColorHex = textColorHex
        self.isPinned = isPinned
        self.isEphemeral = isEphemeral
        self.createdAt = createdAt
    }
}

// MARK: - 3. 密码 (Vault)
public enum VaultCategory: String, Codable, CaseIterable, Identifiable {
    case drop = "日常"
    case custom = "密码"
    
    public var id: String { rawValue }
    
    public var icon: String {
        switch self {
        case .drop: return "sparkles"
        case .custom: return "key.fill"
        }
    }
    
    public var defaultAccountLabel: String { "备注说明" }
    public var defaultSecretLabel: String { "密码" }
}

public struct VaultItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var title: String
    public var category: VaultCategory
    public var accountOrKey: String
    public var secretValue: String
    public var notes: String
    public var updatedAt: Date
    public var isMasked: Bool
    
    public init(
        id: UUID = UUID(),
        title: String,
        category: VaultCategory = .custom,
        accountOrKey: String = "",
        secretValue: String,
        notes: String = "",
        updatedAt: Date = Date(),
        isMasked: Bool = false
    ) {
        self.id = id
        self.title = title
        self.category = category
        self.accountOrKey = accountOrKey
        self.secretValue = secretValue
        self.notes = notes
        self.updatedAt = updatedAt
        self.isMasked = isMasked
    }
    
    enum CodingKeys: String, CodingKey {
        case id, title, category, accountOrKey, secretValue, notes, updatedAt, isMasked
    }
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.id = try container.decodeIfPresent(UUID.self, forKey: .id) ?? UUID()
        self.title = try container.decodeIfPresent(String.self, forKey: .title) ?? ""
        self.category = try container.decodeIfPresent(VaultCategory.self, forKey: .category) ?? .custom
        self.accountOrKey = try container.decodeIfPresent(String.self, forKey: .accountOrKey) ?? ""
        self.secretValue = try container.decodeIfPresent(String.self, forKey: .secretValue) ?? ""
        self.notes = try container.decodeIfPresent(String.self, forKey: .notes) ?? ""
        self.updatedAt = try container.decodeIfPresent(Date.self, forKey: .updatedAt) ?? Date()
        self.isMasked = try container.decodeIfPresent(Bool.self, forKey: .isMasked) ?? false
    }
}

// MARK: - 4. 买菜 (Grocery)
public enum GroceryAisle: String, Codable, CaseIterable, Identifiable {
    case produce = "果蔬"
    case meat = "肉禽"
    case dairy = "乳品"
    case snacks = "零食"
    case essentials = "粮油"
    case daily = "百货"
    case others = "其他"
    
    public var id: String { rawValue }
    
    public var icon: String {
        switch self {
        case .produce: return "🥬"
        case .meat: return "🥩"
        case .dairy: return "🥛"
        case .snacks: return "🍿"
        case .essentials: return "🌾"
        case .daily: return "🧴"
        case .others: return "📦"
        }
    }
    
    public var cuteTitle: String {
        "\(icon) \(localized())"
    }
    
    public func localized(lang: AppLanguage = AppLanguageManager.shared.currentLanguage) -> String {
        switch self {
        case .produce: return lang.pick("果蔬", "蔬果", "Produce", "青果", "채소·과일", "Frutas y verduras", "Primeurs", "Obst & Gemüse")
        case .meat: return lang.pick("肉禽", "肉禽", "Meat", "肉類", "정육", "Carnes", "Viandes", "Fleisch")
        case .dairy: return lang.pick("乳品", "乳品", "Dairy", "乳製品", "유제품", "Lácteos", "Crèmerie", "Milchprodukte")
        case .snacks: return lang.pick("零食", "零食", "Snacks", "お菓子", "간식", "Snacks", "Snacks", "Snacks")
        case .essentials: return lang.pick("粮油", "糧油", "Pantry", "調味料", "식료품", "Despensa", "Épicerie", "Vorrat")
        case .daily: return lang.pick("百货", "百貨", "Daily", "日用品", "생활용품", "Hogar", "Maison", "Haushalt")
        case .others: return lang.pick("其他", "其他", "Other", "その他", "기타", "Otros", "Autres", "Sonstiges")
        }
    }
}

public struct GroceryItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var name: String
    public var aisle: GroceryAisle
    public var quantity: String
    public var isBought: Bool
    public var isFrequent: Bool
    public var createdAt: Date
    
    public init(
        id: UUID = UUID(),
        name: String,
        aisle: GroceryAisle = .others,
        quantity: String = "1",
        isBought: Bool = false,
        isFrequent: Bool = false,
        createdAt: Date = Date()
    ) {
        self.id = id
        self.name = name
        self.aisle = aisle
        self.quantity = quantity
        self.isBought = isBought
        self.isFrequent = isFrequent
        self.createdAt = createdAt
    }
}

// MARK: - 5. 心愿 / 剁手 (Wishlist & Currencies)
public enum WishlistCurrency: String, Codable, CaseIterable, Identifiable {
    case cny = "¥" // 元
    case usd = "$" // 美元
    case jpy = "円" // 日币
    case eur = "€" // 欧元
    
    public var id: String { rawValue }
    
    public var name: String {
        switch self {
        case .cny: return AppLanguageManager.shared.tr("元", "元", "CNY", "元", "위안", "CNY", "CNY", "CNY")
        case .usd: return AppLanguageManager.shared.tr("美元", "美元", "USD", "米ドル", "달러", "USD", "USD", "USD")
        case .jpy: return AppLanguageManager.shared.tr("日币", "日圓", "JPY", "日本円", "엔", "JPY", "JPY", "JPY")
        case .eur: return AppLanguageManager.shared.tr("欧元", "歐元", "EUR", "ユーロ", "유로", "EUR", "EUR", "EUR")
        }
    }
    
    public var symbol: String { rawValue }
    
    public func formatted(_ price: Double) -> String {
        let isWhole = abs(price.truncatingRemainder(dividingBy: 1)) < 0.001
        let magStr: String
        if isWhole {
            magStr = String(format: "%.0f", abs(price))
        } else {
            var s = String(format: "%.2f", abs(price))
            while s.contains(".") && (s.hasSuffix("0") || s.hasSuffix(".")) {
                s.removeLast()
            }
            magStr = s
        }
        let sign = price < -0.0001 ? "-" : ""
        if self == .jpy {
            return "\(sign)\(magStr) 円"
        } else {
            return "\(sign)\(symbol)\(magStr)"
        }
    }

    public static func formatEditablePrice(_ price: Double) -> String {
        guard price != 0 else { return "" }
        if abs(price.truncatingRemainder(dividingBy: 1)) < 0.001 {
            return String(format: "%.0f", price)
        }
        var s = String(format: "%.2f", price)
        while s.contains(".") && (s.hasSuffix("0") || s.hasSuffix(".")) {
            s.removeLast()
        }
        return s
    }

    public static func parsePrice(_ raw: String) -> Double {
        let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return 0.0 }
        let normalized: String
        if trimmed.contains(",") && !trimmed.contains(".") {
            let parts = trimmed.split(separator: ",", omittingEmptySubsequences: false)
            if parts.count == 2 && (1...2).contains(parts[1].count) && parts[1].allSatisfy({ $0.isNumber }) {
                normalized = "\(parts[0]).\(parts[1])"
            } else {
                normalized = trimmed.replacingOccurrences(of: ",", with: "")
            }
        } else {
            normalized = trimmed.replacingOccurrences(of: ",", with: "")
        }
        guard let value = Double(normalized), !value.isNaN, value.isFinite else { return 0.0 }
        return value == -0.0 ? 0.0 : value
    }
    
    public static func fromSymbol(_ symbol: String) -> WishlistCurrency {
        switch symbol {
        case "$", "USD": return .usd
        case "円", "JPY", "JP¥": return .jpy
        case "€", "EUR": return .eur
        default: return .cny
        }
    }
}

public struct WishlistItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var title: String
    public var targetPrice: Double
    public var currency: String
    public var coolOffDaysTotal: Int
    public var coolOffStartDate: Date
    public var notes: String
    public var buyUrl: String
    public var isPurchased: Bool
    public var isAbandoned: Bool
    public var category: String
    
    public init(
        id: UUID = UUID(),
        title: String,
        targetPrice: Double = 0.0,
        currency: String = "¥",
        coolOffDaysTotal: Int = 14,
        coolOffStartDate: Date = Date(),
        notes: String = "",
        buyUrl: String = "",
        isPurchased: Bool = false,
        isAbandoned: Bool = false,
        category: String = "好物"
    ) {
        self.id = id
        self.title = title
        self.targetPrice = targetPrice
        self.currency = currency
        self.coolOffDaysTotal = coolOffDaysTotal
        self.coolOffStartDate = coolOffStartDate
        self.notes = notes
        self.buyUrl = buyUrl
        self.isPurchased = isPurchased
        self.isAbandoned = isAbandoned
        self.category = category
    }
    
    enum CodingKeys: String, CodingKey {
        case id, title, targetPrice, currency, coolOffDaysTotal, coolOffStartDate, notes, buyUrl, isPurchased, isAbandoned, category
    }
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.id = try container.decodeIfPresent(UUID.self, forKey: .id) ?? UUID()
        self.title = try container.decodeIfPresent(String.self, forKey: .title) ?? ""
        self.targetPrice = try container.decodeIfPresent(Double.self, forKey: .targetPrice) ?? 0.0
        self.currency = try container.decodeIfPresent(String.self, forKey: .currency) ?? "¥"
        self.coolOffDaysTotal = try container.decodeIfPresent(Int.self, forKey: .coolOffDaysTotal) ?? 14
        self.coolOffStartDate = try container.decodeIfPresent(Date.self, forKey: .coolOffStartDate) ?? Date()
        self.notes = try container.decodeIfPresent(String.self, forKey: .notes) ?? ""
        self.buyUrl = try container.decodeIfPresent(String.self, forKey: .buyUrl) ?? ""
        self.isPurchased = try container.decodeIfPresent(Bool.self, forKey: .isPurchased) ?? false
        self.isAbandoned = try container.decodeIfPresent(Bool.self, forKey: .isAbandoned) ?? false
        self.category = try container.decodeIfPresent(String.self, forKey: .category) ?? "好物"
    }
    
    public var daysRemaining: Int {
        if coolOffDaysTotal >= 9999 { return 9999 }
        let calendar = Calendar.current
        let elapsed = calendar.dateComponents([.day], from: coolOffStartDate, to: Date()).day ?? 0
        let remaining = coolOffDaysTotal - elapsed
        return max(0, remaining)
    }
    
    public var coolOffProgress: Double {
        guard coolOffDaysTotal > 0 else { return 1.0 }
        let calendar = Calendar.current
        let elapsed = calendar.dateComponents([.day], from: coolOffStartDate, to: Date()).day ?? 0
        return min(1.0, max(0.0, Double(elapsed) / Double(coolOffDaysTotal)))
    }
}

// MARK: - 6. 自定义功能模块 (Custom Modular Cards)
public struct CustomEntryItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var title: String
    public var icon: String // 每个打卡项独立的专属 Icon
    public var detail: String
    public var isCompleted: Bool
    public var targetDate: Date?
    public var count: Int
    public var createdAt: Date
    public var lastCheckedInAt: Date?
    public var streakDays: Int
    public var totalDays: Int
    public var historyDates: [String]
    
    public init(
        id: UUID = UUID(),
        title: String,
        icon: String = "🎯",
        detail: String = "",
        isCompleted: Bool = false,
        targetDate: Date? = nil,
        count: Int = 0,
        createdAt: Date = Date(),
        lastCheckedInAt: Date? = nil,
        streakDays: Int = 0,
        totalDays: Int = 0,
        historyDates: [String] = []
    ) {
        self.id = id
        self.title = title
        self.icon = (icon.isEmpty || icon == "🎯") ? CustomEntryItem.suggestIcon(for: title) : icon
        self.detail = detail
        self.isCompleted = isCompleted
        self.targetDate = targetDate
        self.count = count
        self.createdAt = createdAt
        self.lastCheckedInAt = lastCheckedInAt
        self.streakDays = streakDays
        self.totalDays = totalDays
        self.historyDates = historyDates
    }
    
    enum CodingKeys: String, CodingKey {
        case id, title, icon, detail, isCompleted, targetDate, count, createdAt, lastCheckedInAt
        case streakDays, totalDays, historyDates
    }
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.id = try container.decodeIfPresent(UUID.self, forKey: .id) ?? UUID()
        self.title = try container.decodeIfPresent(String.self, forKey: .title) ?? ""
        let decodedIcon = try container.decodeIfPresent(String.self, forKey: .icon)
        self.icon = (decodedIcon == nil || decodedIcon!.isEmpty) ? CustomEntryItem.suggestIcon(for: self.title) : decodedIcon!
        self.detail = try container.decodeIfPresent(String.self, forKey: .detail) ?? ""
        self.isCompleted = try container.decodeIfPresent(Bool.self, forKey: .isCompleted) ?? false
        self.targetDate = try container.decodeIfPresent(Date.self, forKey: .targetDate)
        self.count = try container.decodeIfPresent(Int.self, forKey: .count) ?? 0
        self.createdAt = try container.decodeIfPresent(Date.self, forKey: .createdAt) ?? Date()
        self.lastCheckedInAt = try container.decodeIfPresent(Date.self, forKey: .lastCheckedInAt)
        self.streakDays = try container.decodeIfPresent(Int.self, forKey: .streakDays) ?? 0
        self.totalDays = try container.decodeIfPresent(Int.self, forKey: .totalDays) ?? 0
        self.historyDates = try container.decodeIfPresent([String].self, forKey: .historyDates) ?? []
    }
    
    /// 检查是否在 24 小时内已打卡
    public var isWithin24Hours: Bool {
        guard let last = lastCheckedInAt else { return false }
        return Date().timeIntervalSince(last) < 24 * 3600
    }

    /// 统一判断是否处于当前已打卡状态（同时驱动首页卡片、习惯行与脑雾云朵数量）
    public func isCheckedInActive(now: Date = Date()) -> Bool {
        guard isCompleted || count >= 1 else { return false }
        if let last = lastCheckedInAt {
            return now.timeIntervalSince(last) < 24 * 3600
        }
        return isCompleted && Calendar.current.isDate(createdAt, inSameDayAs: now)
    }

    public var isCheckedInToday: Bool {
        isCheckedInActive()
    }

    public var isCheckedInWithin24Hours: Bool {
        isCheckedInActive()
    }

    /// 距离 24 小时后的下一次打卡剩余时间字符串
    public func nextCheckInCountdown(lang: AppLanguage = AppLanguageManager.shared.currentLanguage) -> String {
        guard let last = lastCheckedInAt else {
            return lang.pick(
                "24小时后可再次打卡",
                "24小時後可再次打卡",
                "Next check-in in 24h",
                "24時間後に再チェック可能",
                "24시간 후 다시 체크인",
                "Próximo registro en 24h",
                "Prochain dans 24 h",
                "Nächster Check-in in 24 Std."
            )
        }
        let elapsed = Date().timeIntervalSince(last)
        let total24h: TimeInterval = 24 * 3600
        if elapsed >= total24h {
            return lang.pick(
                "已满24小时，可再次打卡 ✨",
                "已滿24小時，可再次打卡 ✨",
                "24h reached, ready for next check-in ✨",
                "24時間経過・+1できます ✨",
                "24시간 경과 · 다시 체크인 가능 ✨",
                "¡24h cumplidas, listo para +1! ✨",
                "24 h écoulées · prêt pour +1 ✨",
                "24 Std. um · bereit für +1 ✨"
            )
        }
        let remaining = total24h - elapsed
        let hours = Int(remaining) / 3600
        let minutes = max(1, (Int(remaining) % 3600) / 60)
        return lang.pick(
            hours > 0 ? "24小时倒数：\(hours)小时\(minutes)分后可再次打卡" : "24小时倒数：\(minutes)分钟后可再次打卡",
            hours > 0 ? "24小時倒數：\(hours)小時\(minutes)分後可再次打卡" : "24小時倒數：\(minutes)分鐘後可再次打卡",
            hours > 0 ? "Next check-in in \(hours)h \(minutes)m" : "Next check-in in \(minutes)m",
            hours > 0 ? "次のチェックインまで \(hours)時間\(minutes)分" : "次のチェックインまで \(minutes)分",
            hours > 0 ? "다음 체크인까지 \(hours)시간 \(minutes)분" : "다음 체크인까지 \(minutes)분",
            hours > 0 ? "Próximo registro en \(hours)h \(minutes)m" : "Próximo registro en \(minutes)m",
            hours > 0 ? "Prochain dans \(hours) h \(minutes) min" : "Prochain dans \(minutes) min",
            hours > 0 ? "Nächster Check-in in \(hours) Std. \(minutes) Min." : "Nächster Check-in in \(minutes) Min."
        )
    }
    
    public static func suggestIcon(for text: String) -> String {
        let lower = text.lowercased()
        if lower.contains("水") || lower.contains("water") || lower.contains("drink") { return "💧" }
        if lower.contains("书") || lower.contains("读") || lower.contains("read") || lower.contains("book") { return "📖" }
        if lower.contains("跑") || lower.contains("run") || lower.contains("运动") || lower.contains("练") || lower.contains("gym") || lower.contains("健身") { return "🏃" }
        if lower.contains("睡") || lower.contains("sleep") || lower.contains("晚安") || lower.contains("早起") || lower.contains("起") { return "🌙" }
        if lower.contains("多邻国") || lower.contains("duolingo") || lower.contains("鸟") { return "🦉" }
        if lower.contains("词") || lower.contains("背") || lower.contains("学") || lower.contains("study") || lower.contains("英") || lower.contains("语") { return "🦉" }
        if lower.contains("药") || lower.contains("维生素") || lower.contains("pill") { return "💊" }
        if lower.contains("咖啡") || lower.contains("茶") || lower.contains("tea") || lower.contains("coffee") { return "☕️" }
        if lower.contains("钱") || lower.contains("存") || lower.contains("薪") || lower.contains("pay") || lower.contains("理财") { return "💰" }
        if lower.contains("娃") || lower.contains("宝") || lower.contains("儿") || lower.contains("孩") || lower.contains("baby") || lower.contains("kid") { return "👶" }
        if lower.contains("猫") || lower.contains("狗") || lower.contains("宠") || lower.contains("pet") { return "🐾" }
        if lower.contains("生") || lower.contains("日") || lower.contains("birthday") || lower.contains("party") { return "🎂" }
        if lower.contains("冥想") || lower.contains("放") || lower.contains("瑜伽") { return "🧘" }
        if lower.contains("家") || lower.contains("饭") || lower.contains("做饭") || lower.contains("厨") || lower.contains("餐") { return "🍳" }
        if lower.contains("果") || lower.contains("蔬") || lower.contains("沙拉") || lower.contains("eat") { return "🍎" }
        if lower.contains("琴") || lower.contains("乐") || lower.contains("歌") { return "🎸" }
        if lower.contains("行") || lower.contains("飞") || lower.contains("游") || lower.contains("travel") { return "✈️" }
        if lower.contains("恋") || lower.contains("爱") || lower.contains("纪念") || lower.contains("love") { return "❤️" }
        if lower.contains("洁") || lower.contains("扫") || lower.contains("家务") || lower.contains("整") { return "🧹" }
        if lower.contains("山") || lower.contains("海") || lower.contains("爬") || lower.contains("锻炼") { return "⛰️" }
        if lower.contains("骑") || lower.contains("车") || lower.contains("bike") { return "🚴" }
        return "🎯"
    }
    
    public var daysUntilTarget: Int? {
        guard let targetDate = targetDate else { return nil }
        let calendar = Calendar.current
        let start = calendar.startOfDay(for: Date())
        let end = calendar.startOfDay(for: targetDate)
        return calendar.dateComponents([.day], from: start, to: end).day
    }
}

public struct AlreadyCheckedInInfo: Identifiable {
    public let id = UUID()
    public let title: String
    public let icon: String
    
    public init(title: String, icon: String) {
        self.title = title
        self.icon = icon
    }
}

public struct CustomModuleCard: Identifiable, Codable, Hashable {
    public var id: String // "custom_1", "custom_2"
    public var title: String // e.g. "打卡", "倒数"
    public var icon: String // "🎯", "⏳", "💧", "📚", etc.
    public var colorHex: String
    public var entries: [CustomEntryItem]
    public var mode: String // "checkin" | "countdown" | "general"
    public var totalCheckInDays: Int // 累计打卡天数
    public var checkInHistoryDates: [String] // 历史打卡日期列表 (yyyy-MM-dd)
    
    /// 每满 30 天奖励一个星星 ⭐
    public var starCount: Int {
        totalCheckInDays / 30
    }
    
    public init(
        id: String,
        title: String,
        icon: String = "🎯",
        colorHex: String = "#E0F2FE",
        entries: [CustomEntryItem] = [],
        mode: String = "checkin",
        totalCheckInDays: Int = 0,
        checkInHistoryDates: [String] = []
    ) {
        self.id = id
        self.title = title
        self.icon = icon
        self.colorHex = colorHex
        self.entries = entries
        self.mode = mode
        self.totalCheckInDays = totalCheckInDays
        self.checkInHistoryDates = checkInHistoryDates
    }
    
    enum CodingKeys: String, CodingKey {
        case id, title, icon, colorHex, entries, mode, totalCheckInDays, checkInHistoryDates
    }
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.id = try container.decodeIfPresent(String.self, forKey: .id) ?? "custom_1"
        self.title = try container.decodeIfPresent(String.self, forKey: .title) ?? "打卡"
        self.icon = try container.decodeIfPresent(String.self, forKey: .icon) ?? "🎯"
        self.colorHex = try container.decodeIfPresent(String.self, forKey: .colorHex) ?? "#E0F2FE"
        self.entries = try container.decodeIfPresent([CustomEntryItem].self, forKey: .entries) ?? []
        self.mode = try container.decodeIfPresent(String.self, forKey: .mode) ?? "checkin"
        self.totalCheckInDays = try container.decodeIfPresent(Int.self, forKey: .totalCheckInDays) ?? 0
        self.checkInHistoryDates = try container.decodeIfPresent([String].self, forKey: .checkInHistoryDates) ?? []
    }
}

public struct CustomPresetItem: Identifiable, Codable, Hashable {
    public var id: UUID
    public var icon: String
    public var name: String
    public var label: String
    public var defaultDetail: String
    
    public init(id: UUID = UUID(), icon: String, name: String, label: String, defaultDetail: String = "") {
        self.id = id
        self.icon = icon
        self.name = name
        self.label = label
        self.defaultDetail = defaultDetail
    }
}