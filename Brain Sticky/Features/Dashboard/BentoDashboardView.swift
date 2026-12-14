//
//  BentoDashboardView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI

public struct BentoDashboardView: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @ObservedObject private var notificationManager = NotificationManager.shared
    @State private var isShowingOmni: Bool = false
    @State private var isShowingSettings: Bool = false
    @State private var isShowingCloudsOverview: Bool = false
    @State private var deepLinkToTodo: Bool = false
    @State private var deepLinkToWishlist: Bool = false
    @State private var deepLinkToHabits: Bool = false
    @State private var deepLinkToGrocery: Bool = false
    @State private var gridBottomGlobalY: CGFloat = 0
    @State private var capturePillHeight: CGFloat = 50
    @FocusState private var isSearchFocused: Bool
    
    private func exitSearch() {
        withAnimation(.easeInOut(duration: 0.22)) {
            store.searchText = ""
            isSearchFocused = false
            UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
        }
        HapticManager.shared.impact(.light)
    }
    
    let columns = [
        GridItem(.flexible(), spacing: 12),
        GridItem(.flexible(), spacing: 12)
    ]
    
    public init() {}
    
    public var body: some View {
        NavigationStack {
            GeometryReader { rootGeo in
                let totalScreenHeight = rootGeo.size.height + rootGeo.safeAreaInsets.top + rootGeo.safeAreaInsets.bottom
                let safeBottomGlobalY = rootGeo.frame(in: .global).maxY
                let buttonBottomPadding: CGFloat = {
                    guard !isSearchFocused && store.searchText.isEmpty else { return 14 }
                    let desiredCenterFraction: CGFloat = 0.75 + (1.0 / 20.0)
                    let desiredTopGlobalY = totalScreenHeight * desiredCenterFraction - capturePillHeight / 2.0
                    let safeTopGlobalY = gridBottomGlobalY > 0
                        ? max(desiredTopGlobalY, gridBottomGlobalY + 14)
                        : desiredTopGlobalY
                    let maxAllowedTopGlobalY = max(safeTopGlobalY, safeBottomGlobalY - 14 - capturePillHeight)
                    let finalTopGlobalY = min(safeTopGlobalY, maxAllowedTopGlobalY)
                    return max(14, safeBottomGlobalY - capturePillHeight - finalTopGlobalY)
                }()

                ZStack(alignment: .bottom) {
                    CuteAmbientBackground()
                
                ScrollView(showsIndicators: false) {
                    VStack(spacing: 12) {
                        // MARK: - 顶部欢迎状态栏 (Cute App Header)
                        HStack(alignment: .center, spacing: 6) {
                            VStack(alignment: .leading, spacing: 2) {
                                HStack(spacing: 4) {
                                    CuteHollowTitleView(text: langManager.localized(.appName), fontSize: 20)
                                    Text("🫧")
                                        .font(.system(size: 15))
                                }
                                HStack(spacing: 4) {
                                    Text(langManager.localized(.appSubtitle))
                                        .font(.system(size: 11, weight: .bold, design: .rounded))
                                        .foregroundColor(Color(red: 140/255, green: 132/255, blue: 152/255))
                                        .fixedSize(horizontal: false, vertical: true)
                                    Text("✨")
                                        .font(.system(size: 10))
                                }
                                .padding(.top, 1)
                            }
                            .layoutPriority(1)
                            
                            Spacer(minLength: 2)
                            
                            // 可爱脑雾气泡 (点击弹出今日所有活跃脑雾内容总览)
                            Button(action: {
                                isShowingCloudsOverview = true
                                HapticManager.shared.impact(.medium)
                            }) {
                                HStack(spacing: 3) {
                                    Text("☁️")
                                        .font(.system(size: 11))
                                    Text(langManager.localized(.cloudsCount(store.totalActiveBrainLoadCount)))
                                        .font(.system(size: 11, weight: .heavy, design: .rounded))
                                        .foregroundColor(BentoColors.noteAmber)
                                }
                                .padding(.horizontal, 8)
                                .padding(.vertical, 5)
                                .background(BentoColors.noteAmber.opacity(0.15))
                                .clipShape(Capsule())
                                .fixedSize(horizontal: true, vertical: false)
                                .shadow(color: BentoColors.noteAmber.opacity(0.2), radius: 6, x: 0, y: 2)
                            }
                            .bouncyTap()
                            
                            // 醒目的语言一键切换菜单 (Prominent Top-Right Language Switcher Pill)
                            Menu {
                                Button(action: {
                                    withAnimation(.spring(response: 0.3, dampingFraction: 0.72)) {
                                        langManager.useSystemLanguage()
                                    }
                                    HapticManager.shared.selection()
                                }) {
                                    HStack {
                                        Text("📱 \(langManager.followSystemLabel)")
                                        if langManager.isFollowingSystemLanguage {
                                            Image(systemName: "checkmark")
                                        }
                                    }
                                }
                                Divider()
                                ForEach(AppLanguage.allCases) { langOption in
                                    Button(action: {
                                        withAnimation(.spring(response: 0.3, dampingFraction: 0.72)) {
                                            langManager.currentLanguage = langOption
                                        }
                                        HapticManager.shared.selection()
                                    }) {
                                        HStack {
                                            Text(langOption.displayName)
                                            if !langManager.isFollowingSystemLanguage && langManager.currentLanguage == langOption {
                                                Image(systemName: "checkmark")
                                            }
                                        }
                                    }
                                }
                            } label: {
                                HStack(spacing: 3) {
                                    Image(systemName: "translate")
                                        .font(.system(size: 13, weight: .bold))
                                        .foregroundColor(BentoColors.omniElectric)
                                    Text(langManager.currentLanguage.shortLabel)
                                        .font(.system(size: 11, weight: .heavy, design: .rounded))
                                        .foregroundColor(BentoColors.omniElectric)
                                    Image(systemName: "chevron.down")
                                        .font(.system(size: 9, weight: .bold))
                                        .foregroundColor(BentoColors.omniElectric.opacity(0.85))
                                }
                                .padding(.horizontal, 8)
                                .padding(.vertical, 5)
                                .background(BentoColors.omniElectric.opacity(0.14))
                                .clipShape(Capsule())
                                .fixedSize(horizontal: true, vertical: false)
                                .shadow(color: BentoColors.omniElectric.opacity(0.18), radius: 6, x: 0, y: 2)
                            }
                            .accessibilityLabel(langManager.tr("切换语言", "切換語言", "Switch Language", "言語を切り替え", "언어 전환", "Cambiar idioma", "Changer de langue", "Sprache wechseln"))

                            Button(action: {
                                isShowingSettings = true
                                HapticManager.shared.impact(.light)
                            }) {
                                Image(systemName: "slider.horizontal.3")
                                    .font(.system(size: 14, weight: .bold))
                                    .foregroundColor(.primary.opacity(0.8))
                                    .frame(width: 34, height: 34)
                                    .background(Color.white.opacity(0.92))
                                    .clipShape(Circle())
                                    .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.15), radius: 8, x: 0, y: 3)
                            }
                            .bouncyTap()
                        }
                        .padding(.horizontal, 16)
                        .padding(.top, (!isSearchFocused && store.searchText.isEmpty) ? (18 + totalScreenHeight * (1.0 / 144.0 + 1.0 / 19.0 - 1.0 / 20.0)) : 12)
                        
                        // MARK: - 极简搜索条 (Minimalist Search)
                        HStack(spacing: 8) {
                            HStack(spacing: 8) {
                                Image(systemName: "magnifyingglass")
                                    .font(.system(size: 14, weight: .bold))
                                    .foregroundColor(.secondary)
                                
                                TextField(langManager.localized(.searchPlaceholder), text: $store.searchText)
                                    .focused($isSearchFocused)
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                    .submitLabel(.search)
                                
                                if !store.searchText.isEmpty {
                                    Button(action: {
                                        store.searchText = ""
                                        HapticManager.shared.selection()
                                    }) {
                                        Image(systemName: "xmark.circle.fill")
                                            .foregroundColor(.secondary)
                                    }
                                }
                            }
                            .padding(.horizontal, 14)
                            .padding(.vertical, 10)
                            .background(Color.white.opacity(0.94))
                            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                            .overlay(
                                RoundedRectangle(cornerRadius: 16, style: .continuous)
                                    .stroke(Color.white.opacity(0.9), lineWidth: 1)
                            )
                            .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.12), radius: 10, x: 0, y: 4)
                            .shadow(color: Color.black.opacity(0.03), radius: 2, x: 0, y: 1)
                            
                            // 搜索中或键盘唤起时，显示退出取消按钮
                            if isSearchFocused || !store.searchText.isEmpty {
                                Button(action: {
                                    exitSearch()
                                }) {
                                    Text(langManager.localized(.cancel))
                                        .font(.system(size: 14, weight: .semibold, design: .rounded))
                                        .foregroundColor(BentoColors.urgentCoral)
                                        .padding(.leading, 2)
                                }
                                .transition(.move(edge: .trailing).combined(with: .opacity))
                            }
                        }
                        .padding(.horizontal, 18)
                        
                        if !store.searchText.isEmpty {
                            SearchResultsSection()
                                .padding(.horizontal, 18)
                        } else {
                            // MARK: - 极简 Bento 六大模块网格 (3 行 × 2 列，统一大尺寸，饱满撑满整个屏幕)
                            LazyVGrid(columns: columns, spacing: 12) {
                                // 1. 待办 (Todos)
                                NavigationLink(destination: TodoListView()) {
                                    BentoTodoCard()
                                }
                                .bouncyTap()
                                
                                // 2. 日常 (Daily Notes / Drops)
                                NavigationLink(destination: StickyNotesWallView()) {
                                    BentoStickyNotesCard()
                                }
                                .bouncyTap()
                                
                                // 3. 密码 (Vault)
                                NavigationLink(destination: VaultMainView()) {
                                    BentoVaultCard()
                                }
                                .bouncyTap()
                                
                                // 4. 打卡 (Habit Check-in Custom Slot)
                                NavigationLink(destination: CustomModuleDetailView(moduleId: "custom_1")) {
                                    BentoCustomCardView(slotId: "custom_1")
                                }
                                .bouncyTap()
                                
                                // 5. 剁手 (Wishlist)
                                NavigationLink(destination: WishlistMainView()) {
                                    BentoWishlistCard()
                                }
                                .bouncyTap()
                                
                                // 6. 买菜 (Grocery - bottom-right)
                                NavigationLink(destination: GroceryListView()) {
                                    BentoGroceryCard()
                                }
                                .bouncyTap()
                            }
                            .padding(.horizontal, 18)
                            .onGeometryChange(for: CGFloat.self) { proxy in
                                proxy.frame(in: .global).maxY
                            } action: { newBottom in
                                gridBottomGlobalY = newBottom
                            }
                        }
                        
                        // 底部留白紧凑恰当，防止小屏滚动时卡片被收集按键遮挡
                        Spacer(minLength: 130)
                    }
                    .padding(.top, 4)
                }
                .scrollDismissesKeyboard(.interactively)
                .dismissKeyboardOnTap()
                .simultaneousGesture(
                    DragGesture(minimumDistance: 20)
                        .onEnded { value in
                            // 如果处于搜索状态或键盘唤起，用户向左滑动（或向右滑动）立即退出搜索，收起键盘，返回桌面
                            if isSearchFocused || !store.searchText.isEmpty {
                                if abs(value.translation.width) > 30 && abs(value.translation.height) < 75 {
                                    exitSearch()
                                }
                            }
                        }
                )
                
                // MARK: - 可爱浮动录入按键 (Cute Fast Action Pill)
                Button(action: {
                    isShowingOmni = true
                    HapticManager.shared.impact(.medium)
                }) {
                    HStack(spacing: 7) {
                        Image(systemName: "sparkles")
                            .font(.system(size: 15, weight: .heavy))
                            .foregroundColor(.white)
                        
                        Text(langManager.localized(.captureDropButton))
                            .font(.system(size: 16, weight: .heavy, design: .rounded))
                            .foregroundColor(.white)
                    }
                    .padding(.horizontal, 24)
                    .padding(.vertical, 13)
                    .background(
                        GeometryReader { pillProxy in
                            LinearGradient(
                                colors: [Color(red: 255/255, green: 142/255, blue: 130/255), Color(red: 255/255, green: 110/255, blue: 168/255)],
                                startPoint: .leading,
                                endPoint: .trailing
                            )
                            .onAppear { capturePillHeight = pillProxy.size.height }
                        }
                    )
                    .clipShape(Capsule())
                    .shadow(color: Color(red: 255/255, green: 110/255, blue: 168/255).opacity(0.45), radius: 14, x: 0, y: 6)
                    .shadow(color: Color.black.opacity(0.06), radius: 4, x: 0, y: 2)
                    .padding(.bottom, buttonBottomPadding)
                }
                .bouncyTap(scale: 0.94)
            }
            .dismissKeyboardOnTap()
            .background(BentoColors.bgPrimary.ignoresSafeArea())
            }
            .sheet(isPresented: $isShowingOmni) {
                OmniCaptureView()
            }
            .sheet(isPresented: $isShowingSettings) {
                SettingsView()
            }
            .sheet(isPresented: $isShowingCloudsOverview) {
                CloudsOverviewSheet()
            }
            .navigationDestination(isPresented: $deepLinkToTodo) {
                TodoListView()
            }
            .navigationDestination(isPresented: $deepLinkToWishlist) {
                WishlistMainView()
            }
            .navigationDestination(isPresented: $deepLinkToHabits) {
                CustomModuleDetailView(moduleId: store.customModules.first?.id ?? "custom_1")
            }
            .navigationDestination(isPresented: $deepLinkToGrocery) {
                GroceryListView()
            }
            .onAppear {
                handlePendingNotificationRoute(notificationManager.pendingRoute)
            }
            .onChange(of: notificationManager.pendingRoute) { _, newRoute in
                handlePendingNotificationRoute(newRoute)
            }
        }
    }
    
    private func handlePendingNotificationRoute(_ route: String?) {
        guard let route = route else { return }
        notificationManager.pendingRoute = nil
        switch route {
        case "todo":
            deepLinkToTodo = true
        case "wishlist":
            deepLinkToWishlist = true
        case "habit", "habits":
            deepLinkToHabits = true
        case "grocery":
            deepLinkToGrocery = true
        case "capture":
            isShowingOmni = true
        default:
            break
        }
    }
}

// MARK: - 1. 待办卡片 (大尺寸饱满排版)
struct BentoTodoCard: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    var pendingItems: [TodoItem] {
        store.todos.filter { !$0.isCompleted }
    }
    
    var body: some View {
        BentoCardView(
            title: langManager.localized(.todoTitle),
            subtitle: nil,
            icon: "checklist",
            iconColor: BentoColors.urgentCoral,
            badgeCount: pendingItems.count
        ) {
            VStack(alignment: .leading, spacing: 7) {
                if pendingItems.isEmpty {
                    Text(langManager.localized(.emptyTodo))
                        .font(.system(size: 13, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                        .frame(minHeight: 70, alignment: .topLeading)
                } else {
                    ForEach(pendingItems.prefix(3)) { item in
                        HStack(spacing: 6) {
                            Image(systemName: "circle")
                                .font(.system(size: 12))
                                .foregroundColor(item.priority == .urgent ? BentoColors.urgentCoral : .secondary)
                            Text(item.title)
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.primary)
                                .lineLimit(1)
                            Spacer()
                            if let mins = item.reminderMinutes {
                                Text("\(mins)m")
                                    .font(.system(size: 10, weight: .heavy, design: .rounded))
                                    .foregroundColor(BentoColors.urgentCoral)
                                    .padding(.horizontal, 5)
                                    .padding(.vertical, 2)
                                    .background(BentoColors.urgentCoral.opacity(0.12))
                                    .clipShape(Capsule())
                            }
                        }
                    }
                }
            }
            .frame(minHeight: 70, alignment: .topLeading)
        }
    }
}

// MARK: - 2. 日常便签卡片 (大尺寸饱满排版)
struct BentoStickyNotesCard: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    var latestNote: StickyNoteItem? {
        store.stickyNotes.first
    }
    
    var body: some View {
        BentoCardView(
            title: langManager.localized(.dropsTitle),
            subtitle: nil,
            icon: "sparkles",
            iconColor: BentoColors.noteAmber,
            badgeCount: store.stickyNotes.count,
            customBg: latestNote != nil ? BentoColors.colorForHex(latestNote!.colorHex) : nil
        ) {
            if let note = latestNote {
                VStack(alignment: .leading, spacing: 5) {
                    HStack {
                        Text(note.moodEmoji)
                            .font(.system(size: 18))
                        Spacer()
                        if note.isPinned {
                            Image(systemName: "pin.fill")
                                .font(.system(size: 10))
                                .foregroundColor(.orange)
                        }
                    }
                    Text(note.content)
                        .font(.system(size: 13, weight: .medium, design: .rounded))
                        .foregroundColor(Color.black.opacity(0.85))
                        .lineLimit(3)
                        .multilineTextAlignment(.leading)
                }
                .frame(minHeight: 70, alignment: .topLeading)
            } else {
                Text(langManager.localized(.emptyDrops))
                    .font(.system(size: 13, weight: .medium, design: .rounded))
                    .foregroundColor(.secondary)
                    .frame(minHeight: 70, alignment: .topLeading)
            }
        }
    }
}

// MARK: - 3. 密码卡片 (大尺寸饱满排版)
struct BentoVaultCard: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    var body: some View {
        BentoCardView(
            title: langManager.localized(.vaultTitle),
            subtitle: nil,
            icon: "lock.fill",
            iconColor: BentoColors.vaultViolet,
            badgeCount: store.vaultCount
        ) {
            VStack(alignment: .leading, spacing: 6) {
                if let first = store.vaultItems.first {
                    Text(first.title)
                        .font(.system(size: 13, weight: .bold, design: .rounded))
                        .foregroundColor(.primary)
                        .lineLimit(1)
                    
                    Text("••••••••")
                        .font(.system(size: 13, weight: .semibold, design: .monospaced))
                        .foregroundColor(BentoColors.vaultViolet)
                        .lineLimit(1)
                    
                    if store.vaultItems.count > 1, let second = store.vaultItems.dropFirst().first {
                        Text(second.title)
                            .font(.system(size: 11, design: .rounded))
                            .foregroundColor(.secondary)
                            .lineLimit(1)
                    }
                } else {
                    Text(langManager.localized(.emptyVault))
                        .font(.system(size: 13, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                        .frame(minHeight: 70, alignment: .topLeading)
                }
            }
            .frame(minHeight: 70, alignment: .topLeading)
        }
    }
}

// MARK: - 4. 买菜卡片 (大尺寸饱满排版)
struct BentoGroceryCard: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    var pendingItems: [GroceryItem] {
        store.groceryItems.filter { !$0.isBought }
    }
    
    var body: some View {
        BentoCardView(
            title: langManager.localized(.groceryTitle),
            subtitle: nil,
            icon: "cart.fill",
            iconColor: BentoColors.groceryMint,
            badgeCount: pendingItems.count
        ) {
            VStack(alignment: .leading, spacing: 6) {
                if pendingItems.isEmpty {
                    Text(langManager.localized(.emptyGrocery))
                        .font(.system(size: 13, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                        .frame(minHeight: 70, alignment: .topLeading)
                } else {
                    ForEach(pendingItems.prefix(2)) { item in
                        HStack(spacing: 4) {
                            Text(item.aisle.icon)
                                .font(.system(size: 12))
                            Text(item.name)
                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                .foregroundColor(.primary)
                                .lineLimit(1)
                        }
                    }
                    
                    ProgressView(value: store.groceryCompletedRatio)
                        .tint(BentoColors.groceryMint)
                        .padding(.top, 4)
                }
            }
            .frame(minHeight: 70, alignment: .topLeading)
        }
    }
}

// MARK: - 5. 剁手卡片 (大尺寸饱满排版)
struct BentoWishlistCard: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    var activeItems: [WishlistItem] {
        store.wishlistItems.filter { !$0.isPurchased && !$0.isAbandoned }
    }
    
    var body: some View {
        BentoCardView(
            title: langManager.localized(.wishlistTitle),
            subtitle: nil,
            icon: "gift.fill",
            iconColor: BentoColors.wishlistRuby,
            badgeCount: activeItems.count
        ) {
            VStack(alignment: .leading, spacing: 6) {
                if let item = activeItems.first {
                    Text(item.title)
                        .font(.system(size: 13, weight: .bold, design: .rounded))
                        .lineLimit(1)
                    
                    HStack(spacing: 4) {
                        Text(langManager.tr("还剩 \(item.daysRemaining) 天", "還剩 \(item.daysRemaining) 天", "\(item.daysRemaining) days left", "あと \(item.daysRemaining) 日", "\(item.daysRemaining)일 남음", "Faltan \(item.daysRemaining) días", "\(item.daysRemaining) j restants", "Noch \(item.daysRemaining) T."))
                            .font(.system(size: 12, weight: .heavy, design: .rounded))
                            .foregroundColor(BentoColors.wishlistRuby)
                        
                        if item.targetPrice > 0 {
                            Spacer()
                            Text(WishlistCurrency.fromSymbol(item.currency).formatted(item.targetPrice))
                                .font(.system(size: 11, weight: .bold, design: .rounded))
                                .foregroundColor(.secondary)
                        }
                    }
                } else {
                    Text(langManager.localized(.emptyWishlist))
                        .font(.system(size: 13, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                        .frame(minHeight: 70, alignment: .topLeading)
                }
            }
            .frame(minHeight: 70, alignment: .topLeading)
        }
    }
}

// MARK: - 全域深度检索区 (Omni Search Across All Content)
struct SearchResultsSection: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    var query: String {
        store.searchText.trimmingCharacters(in: .whitespacesAndNewlines)
    }
    
    // 1. 待办 (Todos)
    var matchTodos: [TodoItem] {
        guard !query.isEmpty else { return [] }
        return store.todos.filter {
            $0.title.localizedCaseInsensitiveContains(query) ||
            $0.priority.rawValue.localizedCaseInsensitiveContains(query)
        }
    }
    
    // 2. 日常 / 便签 (Sticky Notes)
    var matchNotes: [StickyNoteItem] {
        guard !query.isEmpty else { return [] }
        return store.stickyNotes.filter {
            $0.content.localizedCaseInsensitiveContains(query) ||
            $0.moodEmoji.contains(query)
        }
    }
    
    // 3. 密码 / 钥匙盒 (Vault)
    var matchVault: [VaultItem] {
        guard !query.isEmpty else { return [] }
        return store.vaultItems.filter {
            $0.title.localizedCaseInsensitiveContains(query) ||
            $0.accountOrKey.localizedCaseInsensitiveContains(query) ||
            $0.notes.localizedCaseInsensitiveContains(query) ||
            $0.category.rawValue.localizedCaseInsensitiveContains(query)
        }
    }
    
    // 4. 买菜清单 (Grocery)
    var matchGrocery: [GroceryItem] {
        guard !query.isEmpty else { return [] }
        return store.groceryItems.filter {
            $0.name.localizedCaseInsensitiveContains(query) ||
            $0.aisle.rawValue.localizedCaseInsensitiveContains(query)
        }
    }
    
    // 5. 剁手 (Wishlist)
    var matchWishlist: [WishlistItem] {
        guard !query.isEmpty else { return [] }
        return store.wishlistItems.filter {
            $0.title.localizedCaseInsensitiveContains(query) ||
            $0.category.localizedCaseInsensitiveContains(query) ||
            $0.notes.localizedCaseInsensitiveContains(query)
        }
    }
    
    // 6. 打卡 / 自定义习惯 (Check-in & Habit Items)
    struct MatchedHabitEntry: Identifiable {
        var id: UUID { entry.id }
        let moduleId: String
        let moduleTitle: String
        let moduleIcon: String
        let entry: CustomEntryItem
    }
    
    var matchHabits: [MatchedHabitEntry] {
        guard !query.isEmpty else { return [] }
        var list: [MatchedHabitEntry] = []
        for module in store.customModules {
            for entry in module.entries {
                if entry.title.localizedCaseInsensitiveContains(query) ||
                   entry.detail.localizedCaseInsensitiveContains(query) ||
                   module.title.localizedCaseInsensitiveContains(query) {
                    list.append(MatchedHabitEntry(
                        moduleId: module.id,
                        moduleTitle: module.title,
                        moduleIcon: module.icon,
                        entry: entry
                    ))
                }
            }
        }
        return list
    }
    
    var totalMatches: Int {
        matchTodos.count + matchNotes.count + matchVault.count + matchGrocery.count + matchWishlist.count + matchHabits.count
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text(langManager.tr("全库匹配结果", "全庫搜尋結果", "Search Results", "検索結果", "검색 결과", "Resultados", "Résultats", "Suchergebnisse"))
                    .font(.system(size: 15, weight: .bold, design: .rounded))
                    .foregroundColor(.primary)
                Spacer()
                Text(langManager.tr("共匹配 \(totalMatches) 条", "共符合 \(totalMatches) 條", "\(totalMatches) items found", "\(totalMatches) 件見つかりました", "\(totalMatches)개 항목 검색됨", "\(totalMatches) resultados", "\(totalMatches) résultat(s)", "\(totalMatches) Treffer"))
                    .font(.system(size: 12, weight: .bold, design: .rounded))
                    .foregroundColor(totalMatches > 0 ? BentoColors.omniElectric : .secondary)
            }
            .padding(.horizontal, 4)
            
            if totalMatches == 0 {
                VStack(spacing: 8) {
                    Text("🔍")
                        .font(.system(size: 32))
                        .padding(.top, 20)
                    Text(langManager.tr("未找到匹配的脑雾记录", "找不到符合的腦霧記錄", "No brain fog records found", "一致する記録がありません", "일치하는 기록이 없습니다", "Sin registros encontrados", "Aucun résultat trouvé", "Keine Einträge gefunden"))
                        .font(.system(size: 14, weight: .bold, design: .rounded))
                        .foregroundColor(.primary)
                    Text(langManager.tr(
                        "已全库搜索待办、日常、密码、买菜、剁手与打卡习惯 ✨",
                        "已全庫搜尋待辦、日常、密碼、買菜、購物欲與打卡習慣 ✨",
                        "Searched across Todos, Daily, Vault, Grocery, Wishlist & Habits ✨",
                        "Todo・日常・パスワード・買い物・欲しい物・習慣を検索しました ✨",
                        "할 일, 일상, 비밀번호, 장보기, 위시, 습관 전체를 검색했습니다 ✨",
                        "Buscado en Tareas, Notas, Bóveda, Compras, Deseos y Hábitos ✨",
                        "Recherche dans Tâches, Notes, Coffre, Courses, Envies & Habitudes ✨",
                        "Durchsucht: Aufgaben, Notizen, Tresor, Einkauf, Wünsche & Gewohnheiten ✨"
                    ))
                        .font(.system(size: 12, design: .rounded))
                        .foregroundColor(.secondary)
                        .padding(.bottom, 20)
                }
                .frame(maxWidth: .infinity)
                .background(Color.white.opacity(0.92))
                .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.12), radius: 10, x: 0, y: 4)
            } else {
                VStack(spacing: 12) {
                    // 1. 待办匹配
                    if !matchTodos.isEmpty {
                        SearchCategoryCard(
                            title: langManager.localized(.todoTitle),
                            icon: "checklist",
                            color: BentoColors.urgentCoral,
                            count: matchTodos.count
                        ) {
                            ForEach(matchTodos) { item in
                                NavigationLink(destination: TodoListView()) {
                                    HStack {
                                        Image(systemName: item.isCompleted ? "checkmark.circle.fill" : "circle")
                                            .foregroundColor(item.isCompleted ? BentoColors.groceryMint : (item.priority == .urgent ? BentoColors.urgentCoral : .secondary))
                                        Text(item.title)
                                            .font(.system(size: 13, weight: .medium, design: .rounded))
                                            .foregroundColor(.primary)
                                            .strikethrough(item.isCompleted)
                                        Spacer()
                                        if let mins = item.reminderMinutes {
                                            Text("\(mins)m")
                                                .font(.system(size: 10, weight: .bold, design: .rounded))
                                                .foregroundColor(BentoColors.urgentCoral)
                                        }
                                    }
                                    .padding(.vertical, 3)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    
                    // 2. 日常便签匹配
                    if !matchNotes.isEmpty {
                        SearchCategoryCard(
                            title: langManager.localized(.dropsTitle),
                            icon: "sparkles",
                            color: BentoColors.noteAmber,
                            count: matchNotes.count
                        ) {
                            ForEach(matchNotes) { note in
                                NavigationLink(destination: StickyNotesWallView()) {
                                    HStack(spacing: 8) {
                                        Text(note.moodEmoji)
                                            .font(.system(size: 14))
                                        Text(note.content)
                                            .font(.system(size: 13, weight: .medium, design: .rounded))
                                            .foregroundColor(.primary)
                                            .lineLimit(1)
                                        Spacer()
                                    }
                                    .padding(.vertical, 3)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    
                    // 3. 密码匹配
                    if !matchVault.isEmpty {
                        SearchCategoryCard(
                            title: langManager.localized(.vaultTitle),
                            icon: "lock.fill",
                            color: BentoColors.vaultViolet,
                            count: matchVault.count
                        ) {
                            ForEach(matchVault) { item in
                                NavigationLink(destination: VaultMainView()) {
                                    HStack {
                                        Text(item.title)
                                            .font(.system(size: 13, weight: .bold, design: .rounded))
                                            .foregroundColor(.primary)
                                        Spacer()
                                        Text("••••••••")
                                            .font(.system(size: 12, weight: .medium, design: .monospaced))
                                            .foregroundColor(BentoColors.vaultViolet)
                                    }
                                    .padding(.vertical, 3)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    
                    // 4. 买菜匹配
                    if !matchGrocery.isEmpty {
                        SearchCategoryCard(
                            title: langManager.localized(.groceryTitle),
                            icon: "cart.fill",
                            color: BentoColors.groceryMint,
                            count: matchGrocery.count
                        ) {
                            ForEach(matchGrocery) { item in
                                NavigationLink(destination: GroceryListView()) {
                                    HStack {
                                        Text(item.name)
                                            .font(.system(size: 13, weight: .medium, design: .rounded))
                                            .foregroundColor(.primary)
                                        Spacer()
                                        Text(item.aisle.localized(lang: langManager.currentLanguage))
                                            .font(.system(size: 11, design: .rounded))
                                            .foregroundColor(.secondary)
                                            .padding(.horizontal, 6)
                                            .padding(.vertical, 2)
                                            .background(BentoColors.groceryMint.opacity(0.12))
                                            .clipShape(Capsule())
                                    }
                                    .padding(.vertical, 3)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    
                    // 5. 剁手匹配
                    if !matchWishlist.isEmpty {
                        SearchCategoryCard(
                            title: langManager.localized(.wishlistTitle),
                            icon: "gift.fill",
                            color: BentoColors.wishlistRuby,
                            count: matchWishlist.count
                        ) {
                            ForEach(matchWishlist) { item in
                                NavigationLink(destination: WishlistMainView()) {
                                    HStack {
                                        Text(item.title)
                                            .font(.system(size: 13, weight: .medium, design: .rounded))
                                            .foregroundColor(.primary)
                                        Spacer()
                                        Text(langManager.tr("还剩 \(item.daysRemaining) 天", "還剩 \(item.daysRemaining) 天", "\(item.daysRemaining) days left", "あと \(item.daysRemaining) 日", "\(item.daysRemaining)일 남음", "Faltan \(item.daysRemaining) días", "\(item.daysRemaining) j restants", "Noch \(item.daysRemaining) T."))
                                            .font(.system(size: 11, weight: .bold, design: .rounded))
                                            .foregroundColor(BentoColors.wishlistRuby)
                                    }
                                    .padding(.vertical, 3)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    
                    // 6. 打卡习惯匹配
                    if !matchHabits.isEmpty {
                        SearchCategoryCard(
                            title: langManager.localized(.habitTitle),
                            icon: "target",
                            color: BentoColors.omniElectric,
                            count: matchHabits.count
                        ) {
                            ForEach(matchHabits) { habit in
                                NavigationLink(destination: CustomModuleDetailView(moduleId: habit.moduleId)) {
                                    HStack(spacing: 8) {
                                        Text(habit.entry.icon)
                                            .font(.system(size: 14))
                                        
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text(habit.entry.title)
                                                .font(.system(size: 13, weight: .bold, design: .rounded))
                                                .foregroundColor(.primary)
                                            if !habit.entry.detail.isEmpty {
                                                Text(habit.entry.detail)
                                                    .font(.system(size: 11, design: .rounded))
                                                    .foregroundColor(.secondary)
                                            }
                                        }
                                        
                                        Spacer()
                                        
                                        if habit.entry.isCheckedInToday {
                                            Text(langManager.localized(.statusCompleted))
                                                .font(.system(size: 10, weight: .heavy, design: .rounded))
                                                .foregroundColor(BentoColors.groceryMint)
                                                .padding(.horizontal, 6)
                                                .padding(.vertical, 2)
                                                .background(BentoColors.groceryMint.opacity(0.12))
                                                .clipShape(Capsule())
                                        } else {
                                            Text(langManager.localized(.statusPending))
                                                .font(.system(size: 10, weight: .bold, design: .rounded))
                                                .foregroundColor(.secondary)
                                                .padding(.horizontal, 6)
                                                .padding(.vertical, 2)
                                                .background(Color.black.opacity(0.05))
                                                .clipShape(Capsule())
                                        }
                                    }
                                    .padding(.vertical, 3)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                }
            }
        }
    }
}

// MARK: - 搜索结果单项卡片容器
struct SearchCategoryCard<Content: View>: View {
    let title: String
    let icon: String
    let color: Color
    let count: Int
    @ViewBuilder let content: () -> Content
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 6) {
                Image(systemName: icon)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(color)
                Text(title)
                    .font(.system(size: 13, weight: .heavy, design: .rounded))
                    .foregroundColor(color)
                Spacer()
                Text("\(count)")
                    .font(.system(size: 11, weight: .bold, design: .rounded))
                    .foregroundColor(color)
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background(color.opacity(0.12))
                    .clipShape(Capsule())
            }
            
            VStack(alignment: .leading, spacing: 4) {
                content()
            }
        }
        .padding(12)
        .background(Color.white.opacity(0.92))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(Color.white.opacity(0.9), lineWidth: 1)
        )
        .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.1), radius: 8, x: 0, y: 3)
    }
}

// MARK: - 脑雾总览弹窗 (Clouds Overview Sheet)
struct CloudsOverviewSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared

    var body: some View {
        let pendingTodos = store.activePendingTodos
        let pendingGroceries = store.activePendingGroceries
        let activeWishlist = store.activeCoolingWishlist
        let pendingHabits = store.activePendingHabits

        NavigationStack {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 14) {
                    // 顶部总览卡片
                    HStack(spacing: 12) {
                        Text("☁️")
                            .font(.system(size: 32))
                        VStack(alignment: .leading, spacing: 2) {
                            Text(langManager.tr("今日脑雾与外脑总览", "今日腦霧與外腦總覽", "Today's Mind Overview", "今日のブレインダンプ概要", "오늘의 브레인 덤프 요약", "Resumen mental de hoy", "Aperçu du jour", "Heutige Übersicht"))
                                .font(.system(size: 16, weight: .bold, design: .rounded))
                            Text(
                                store.totalActiveBrainLoadCount == 0
                                    ? langManager.tr("当前无任何未完成事项，脑袋一身轻 ✨", "目前無任何未完成事項，腦袋一身輕 ✨", "No pending items, your mind is clear! ✨", "未完了のタスクはありません。頭スッキリ！✨", "남은 항목이 없어요. 머리가 상쾌해요 ✨", "Sin pendientes, ¡mente despejada! ✨", "Aucun élément en attente, esprit libre ! ✨", "Keine offenen Aufgaben, Kopf frei! ✨")
                                    : langManager.tr("共收集 \(store.totalActiveBrainLoadCount) 项待办/待打卡外脑记录", "共收集 \(store.totalActiveBrainLoadCount) 項待辦/待打卡外腦記錄", "\(store.totalActiveBrainLoadCount) pending items in total", "合計 \(store.totalActiveBrainLoadCount) 件の未完了項目", "총 \(store.totalActiveBrainLoadCount)개 미완료 항목", "\(store.totalActiveBrainLoadCount) pendientes en total", "\(store.totalActiveBrainLoadCount) élément(s) en attente", "Insgesamt \(store.totalActiveBrainLoadCount) offene Punkte")
                            )
                                .font(.system(size: 13, design: .rounded))
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                    }
                    .padding(16)
                    .background(BentoColors.noteAmber.opacity(0.12))
                    .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                    .padding(.horizontal, 16)
                    .padding(.top, 10)

                    // 1. 待办 (Todos)
                    if !pendingTodos.isEmpty {
                        OverviewCategoryCard(
                            title: langManager.localized(.todoTitle),
                            icon: "checklist",
                            color: BentoColors.urgentCoral,
                            items: pendingTodos.map { $0.title },
                            destination: TodoListView()
                        )
                    }

                    // 2. 买菜清单 (Grocery)
                    if !pendingGroceries.isEmpty {
                        OverviewCategoryCard(
                            title: langManager.localized(.groceryTitle),
                            icon: "cart.fill",
                            color: BentoColors.groceryMint,
                            items: pendingGroceries.map { "\($0.aisle.icon) \($0.name)" },
                            destination: GroceryListView()
                        )
                    }

                    // 3. 剁手心愿 (Wishlist)
                    if !activeWishlist.isEmpty {
                        OverviewCategoryCard(
                            title: langManager.localized(.wishlistTitle),
                            icon: "gift.fill",
                            color: BentoColors.wishlistRuby,
                            items: activeWishlist.map { "\(WishlistCurrency.fromSymbol($0.currency).formatted($0.targetPrice)) \($0.title)" },
                            destination: WishlistMainView()
                        )
                    }

                    // 4. 今日待打卡 (Pending Habits - 打过卡即移出云朵)
                    if !pendingHabits.isEmpty {
                        OverviewCategoryCard(
                            title: langManager.tr("今日待打卡", "今日待打卡", "Pending Check-ins", "今日の未達成習慣", "오늘의 대기 습관", "Hábitos pendientes", "Habitudes du jour", "Offene Gewohnheiten"),
                            icon: "target",
                            color: BentoColors.omniElectric,
                            items: pendingHabits.map { "\($0.icon) \($0.title)" },
                            destination: CustomModuleDetailView(moduleId: "custom_1")
                        )
                    }

                    if store.totalActiveBrainLoadCount == 0 {
                        VStack(spacing: 8) {
                            Text("✨")
                                .font(.system(size: 36))
                                .padding(.top, 10)
                            Text(langManager.tr("当前脑袋超放空，暂无待办云朵", "目前腦袋超放空，暫無待辦雲朵", "Mind is completely clear!", "未完了はありません！頭はスッキリ！", "머리가 완전히 맑아요! 대기 항목 없음", "¡Mente completamente libre!", "Votre esprit est complètement libre !", "Alles erledigt, Kopf komplett frei!"))
                                .font(.system(size: 14, weight: .bold, design: .rounded))
                                .foregroundColor(.secondary)
                        }
                        .padding(.vertical, 16)
                    }

                    // 5. 日常便签 & 密码钥匙盒快速摘要入口
                    HStack(spacing: 10) {
                        NavigationLink(destination: StickyNotesWallView()) {
                            VStack(alignment: .leading, spacing: 4) {
                                Text(langManager.tr("✨ 日常便签", "✨ 日常便籤", "✨ Daily Notes", "✨ 日常メモ", "✨ 일상 메모", "✨ Notas diarias", "✨ Notes du jour", "✨ Tagesnotizen"))
                                    .font(.system(size: 13, weight: .bold, design: .rounded))
                                    .foregroundColor(BentoColors.noteAmber)
                                Text(langManager.tr("已存 \(store.stickyNotes.count) 条灵感", "已存 \(store.stickyNotes.count) 條靈感", "\(store.stickyNotes.count) notes", "\(store.stickyNotes.count) 件", "\(store.stickyNotes.count)개 메모", "\(store.stickyNotes.count) notas", "\(store.stickyNotes.count) note(s)", "\(store.stickyNotes.count) Notizen"))
                                    .font(.system(size: 11, design: .rounded))
                                    .foregroundColor(.secondary)
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(12)
                            .background(BentoColors.noteAmber.opacity(0.12))
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                        }
                        .buttonStyle(.plain)

                        NavigationLink(destination: VaultMainView()) {
                            VStack(alignment: .leading, spacing: 4) {
                                Text(langManager.tr("🔐 密码钥匙盒", "🔐 密碼鑰匙盒", "🔐 Vault", "🔐 パスワード", "🔐 금고", "🔐 Bóveda", "🔐 Coffre", "🔐 Tresor"))
                                    .font(.system(size: 13, weight: .bold, design: .rounded))
                                    .foregroundColor(BentoColors.vaultViolet)
                                Text(langManager.tr("已存 \(store.vaultItems.count) 条凭证", "已存 \(store.vaultItems.count) 條憑證", "\(store.vaultItems.count) items", "\(store.vaultItems.count) 件", "\(store.vaultItems.count)개 항목", "\(store.vaultItems.count) claves", "\(store.vaultItems.count) clé(s)", "\(store.vaultItems.count) Einträge"))
                                    .font(.system(size: 11, design: .rounded))
                                    .foregroundColor(.secondary)
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(12)
                            .background(BentoColors.vaultViolet.opacity(0.12))
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                        }
                        .buttonStyle(.plain)
                    }
                    .padding(.horizontal, 16)
                }
                .padding(.bottom, 20)
            }
            .background(BentoColors.bgPrimary.ignoresSafeArea())
            .navigationTitle(langManager.tr("脑雾总览", "腦霧總覽", "Mind Overview", "概要一覧", "전체 요약", "Resumen mental", "Aperçu mental", "Gesamtübersicht"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.done)) {
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .bold))
                }
            }
        }
    }
}

struct OverviewCategoryCard<Destination: View>: View {
    @ObservedObject var langManager = AppLanguageManager.shared
    let title: String
    let icon: String
    let color: Color
    let items: [String]
    let destination: Destination

    var body: some View {
        NavigationLink(destination: destination) {
            VStack(alignment: .leading, spacing: 9) {
                HStack(spacing: 6) {
                    Image(systemName: icon)
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(color)
                    Text(title)
                        .font(.system(size: 15, weight: .heavy, design: .rounded))
                        .foregroundColor(color)
                    Spacer()
                    Text(langManager.tr("\(items.count) 项", "\(items.count) 項", "\(items.count) items", "\(items.count) 件", "\(items.count)개", "\(items.count) elem.", "\(items.count) élém.", "\(items.count) Elem."))
                        .font(.system(size: 11, weight: .bold, design: .rounded))
                        .foregroundColor(color)
                        .padding(.horizontal, 7)
                        .padding(.vertical, 2)
                        .background(color.opacity(0.12))
                        .clipShape(Capsule())
                    Image(systemName: "chevron.right")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(.secondary.opacity(0.6))
                }

                VStack(alignment: .leading, spacing: 6) {
                    ForEach(items.prefix(4), id: \.self) { text in
                        HStack(spacing: 8) {
                            Circle()
                                .fill(color.opacity(0.6))
                                .frame(width: 5, height: 5)
                            Text(text)
                                .font(.system(size: 13, weight: .medium, design: .rounded))
                                .foregroundColor(.primary)
                                .lineLimit(1)
                            Spacer()
                        }
                    }
                    if items.count > 4 {
                        Text(langManager.tr("+ 还有 \(items.count - 4) 项，点击进入查看详情 ›", "+ 還有 \(items.count - 4) 項，點擊進入查看詳情 ›", "+ \(items.count - 4) more, tap to view ›", "あと \(items.count - 4) 件、タップして詳細 ›", "+ \(items.count - 4)개 더 보기 ›", "+ \(items.count - 4) más, toca para ver ›", "+ \(items.count - 4) de plus, appuyer ›", "+ \(items.count - 4) weitere, tippen ›"))
                            .font(.system(size: 11, weight: .semibold, design: .rounded))
                            .foregroundColor(color)
                            .padding(.leading, 13)
                    }
                }

                HStack {
                    Spacer()
                    Text(langManager.tr("点击查看全部事项 ›", "點擊查看全部事項 ›", "Tap to view all ›", "タップしてすべて表示 ›", "눌러서 전체 보기 ›", "Toca para ver todo ›", "Appuyer pour tout voir ›", "Tippen für alle ›"))
                        .font(.system(size: 11, weight: .semibold, design: .rounded))
                        .foregroundColor(color.opacity(0.85))
                }
            }
            .padding(14)
            .background(Color.white)
            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            .shadow(color: Color.black.opacity(0.04), radius: 6, x: 0, y: 2)
            .padding(.horizontal, 16)
        }
        .buttonStyle(.plain)
    }
}

