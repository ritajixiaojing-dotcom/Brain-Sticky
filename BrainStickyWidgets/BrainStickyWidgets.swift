//
//  BrainStickyWidgets.swift
//  BrainStickyWidgets
//
//  Interactive pastel home-screen widget for Brain Sticky (Todo & Habit quick check-off).
//

import AppIntents
import SwiftUI
import WidgetKit

private let appGroupId = "group.xj.Brain-Sticky"

private struct WidgetTodoItem: Codable, Identifiable, Sendable {
    let id: String
    let title: String
    let reminderMinutes: Int?
}

private struct WidgetHabitItem: Codable, Identifiable, Sendable {
    let id: String
    let moduleId: String
    let icon: String
    let title: String
}

private struct WidgetSnapshot: Codable, Sendable {
    var updatedAt: TimeInterval
    var appTitle: String
    var todoHeader: String
    var habitHeader: String
    var emptyTodo: String
    var emptyHabit: String
    var totalClouds: Int
    var todos: [WidgetTodoItem]
    var habits: [WidgetHabitItem]
}

private struct WidgetPendingActions: Codable, Sendable {
    var completedTodoIds: [String] = []
    var checkedHabitKeys: [String] = [] // "moduleId::entryId"
}

private enum WidgetSharedStore {
    static var containerURL: URL? {
        FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: appGroupId)
    }

    static var snapshotURL: URL? {
        containerURL?.appendingPathComponent("widget_snapshot.json")
    }

    static var actionsURL: URL? {
        containerURL?.appendingPathComponent("widget_actions.json")
    }

    static func loadSnapshot() -> WidgetSnapshot {
        guard let url = snapshotURL,
              let data = try? Data(contentsOf: url),
              let decoded = try? JSONDecoder().decode(WidgetSnapshot.self, from: data) else {
            return placeholderSnapshot()
        }
        return decoded
    }

    static func saveSnapshot(_ snap: WidgetSnapshot) {
        guard let url = snapshotURL,
              let data = try? JSONEncoder().encode(snap) else { return }
        try? data.write(to: url, options: .atomic)
    }

    static func recordCompletedTodo(_ id: String) {
        var actions = loadActions()
        if !actions.completedTodoIds.contains(id) {
            actions.completedTodoIds.append(id)
        }
        saveActions(actions)

        var snap = loadSnapshot()
        let before = snap.todos.count
        snap.todos.removeAll { $0.id == id }
        if snap.todos.count < before && snap.totalClouds > 0 {
            snap.totalClouds -= 1
        }
        snap.updatedAt = Date().timeIntervalSince1970
        saveSnapshot(snap)
    }

    static func recordHabitCheckIn(moduleId: String, entryId: String) {
        let key = "\(moduleId)::\(entryId)"
        var actions = loadActions()
        if !actions.checkedHabitKeys.contains(key) {
            actions.checkedHabitKeys.append(key)
        }
        saveActions(actions)

        var snap = loadSnapshot()
        let before = snap.habits.count
        snap.habits.removeAll { $0.id == entryId }
        if snap.habits.count < before && snap.totalClouds > 0 {
            snap.totalClouds -= 1
        }
        snap.updatedAt = Date().timeIntervalSince1970
        saveSnapshot(snap)
    }

    private static func loadActions() -> WidgetPendingActions {
        guard let url = actionsURL,
              let data = try? Data(contentsOf: url),
              let decoded = try? JSONDecoder().decode(WidgetPendingActions.self, from: data) else {
            return WidgetPendingActions()
        }
        return decoded
    }

    private static func saveActions(_ actions: WidgetPendingActions) {
        guard let url = actionsURL,
              let data = try? JSONEncoder().encode(actions) else { return }
        try? data.write(to: url, options: .atomic)
    }

    static func placeholderSnapshot() -> WidgetSnapshot {
        let isZh = Locale.preferredLanguages.first?.lowercased().hasPrefix("zh") ?? false
        return WidgetSnapshot(
            updatedAt: Date().timeIntervalSince1970,
            appTitle: isZh ? "脑雾收集站" : "Brain Sticky",
            todoHeader: isZh ? "待办" : "Todo",
            habitHeader: isZh ? "打卡" : "Check-in",
            emptyTodo: isZh ? "暂无待办 ✨" : "No Todos ✨",
            emptyHabit: isZh ? "全部已打卡 ✨" : "All done ✨",
            totalClouds: 0,
            todos: [],
            habits: []
        )
    }
}

struct CompleteTodoIntent: AppIntent {
    static var title: LocalizedStringResource = "Complete Todo"
    @Parameter(title: "Todo ID") var todoId: String

    init() { self.todoId = "" }
    init(todoId: String) { self.todoId = todoId }

    func perform() async throws -> some IntentResult {
        WidgetSharedStore.recordCompletedTodo(todoId)
        WidgetCenter.shared.reloadAllTimelines()
        return .result()
    }
}

struct CheckInHabitIntent: AppIntent {
    static var title: LocalizedStringResource = "Check in Habit"
    @Parameter(title: "Module ID") var moduleId: String
    @Parameter(title: "Entry ID") var entryId: String

    init() {
        self.moduleId = ""
        self.entryId = ""
    }
    init(moduleId: String, entryId: String) {
        self.moduleId = moduleId
        self.entryId = entryId
    }

    func perform() async throws -> some IntentResult {
        WidgetSharedStore.recordHabitCheckIn(moduleId: moduleId, entryId: entryId)
        WidgetCenter.shared.reloadAllTimelines()
        return .result()
    }
}

private struct BrainStickyEntry: TimelineEntry {
    let date: Date
    let snapshot: WidgetSnapshot
}

private struct BrainStickyProvider: TimelineProvider {
    func placeholder(in context: Context) -> BrainStickyEntry {
        BrainStickyEntry(date: Date(), snapshot: WidgetSharedStore.placeholderSnapshot())
    }

    func getSnapshot(in context: Context, completion: @escaping (BrainStickyEntry) -> Void) {
        completion(BrainStickyEntry(date: Date(), snapshot: WidgetSharedStore.loadSnapshot()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<BrainStickyEntry>) -> Void) {
        let entry = BrainStickyEntry(date: Date(), snapshot: WidgetSharedStore.loadSnapshot())
        completion(Timeline(entries: [entry], policy: .after(Date().addingTimeInterval(15 * 60))))
    }
}

private struct BrainStickyWidgetView: View {
    let entry: BrainStickyEntry
    @Environment(\.widgetFamily) private var family

    private var snap: WidgetSnapshot { entry.snapshot }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 6) {
                Text(snap.appTitle)
                    .font(.system(size: 13, weight: .black, design: .rounded))
                    .foregroundColor(Color(red: 0.22, green: 0.17, blue: 0.20))
                    .lineLimit(1)
                Spacer(minLength: 2)
                Text("☁️ \(snap.totalClouds)")
                    .font(.system(size: 10, weight: .bold, design: .rounded))
                    .foregroundColor(Color(red: 0.80, green: 0.47, blue: 0.0))
                    .padding(.horizontal, 7)
                    .padding(.vertical, 3)
                    .background(Color.orange.opacity(0.18))
                    .clipShape(Capsule())
                Link(destination: URL(string: "brainsticky://capture")!) {
                    Image(systemName: "plus")
                        .font(.system(size: 11, weight: .black))
                        .foregroundColor(.white)
                        .frame(width: 22, height: 22)
                        .background(
                            LinearGradient(
                                colors: [Color(red: 1.0, green: 0.51, blue: 0.61), Color(red: 1.0, green: 0.29, blue: 0.47)],
                                startPoint: .leading,
                                endPoint: .trailing
                            )
                        )
                        .clipShape(Circle())
                }
            }

            if family == .systemSmall {
                smallBody
            } else {
                mediumBody
            }
        }
        .containerBackground(for: .widget) {
            LinearGradient(
                colors: [
                    Color(red: 1.0, green: 0.96, blue: 0.97),
                    Color(red: 1.0, green: 0.92, blue: 0.95),
                    Color(red: 0.94, green: 0.92, blue: 1.0)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        }
        .widgetURL(URL(string: "brainsticky://todo"))
    }

    private var smallBody: some View {
        VStack(alignment: .leading, spacing: 5) {
            if let first = snap.todos.first {
                todoRow(first)
            } else if let habit = snap.habits.first {
                habitRow(habit)
            } else {
                Text(snap.emptyTodo)
                    .font(.system(size: 12, weight: .medium, design: .rounded))
                    .foregroundColor(.secondary)
            }
            if let second = snap.todos.dropFirst().first {
                todoRow(second)
            } else if !snap.todos.isEmpty, let habit = snap.habits.first {
                habitRow(habit)
            }
            Spacer(minLength: 0)
        }
        .padding(8)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .background(Color.white.opacity(0.90))
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
    }

    private var mediumBody: some View {
        HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 5) {
                Link(destination: URL(string: "brainsticky://todo")!) {
                    Text("\(snap.todoHeader) (\(snap.todos.count))")
                        .font(.system(size: 11, weight: .bold, design: .rounded))
                        .foregroundColor(Color(red: 1.0, green: 0.35, blue: 0.37))
                }
                if snap.todos.isEmpty {
                    Text(snap.emptyTodo)
                        .font(.system(size: 11, design: .rounded))
                        .foregroundColor(.secondary)
                } else {
                    ForEach(snap.todos.prefix(2)) { item in
                        todoRow(item)
                    }
                }
                Spacer(minLength: 0)
            }
            .padding(8)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(Color.white.opacity(0.92))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

            VStack(alignment: .leading, spacing: 5) {
                Link(destination: URL(string: "brainsticky://habit")!) {
                    Text("\(snap.habitHeader) (\(snap.habits.count))")
                        .font(.system(size: 11, weight: .bold, design: .rounded))
                        .foregroundColor(Color(red: 0.30, green: 0.53, blue: 1.0))
                }
                if snap.habits.isEmpty {
                    Text(snap.emptyHabit)
                        .font(.system(size: 11, design: .rounded))
                        .foregroundColor(.secondary)
                } else {
                    ForEach(snap.habits.prefix(2)) { item in
                        habitRow(item)
                    }
                }
                Spacer(minLength: 0)
            }
            .padding(8)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(Color.white.opacity(0.92))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        }
    }

    private func todoRow(_ item: WidgetTodoItem) -> some View {
        HStack(spacing: 5) {
            Button(intent: CompleteTodoIntent(todoId: item.id)) {
                Circle()
                    .stroke(Color(red: 1.0, green: 0.35, blue: 0.37), lineWidth: 1.8)
                    .background(Circle().fill(Color(red: 1.0, green: 0.35, blue: 0.37).opacity(0.10)))
                    .frame(width: 16, height: 16)
            }
            .buttonStyle(.plain)

            Text(item.reminderMinutes.map { "\(item.title) · \($0)m" } ?? item.title)
                .font(.system(size: 11, weight: .medium, design: .rounded))
                .foregroundColor(Color(red: 0.17, green: 0.13, blue: 0.16))
                .lineLimit(1)
        }
    }

    private func habitRow(_ item: WidgetHabitItem) -> some View {
        HStack(spacing: 4) {
            Text("\(item.icon) \(item.title)")
                .font(.system(size: 11, weight: .medium, design: .rounded))
                .foregroundColor(Color(red: 0.17, green: 0.13, blue: 0.16))
                .lineLimit(1)
            Spacer(minLength: 2)
            Button(intent: CheckInHabitIntent(moduleId: item.moduleId, entryId: item.id)) {
                Text("+1")
                    .font(.system(size: 9, weight: .bold, design: .rounded))
                    .foregroundColor(Color(red: 0.30, green: 0.53, blue: 1.0))
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background(Color(red: 0.30, green: 0.53, blue: 1.0).opacity(0.14))
                    .clipShape(Capsule())
            }
            .buttonStyle(.plain)
        }
    }
}

struct BrainStickyQuickWidget: Widget {
    let kind: String = "BrainStickyQuickWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: BrainStickyProvider()) { entry in
            BrainStickyWidgetView(entry: entry)
        }
        .configurationDisplayName("Brain Sticky")
        .description("Quickly view & check off Todos and Habits right from your home screen.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

@main
struct BrainStickyWidgetBundle: WidgetBundle {
    var body: some Widget {
        BrainStickyQuickWidget()
    }
}
