//
//  WidgetSync.swift
//  Brain Sticky
//
//  Syncs live Todo/Habit state to the App Group container used by BrainStickyWidgets
//  and drains one-tap completions performed from the home-screen widget.
//

import Foundation
import WidgetKit

public enum WidgetSync {
    private static let appGroupId = "group.xj.Brain-Sticky"

    private struct WidgetTodoPayload: Codable {
        let id: String
        let title: String
        let reminderMinutes: Int?
    }

    private struct WidgetHabitPayload: Codable {
        let id: String
        let moduleId: String
        let icon: String
        let title: String
    }

    private struct WidgetSnapshotPayload: Codable {
        let updatedAt: TimeInterval
        let appTitle: String
        let todoHeader: String
        let habitHeader: String
        let emptyTodo: String
        let emptyHabit: String
        let totalClouds: Int
        let todos: [WidgetTodoPayload]
        let habits: [WidgetHabitPayload]
    }

    private struct WidgetPendingActionsPayload: Codable {
        var completedTodoIds: [String] = []
        var checkedHabitKeys: [String] = []
    }

    private static var containerURL: URL? {
        FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: appGroupId)
    }

    public static func applyPendingActionsAndSync(store: DataStore? = nil) {
        let activeStore = store ?? DataStore.shared
        guard let actionsURL = containerURL?.appendingPathComponent("widget_actions.json") else {
            sync(store: activeStore)
            return
        }
        if let data = try? Data(contentsOf: actionsURL),
           let actions = try? JSONDecoder().decode(WidgetPendingActionsPayload.self, from: data) {
            for todoIdStr in actions.completedTodoIds {
                if let uuid = UUID(uuidString: todoIdStr),
                   let existing = activeStore.todos.first(where: { $0.id == uuid }),
                   !existing.isCompleted {
                    activeStore.toggleTodo(existing)
                }
            }
            for key in actions.checkedHabitKeys {
                let parts = key.components(separatedBy: "::")
                guard parts.count == 2,
                      let entryUUID = UUID(uuidString: parts[1]) else { continue }
                _ = activeStore.incrementEntryCountInModule(moduleId: parts[0], entryId: entryUUID)
            }
            try? FileManager.default.removeItem(at: actionsURL)
        }
        sync(store: activeStore)
    }

    public static func sync(store: DataStore? = nil) {
        guard let snapshotURL = containerURL?.appendingPathComponent("widget_snapshot.json") else { return }
        let activeStore = store ?? DataStore.shared
        let lang = AppLanguageManager.shared

        let pendingTodos = activeStore.todos.filter { !$0.isCompleted }
        let habitMod = activeStore.customModules.first
        let pendingHabits = (habitMod?.entries ?? []).filter { !$0.isCheckedInWithin24Hours }

        let payload = WidgetSnapshotPayload(
            updatedAt: Date().timeIntervalSince1970,
            appTitle: lang.localized(.appName),
            todoHeader: lang.localized(.todoTitle),
            habitHeader: lang.localized(.habitTitle),
            emptyTodo: lang.tr("暂无待办", "暫無待辦", "No Todos ✨", "タスクなし ✨", "할 일 없음 ✨", "Sin tareas ✨", "Aucune tâche ✨", "Keine Aufgaben ✨"),
            emptyHabit: lang.tr("全部已打卡", "全部已打卡", "All done ✨", "完了 ✨", "모두 완료 ✨", "Todo listo ✨", "Tout fait ✨", "Alles fertig ✨"),
            totalClouds: activeStore.totalActiveBrainLoadCount,
            todos: pendingTodos.prefix(4).map {
                WidgetTodoPayload(id: $0.id.uuidString, title: $0.title, reminderMinutes: $0.reminderMinutes)
            },
            habits: pendingHabits.prefix(4).map {
                WidgetHabitPayload(id: $0.id.uuidString, moduleId: habitMod?.id ?? "custom_1", icon: $0.icon, title: $0.title)
            }
        )

        if let data = try? JSONEncoder().encode(payload) {
            try? data.write(to: snapshotURL, options: .atomic)
            WidgetCenter.shared.reloadAllTimelines()
        }
    }
}
