//
//  NotificationManager.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import Foundation
import SwiftUI
import UserNotifications
import AudioToolbox
import UIKit
import Combine

public final class NotificationManager: NSObject, UNUserNotificationCenterDelegate, ObservableObject {
    public static let shared = NotificationManager()
    @Published public var pendingRoute: String? = nil
    @Published public var isPermissionDenied: Bool = false
    private var hasRequestedAuthorization = false
    private var todoScheduleVersions: [UUID: Int] = [:]
    
    private var notificationCenter: UNUserNotificationCenter? {
        Bundle.main.bundleURL.pathExtension == "app" ? UNUserNotificationCenter.current() : nil
    }

    private override init() {
        super.init()
        notificationCenter?.delegate = self
        refreshAuthorizationStatus()
    }

    public func configureDelegate() {
        notificationCenter?.delegate = self
        refreshAuthorizationStatus()
    }

    public func refreshAuthorizationStatus() {
        guard let center = notificationCenter else { return }
        center.getNotificationSettings { settings in
            let denied = settings.authorizationStatus == .denied
            Task { @MainActor in
                NotificationManager.shared.isPermissionDenied = denied
            }
        }
    }
    
    /// 请求系统通知权限 (横幅 + 声音 + 角标)
    public func requestAuthorization() {
        if hasRequestedAuthorization {
            refreshAuthorizationStatus()
            return
        }
        hasRequestedAuthorization = true
        notificationCenter?.requestAuthorization(options: [.alert, .badge, .sound]) { granted, error in
            let errDesc = error?.localizedDescription
            Task { @MainActor in
                NotificationManager.shared.isPermissionDenied = !granted
                if granted {
                    print("[Brain Sticky] 🔔 Notification authorization granted.")
                } else if let errDesc = errDesc {
                    print("[Brain Sticky] ❌ Notification error: \(errDesc)")
                }
            }
        }
    }
    
    private static var lastVibrationDate: Date = .distantPast

    /// 触发单次短促轻震提醒（一下就好，并防止前后台重复叠加）
    public static func triggerAlarmVibration() {
        guard UserDefaults.standard.object(forKey: "enableHaptics") as? Bool ?? true else { return }
        guard UserDefaults.standard.object(forKey: "enableTimerVibration") as? Bool ?? true else { return }
        let now = Date()
        guard now.timeIntervalSince(lastVibrationDate) > 3.0 else { return }
        lastVibrationDate = now

        let impact = UIImpactFeedbackGenerator(style: .medium)
        impact.prepare()
        impact.impactOccurred(intensity: 0.75)
    }
    
    /// 调度待办事项定时提醒
    public func scheduleTodoReminder(item: TodoItem) {
        guard let minutes = item.reminderMinutes, minutes > 0,
              let center = notificationCenter else { return }
        
        // 自动检查并请求通知权限
        center.getNotificationSettings { settings in
            let isNotDetermined = settings.authorizationStatus == .notDetermined
            if isNotDetermined {
                Task { @MainActor in
                    NotificationManager.shared.requestAuthorization()
                }
            }
        }
        
        let content = UNMutableNotificationContent()
        content.title = AppLanguageManager.shared.tr(
            "🫧 待办提醒",
            "🫧 待辦提醒",
            "🫧 Todo Reminder",
            "🫧 リマインダー",
            "🫧 할 일 알림",
            "🫧 Recordatorio",
            "🫧 Rappel",
            "🫧 Erinnerung"
        )
        content.body = AppLanguageManager.shared.tr(
            "「\(item.title)」设定时间已到，快去完成吧～",
            "「\(item.title)」設定時間已到，快去完成吧～",
            "Time's up for \"\(item.title)\"!",
            "「\(item.title)」の時間になりました！",
            "\"\(item.title)\" 예정 시간이 되었습니다!",
            "¡Se acabó el tiempo para \"\(item.title)\"!",
            "Il est l'heure pour « \(item.title) » !",
            "Zeit abgelaufen für „\(item.title)“!"
        )
        // iOS 后台需有 sound 才能在静音模式下触发震动；前台 delegate 会屏蔽声音并改为低频轻震
        content.sound = .default
        content.badge = 1
        content.userInfo = ["itemId": item.id.uuidString, "type": "todo"]
        
        let seconds = TimeInterval(minutes * 60)
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: seconds, repeats: false)
        let request = UNNotificationRequest(
            identifier: "todo-\(item.id.uuidString)",
            content: content,
            trigger: trigger
        )
        
        // 清理旧版提前预警通知，待办仅按所选时间提醒
        center.removePendingNotificationRequests(withIdentifiers: ["todo-soon-\(item.id.uuidString)"])

        center.add(request) { error in
            if let error = error {
                print("[Brain Sticky] ❌ Failed to schedule notification: \(error)")
            } else {
                print("[Brain Sticky] ✅ Successfully scheduled reminder in \(minutes) minutes for: \(item.title)")
            }
            Task { @MainActor in
                NotificationManager.shared.refreshAuthorizationStatus()
            }
        }
        
        // 前台专属精确计时器：仅在未被修改/取消时触发单次震动与界面刷新
        let version = (todoScheduleVersions[item.id] ?? 0) + 1
        todoScheduleVersions[item.id] = version
        DispatchQueue.main.asyncAfter(deadline: .now() + seconds) { [weak self] in
            guard let self = self, self.todoScheduleVersions[item.id] == version else { return }
            if let currentItem = DataStore.shared.todos.first(where: { $0.id == item.id }), !currentItem.isCompleted {
                NotificationManager.triggerAlarmVibration()
                DataStore.shared.objectWillChange.send()
            }
        }
    }
    
    /// 取消待办提醒（含旧版临期预警与前台计时版本）
    public func cancelTodoReminder(id: UUID) {
        todoScheduleVersions[id] = (todoScheduleVersions[id] ?? 0) + 1
        notificationCenter?.removePendingNotificationRequests(withIdentifiers: [
            "todo-\(id.uuidString)",
            "todo-soon-\(id.uuidString)"
        ])
        print("[Brain Sticky] 🗑️ Cancelled notification for: \(id.uuidString)")
    }

    // MARK: - 打卡临期提醒 (7 天滚动智能提醒：今日全部完成后自动跳过今晚)
    public static let habitReminderEnabledKey = "habit_reminder_enabled"
    public static let habitReminderHourKey = "habit_reminder_hour"
    public static let habitReminderMinuteKey = "habit_reminder_minute"

    public func isHabitReminderEnabled() -> Bool {
        if UserDefaults.standard.object(forKey: Self.habitReminderEnabledKey) == nil {
            return true
        }
        return UserDefaults.standard.bool(forKey: Self.habitReminderEnabledKey)
    }

    public func habitReminderTime() -> (hour: Int, minute: Int) {
        let defaults = UserDefaults.standard
        let hour = defaults.object(forKey: Self.habitReminderHourKey) as? Int ?? 20
        let minute = defaults.object(forKey: Self.habitReminderMinuteKey) as? Int ?? 0
        return (hour, minute)
    }

    public func updateHabitReminderSettings(enabled: Bool, hour: Int, minute: Int) {
        let defaults = UserDefaults.standard
        defaults.set(enabled, forKey: Self.habitReminderEnabledKey)
        defaults.set(hour, forKey: Self.habitReminderHourKey)
        defaults.set(minute, forKey: Self.habitReminderMinuteKey)
        if enabled {
            requestAuthorization()
        }
        rescheduleHabitReminders()
    }

    public func rescheduleHabitReminders(modules: [CustomModuleCard]? = nil) {
        guard let center = notificationCenter else { return }
        let ids = (0..<7).map { "habit-daily-d\($0)" }
        center.removePendingNotificationRequests(withIdentifiers: ids)
        guard isHabitReminderEnabled() else { return }

        let activeModules = modules ?? DataStore.shared.customModules
        let allEntries = activeModules.flatMap { $0.entries }
        guard !allEntries.isEmpty else { return }
        let pendingCount = allEntries.filter { !$0.isCheckedInWithin24Hours }.count

        let (hour, minute) = habitReminderTime()
        let cal = Calendar.current
        let now = Date()
        let startDayOffset = (pendingCount == 0) ? 1 : 0

        for offset in startDayOffset..<7 {
            guard let targetDay = cal.date(byAdding: .day, value: offset, to: now),
                  let fireDate = cal.date(bySettingHour: hour, minute: minute, second: 0, of: targetDay),
                  fireDate > now else {
                continue
            }
            let countForCopy = (offset == 0) ? pendingCount : allEntries.count
            let content = UNMutableNotificationContent()
            content.title = AppLanguageManager.shared.tr(
                "✨ 打卡临期提醒",
                "✨ 打卡臨期提醒",
                "✨ Habit Check-in Reminder",
                "✨ 習慣チェックイン通知",
                "✨ 습관 체크인 알림",
                "✨ Recordatorio de hábitos",
                "✨ Rappel d'habitudes",
                "✨ Gewohnheiten-Erinnerung"
            )
            content.body = AppLanguageManager.shared.tr(
                "今日还有 \(countForCopy) 项习惯未打卡，别忘记完成哦 ✨",
                "今日還有 \(countForCopy) 項習慣未打卡，別忘記完成喔 ✨",
                "\(countForCopy) habits still unchecked today. Don't forget ✨",
                "今日の習慣があと \(countForCopy) 件残っています ✨",
                "오늘 \(countForCopy)개 습관이 아직 남았어요 ✨",
                "Quedan \(countForCopy) hábitos por completar hoy ✨",
                "Il reste \(countForCopy) habitudes à valider aujourd'hui ✨",
                "Heute sind noch \(countForCopy) Gewohnheiten offen ✨"
            )
            // 短促系统提示音（叮）+ 单次震动
            content.sound = .default
            content.userInfo = ["type": "habit"]

            let comps = cal.dateComponents([.year, .month, .day, .hour, .minute], from: fireDate)
            let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
            center.add(UNNotificationRequest(identifier: "habit-daily-d\(offset)", content: content, trigger: trigger))
        }
    }
    
    /// 调度心愿冷静期到期提醒
    public func scheduleWishlistCoolOffAlert(item: WishlistItem) {
        guard item.daysRemaining > 0 && item.coolOffDaysTotal < 9999,
              let center = notificationCenter else { return }
        
        let content = UNMutableNotificationContent()
        content.title = AppLanguageManager.shared.tr(
            "🎁 剁手提醒",
            "🎁 剁手提醒",
            "🎁 Cooling-Off Ended",
            "🎁 クールダウン終了",
            "🎁 냉각 기간 종료",
            "🎁 Fin del período de espera",
            "🎁 Fin de réflexion",
            "🎁 Bedenkzeit abgelaufen"
        )
        content.body = AppLanguageManager.shared.tr(
            "「\(item.title)」的冷静期已结束，来看看现在是否依然想买？",
            "「\(item.title)」的冷靜期已結束，來看看現在是否依然想買？",
            "Cooling-off period for \"\(item.title)\" ended. Still want to buy it?",
            "「\(item.title)」のクールダウン期間が終了しました。まだ欲しいですか？",
            "\"\(item.title)\"의 냉각 기간이 끝났습니다. 지금도 사고 싶으신가요?",
            "Terminó la espera de \"\(item.title)\". ¿Aún quieres comprarlo?",
            "Le délai de réflexion pour « \(item.title) » est terminé. Toujours envie ?",
            "Die Bedenkzeit für „\(item.title)“ ist vorbei. Noch kaufen?"
        )
        content.sound = .default
        content.userInfo = ["itemId": item.id.uuidString, "type": "wishlist"]
        
        let seconds = TimeInterval(item.daysRemaining * 86400)
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: seconds, repeats: false)
        let request = UNNotificationRequest(
            identifier: "wishlist-\(item.id.uuidString)",
            content: content,
            trigger: trigger
        )
        
        center.add(request)
    }
    
    // MARK: - UNUserNotificationCenterDelegate (待办与打卡统一短促「叮」声 + 单次震动)
    nonisolated public func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .sound, .badge, .list])
        DispatchQueue.main.async {
            NotificationManager.triggerAlarmVibration()
            DataStore.shared.objectWillChange.send()
        }
    }
    
    nonisolated public func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let routeType = response.notification.request.content.userInfo["type"] as? String
        DispatchQueue.main.async {
            if let routeType = routeType {
                NotificationManager.shared.pendingRoute = routeType
            }
            DataStore.shared.objectWillChange.send()
        }
        completionHandler()
    }
}

public struct NotificationPermissionBanner: View {
    @ObservedObject private var notificationManager = NotificationManager.shared
    @ObservedObject private var langManager = AppLanguageManager.shared

    public init() {}

    public var body: some View {
        if notificationManager.isPermissionDenied {
            HStack(spacing: 8) {
                Text("⚠️")
                    .font(.system(size: 14))
                Text(langManager.tr(
                    "通知权限未开启，无法收到提醒",
                    "通知權限未開啟，無法收到提醒",
                    "Notifications disabled — alerts can't show",
                    "通知が無効なためリマインダーが届きません",
                    "알림 권한이 꺼져 있어 알림을 받을 수 없어요",
                    "Notificaciones desactivadas",
                    "Notifications désactivées",
                    "Benachrichtigungen deaktiviert"
                ))
                .font(.system(size: 11, weight: .semibold, design: .rounded))
                .foregroundColor(BentoColors.urgentCoral)
                Spacer(minLength: 4)
                Button {
                    if let url = URL(string: UIApplication.openSettingsURLString) {
                        UIApplication.shared.open(url)
                    }
                } label: {
                    Text(langManager.tr("去开启", "去開啟", "Enable", "有効化", "켜기", "Activar", "Activer", "Aktivieren"))
                        .font(.system(size: 11, weight: .bold, design: .rounded))
                        .foregroundColor(.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(BentoColors.urgentCoral)
                        .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
                .buttonStyle(.plain)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 9)
            .background(BentoColors.urgentCoral.opacity(0.14))
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            .padding(.horizontal, 16)
            .padding(.bottom, 8)
        }
    }
}