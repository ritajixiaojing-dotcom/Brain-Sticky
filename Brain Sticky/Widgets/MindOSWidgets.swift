//
//  MindOSWidgets.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import WidgetKit
import SwiftUI

// MARK: - 1. Urgent Todo Widget
struct UrgentTodoTimelineProvider: TimelineProvider {
    func placeholder(in context: Context) -> UrgentTodoEntry {
        UrgentTodoEntry(date: Date(), urgentTitle: "厨房小火炖汤 (15分钟)", remainingCount: 2)
    }

    func getSnapshot(in context: Context, completion: @escaping (UrgentTodoEntry) -> ()) {
        let entry = UrgentTodoEntry(date: Date(), urgentTitle: "厨房小火炖汤 (15分钟)", remainingCount: 2)
        completion(entry)
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<UrgentTodoEntry>) -> ()) {
        let entry = UrgentTodoEntry(date: Date(), urgentTitle: "10分钟后关火、取快递", remainingCount: 3)
        let timeline = Timeline(entries: [entry], policy: .after(Date().addingTimeInterval(300)))
        completion(timeline)
    }
}

struct UrgentTodoEntry: TimelineEntry {
    let date: Date
    let urgentTitle: String
    let remainingCount: Int
}

struct UrgentTodoWidgetEntryView: View {
    var entry: UrgentTodoTimelineProvider.Entry
    @Environment(\.widgetFamily) var family

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                ZStack {
                    Circle().fill(Color.red.opacity(0.15)).frame(width: 24, height: 24)
                    Image(systemName: "bolt.fill")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(.red)
                }
                Text(AppLanguageManager.shared.tr("待办闪念", "待辦閃念", "Quick Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben"))
                    .font(.system(size: 13, weight: .bold, design: .rounded))
                Spacer()
                Text("\(entry.remainingCount)")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background(Color.red)
                    .clipShape(Capsule())
            }
            
            Text(entry.urgentTitle)
                .font(.system(size: 13, weight: .medium, design: .rounded))
                .foregroundColor(.primary)
                .lineLimit(2)
            
            Spacer(minLength: 0)
            
            HStack {
                Text(AppLanguageManager.shared.tr("即想即做，绝不遗忘", "即想即做，絕不遺忘", "Capture fast, never forget", "すぐ記録して忘れない", "바로 기록하고 잊지 마세요", "Captura rápido, sin olvidos", "Notez vite, n'oubliez rien", "Schnell notiert, nichts vergessen"))
                    .font(.system(size: 10))
                    .foregroundColor(.secondary)
                Spacer()
            }
        }
        .padding(12)
        .background(Color(uiColor: .secondarySystemGroupedBackground))
    }
}

public struct UrgentTodoWidget: Widget {
    public let kind: String = "UrgentTodoWidget"
    public init() {}

    public var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: UrgentTodoTimelineProvider()) { entry in
            UrgentTodoWidgetEntryView(entry: entry)
        }
        .configurationDisplayName(AppLanguageManager.shared.tr("待办闪念速览", "待辦閃念速覽", "Quick Todos", "クイックタスク", "빠른 할 일", "Tareas rápidas", "Tâches rapides", "Schnelle Aufgaben"))
        .description(AppLanguageManager.shared.tr("在锁屏或桌面快速查看最近的紧急待办事项。", "在鎖定畫面或桌面快速檢視緊急待辦事項。", "Quickly check urgent pending todos.", "ホーム画面で緊急タスクを確認。", "홈 화면에서 긴급 할 일을 빠르게 확인.", "Consulta tus tareas urgentes.", "Consultez vos tâches urgentes.", "Dringende Aufgaben im Blick."))
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

// MARK: - 2. Sticky Note Widget
struct StickyNoteTimelineProvider: TimelineProvider {
    func placeholder(in context: Context) -> StickyNoteEntry {
        StickyNoteEntry(date: Date(), content: "人类的大脑是用来思考的，不是用来当琐事硬盘的。", mood: "💡", colorHex: "#FEF3C7")
    }

    func getSnapshot(in context: Context, completion: @escaping (StickyNoteEntry) -> ()) {
        let entry = StickyNoteEntry(date: Date(), content: "人类的大脑是用来思考的，不是用来当琐事硬盘的。", mood: "💡", colorHex: "#FEF3C7")
        completion(entry)
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<StickyNoteEntry>) -> ()) {
        let entry = StickyNoteEntry(date: Date(), content: "放下焦虑，即想即记。今天也是充满能量的一天 ✨", mood: "✨", colorHex: "#DCFCE7")
        let timeline = Timeline(entries: [entry], policy: .never)
        completion(timeline)
    }
}

struct StickyNoteEntry: TimelineEntry {
    let date: Date
    let content: String
    let mood: String
    let colorHex: String
}

struct StickyNoteWidgetEntryView: View {
    var entry: StickyNoteTimelineProvider.Entry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(entry.mood)
                    .font(.system(size: 16))
                Spacer()
                Image(systemName: "pin.fill")
                    .font(.system(size: 10))
                    .foregroundColor(.orange)
            }
            
            Text(entry.content)
                .font(.system(size: 12, weight: .medium, design: .rounded))
                .foregroundColor(Color.black.opacity(0.85))
                .lineLimit(4)
                .multilineTextAlignment(.leading)
            
            Spacer(minLength: 0)
        }
        .padding(12)
        .background(BentoColors.colorForHex(entry.colorHex))
    }
}

public struct StickyNoteWidget: Widget {
    public let kind: String = "StickyNoteWidget"
    public init() {}

    public var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: StickyNoteTimelineProvider()) { entry in
            StickyNoteWidgetEntryView(entry: entry)
        }
        .configurationDisplayName(AppLanguageManager.shared.tr("随身便利贴", "隨身便利貼", "Sticky Notes", "ふせんメモ", "메모 위젯", "Notas rápidas", "Pense-bêtes", "Haftnotizen"))
        .description(AppLanguageManager.shared.tr("在桌面放置随时可见的心情便签与灵感碎片。", "在桌面放置隨時可見的心情便籤與靈感碎片。", "Pin mood notes and inspiration to your screen.", "お気に入りのメモやひらめきをホーム画面に。", "기분 메모와 아이디어를 홈 화면에 고정하세요.", "Fija notas e ideas en tu pantalla.", "Épinglez vos notes et idées.", "Hefte Notizen an deinen Bildschirm."))
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

// MARK: - 3. Grocery List Widget
struct GroceryWidgetTimelineProvider: TimelineProvider {
    func placeholder(in context: Context) -> GroceryWidgetEntry {
        GroceryWidgetEntry(date: Date(), items: ["西红柿 4个", "鲜牛奶 1瓶", "抽纸 1提"], progress: 0.4)
    }

    func getSnapshot(in context: Context, completion: @escaping (GroceryWidgetEntry) -> ()) {
        let entry = GroceryWidgetEntry(date: Date(), items: ["西红柿 4个", "鲜牛奶 1瓶", "抽纸 1提"], progress: 0.4)
        completion(entry)
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<GroceryWidgetEntry>) -> ()) {
        let entry = GroceryWidgetEntry(date: Date(), items: ["普罗旺斯西红柿 4个", "潮汕肥牛卷 1盒", "加厚抽纸 1提"], progress: 0.6)
        let timeline = Timeline(entries: [entry], policy: .after(Date().addingTimeInterval(300)))
        completion(timeline)
    }
}

struct GroceryWidgetEntry: TimelineEntry {
    let date: Date
    let items: [String]
    let progress: Double
}

struct GroceryWidgetEntryView: View {
    var entry: GroceryWidgetTimelineProvider.Entry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                ZStack {
                    Circle().fill(BentoColors.groceryMint.opacity(0.15)).frame(width: 22, height: 22)
                    Image(systemName: "cart.fill")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(BentoColors.groceryMint)
                }
                Text(AppLanguageManager.shared.tr("买菜清单", "買菜清單", "Grocery List", "買い物リスト", "장보기 목록", "Compras", "Courses", "Einkauf"))
                    .font(.system(size: 13, weight: .bold, design: .rounded))
                Spacer()
                ProgressView(value: entry.progress)
                    .frame(width: 50)
                    .tint(BentoColors.groceryMint)
            }
            
            VStack(alignment: .leading, spacing: 4) {
                ForEach(entry.items.prefix(3), id: \.self) { name in
                    HStack(spacing: 6) {
                        Image(systemName: "circle")
                            .font(.system(size: 10))
                            .foregroundColor(BentoColors.groceryMint)
                        Text(name)
                            .font(.system(size: 12))
                            .lineLimit(1)
                    }
                }
            }
            
            Spacer(minLength: 0)
        }
        .padding(12)
        .background(Color(uiColor: .secondarySystemGroupedBackground))
    }
}

public struct GroceryWidget: Widget {
    public let kind: String = "GroceryWidget"
    public init() {}

    public var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: GroceryWidgetTimelineProvider()) { entry in
            GroceryWidgetEntryView(entry: entry)
        }
        .configurationDisplayName(AppLanguageManager.shared.tr("超市买菜清单", "超市買菜清單", "Market & Grocery", "買い物リスト", "장보기 목록", "Lista de compras", "Liste de courses", "Einkaufsliste"))
        .description(AppLanguageManager.shared.tr("在桌面快速核对未买生鲜与百货。", "在桌面快速核對未買生鮮與百貨。", "Check pending grocery items at a glance.", "買い忘れがないかひと目で確認。", "남은 장보기 품목을 한눈에 확인하세요.", "Revisa rápidamente tus compras pendientes.", "Vérifiez vos courses en un coup d'œil.", "Offene Einkäufe sofort im Blick."))
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}