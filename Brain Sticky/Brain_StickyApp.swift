//
//  Brain_StickyApp.swift
//  Brain Sticky
//
//  Created by Xiaojing Ji on 8/17/26.
//

import SwiftUI

@main
struct Brain_StickyApp: App {
    @Environment(\.scenePhase) private var scenePhase
    @StateObject private var store = DataStore.shared
    @StateObject private var authManager = BiometricAuthManager.shared
    @StateObject private var langManager = AppLanguageManager.shared
    
    init() {
        NotificationManager.shared.configureDelegate()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(store)
                .environmentObject(authManager)
                .environment(\.layoutDirection, langManager.currentLanguage.isRTL ? .rightToLeft : .leftToRight)
                .task {
                    NotificationManager.shared.requestAuthorization()
                    WidgetSync.applyPendingActionsAndSync()
                    NotificationManager.shared.rescheduleHabitReminders()
                }
                .onOpenURL { url in
                    if url.scheme == "brainsticky", let host = url.host?.lowercased() {
                        NotificationManager.shared.pendingRoute = host
                    }
                }
        }
        .onChange(of: scenePhase) { oldPhase, newPhase in
            if newPhase == .background {
                // Auto lock password vault on backgrounding when enabled
                if authManager.autoLockVaultOnBackground {
                    authManager.lockVault()
                }
            } else if newPhase == .active {
                langManager.refreshSystemLanguageIfUnset()
                store.refreshHabitStatesIfNeeded()
                WidgetSync.applyPendingActionsAndSync()
                NotificationManager.shared.refreshAuthorizationStatus()
                NotificationManager.shared.rescheduleHabitReminders()
            }
        }
    }
}