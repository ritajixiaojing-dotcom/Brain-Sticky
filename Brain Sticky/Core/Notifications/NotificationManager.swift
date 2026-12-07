//
//  NotificationManager.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import Foundation
import UserNotifications
import AudioToolbox
import UIKit
import Combine

public final class NotificationManager: NSObject, UNUserNotificationCenterDelegate, ObservableObject {
    public static let shared = NotificationManager()
    @Published public var pendingRoute: String? = nil
    private var hasRequestedAuthorization = false
    
    private var notificationCenter: UNUserNotificationCenter? {
        Bundle.main.bundleURL.pathExtension == "app" ? UNUserNotificationCenter.current() : nil
    }

    private override init() {
        super.init()
        notificationCenter?.delegate = self
    }

    public func configureDelegate() {
        notificationCenter?.delegate = self
    }
    
    /// 请求系统通知权限 (横幅 + 声音 + 角标)
    public func requestAuthorization() {
        guard !hasRequestedAuthorization else { return }
        hasRequestedAuthorization = true
        notificationCenter?.requestAuthorization(options: [.alert, .badge, .sound]) { granted, error in
            let errDesc = error?.localizedDescription
            Task { @MainActor in
                if granted {
                    print("[Brain Sticky] 🔔 Notification authorization granted.")
                } else if let errDesc = errDesc {
                    print("[Brain Sticky] ❌ Notification error: \(errDesc)")
                }
            }
        }
    }
    
    /// 触发到期震动报警（4 波连续多频段复合震动，确保用户强烈感知时间已到）
    public static func triggerAlarmVibration() {
        // 遵循用户设置中的触感和震动开关
        guard UserDefaults.standard.object(forKey: "enableHaptics") as? Bool ?? true else { return }
        guard UserDefaults.standard.object(forKey: "enableTimerVibration") as? Bool ?? true else { return }
        
        // 第 1 波 (0ms)：核心物理马达震动 + 警告触感
        AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
        let noteGen = UINotificationFeedbackGenerator()
        noteGen.prepare()
        noteGen.notificationOccurred(.warning)
        
        // 第 2 波 (300ms)：重度打击触感 + 物理马达震动
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
            AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
            let impact = UIImpactFeedbackGenerator(style: .heavy)
            impact.prepare()
            impact.impactOccurred()
        }
        
        // 第 3 波 (650ms)：错误级强警告触感 + 物理马达震动
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.65) {
            AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
            noteGen.notificationOccurred(.error)
        }
        
        // 第 4 波 (1000ms)：重度打击收尾震动
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
            let impact = UIImpactFeedbackGenerator(style: .heavy)
            impact.prepare()
            impact.impactOccurred()
        }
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
            "⏰ 脑雾待办提醒 · 时间到了！",
            "⏰ 腦霧待辦提醒 · 時間到了！",
            "⏰ Brain Sticky Todo Alert",
            "⏰ Brain Sticky タスク通知",
            "⏰ Brain Sticky 할 일 알림",
            "⏰ Alerta de tarea · Brain Sticky",
            "⏰ Rappel Brain Sticky",
            "⏰ Brain Sticky Aufgabenerinnerung"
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
        
        center.add(request) { error in
            if let error = error {
                print("[Brain Sticky] ❌ Failed to schedule notification: \(error)")
            } else {
                print("[Brain Sticky] ✅ Successfully scheduled reminder in \(minutes) minutes for: \(item.title)")
            }
        }
        
        // 前台专属精确计时器：若用户正打开着 App，到期时间一到立即触发强力连续震动与界面刷新
        DispatchQueue.main.asyncAfter(deadline: .now() + seconds) {
            if let currentItem = DataStore.shared.todos.first(where: { $0.id == item.id }), !currentItem.isCompleted {
                NotificationManager.triggerAlarmVibration()
                DataStore.shared.objectWillChange.send()
            }
        }
    }
    
    /// 取消待办提醒
    public func cancelTodoReminder(id: UUID) {
        notificationCenter?.removePendingNotificationRequests(withIdentifiers: ["todo-\(id.uuidString)"])
        print("[Brain Sticky] 🗑️ Cancelled notification for: \(id.uuidString)")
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
    
    // MARK: - UNUserNotificationCenterDelegate (确保在前台与后台均能弹出横幅与声音、触觉震动)
    nonisolated public func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification
    ) async -> UNNotificationPresentationOptions {
        await MainActor.run {
            NotificationManager.triggerAlarmVibration()
            DataStore.shared.objectWillChange.send()
        }
        return [.banner, .sound, .badge, .list]
    }
    
    nonisolated public func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse
    ) async {
        let routeType = response.notification.request.content.userInfo["type"] as? String
        await MainActor.run {
            NotificationManager.triggerAlarmVibration()
            if let routeType = routeType {
                NotificationManager.shared.pendingRoute = routeType
            }
            DataStore.shared.objectWillChange.send()
        }
    }
}