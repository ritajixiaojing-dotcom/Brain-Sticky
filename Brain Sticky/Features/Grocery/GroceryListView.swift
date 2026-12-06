//
//  GroceryListView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI

public struct GroceryListView: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State private var newItemName: String = ""
    @State private var selectedAisle: GroceryAisle = .produce
    @State private var isShowingFrequentDrawer: Bool = false
    @State private var editingItem: GroceryItem? = nil
    
    @State private var itemToDelete: GroceryItem? = nil
    @State private var isShowingDeleteAlert: Bool = false
    @State private var isShowingClearBoughtAlert: Bool = false
    
    var groupedItems: [GroceryAisle: [GroceryItem]] {
        Dictionary(grouping: store.groceryItems, by: { $0.aisle })
    }
    
    var boughtCount: Int {
        store.groceryItems.filter { $0.isBought }.count
    }
    
    var totalCount: Int {
        store.groceryItems.count
    }
    
    public var body: some View {
        VStack(spacing: 0) {
            // 顶栏进度与常购
            HStack(spacing: 12) {
                HStack(spacing: 4) {
                    Text(langManager.tr("已买:", "已買:", "Bought:", "購入済:", "구매:", "Comprados:", "Achetés :", "Gekauft:"))
                        .font(.system(size: 11, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                    Text("\(boughtCount)/\(totalCount)")
                        .font(.system(size: 12, weight: .heavy, design: .rounded))
                        .foregroundColor(BentoColors.groceryMint)
                }
                
                ProgressView(value: store.groceryCompletedRatio)
                    .tint(BentoColors.groceryMint)
                
                Button(action: { isShowingFrequentDrawer = true }) {
                    Text(langManager.tr("常购", "常購", "Frequent", "よく買う", "자주 구매", "Frecuentes", "Favoris", "Häufig"))
                        .font(.system(size: 11, weight: .bold, design: .rounded))
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(BentoColors.groceryMint.opacity(0.14))
                        .foregroundColor(BentoColors.groceryMint)
                        .clipShape(Capsule())
                }
                .bouncyTap(scale: 0.95)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .background(BentoColors.bgSecondary)
            
            // 舒适大尺寸快速添加栏 (Enlarged & Cute Quick Add Bar with Left Category Menu)
            HStack(spacing: 8) {
                // 左侧分类下拉菜单 (Left Aisle Dropdown Menu)
                Menu {
                    ForEach(GroceryAisle.allCases) { aisle in
                        Button(action: {
                            selectedAisle = aisle
                            HapticManager.shared.selection()
                        }) {
                            Label("\(aisle.icon) \(aisle.localized(lang: langManager.currentLanguage))", systemImage: selectedAisle == aisle ? "checkmark" : "")
                        }
                    }
                } label: {
                    HStack(spacing: 3) {
                        Text(selectedAisle.icon)
                            .font(.system(size: 16))
                        Text(selectedAisle.localized(lang: langManager.currentLanguage))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(BentoColors.groceryMint)
                        Image(systemName: "chevron.down")
                            .font(.system(size: 9, weight: .bold))
                            .foregroundColor(BentoColors.groceryMint.opacity(0.8))
                    }
                    .padding(.horizontal, 8)
                    .padding(.vertical, 6)
                    .background(BentoColors.groceryMint.opacity(0.14))
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
                .buttonStyle(.plain)
                .bouncyTap(scale: 0.95)

                // 大字号输入框
                TextField(
                    langManager.tr("想买点什么呢 🍓...", "想買點什麼呢 🍓...", "What to buy 🍓...", "何を買いますか 🍓...", "무엇을 살까요 🍓...", "¿Qué deseas comprar? 🍓...", "Qu'acheter aujourd'hui 🍓...", "Was einkaufen 🍓..."),
                    text: $newItemName,
                    axis: .vertical
                )
                .lineLimit(1...4)
                .font(.system(size: 15, weight: .medium, design: .rounded))
                .submitLabel(.done)
                .onSubmit(addNewGrocery)
                .onChange(of: newItemName) { oldValue, newValue in
                    if newValue.contains("\n") {
                        let lines = newValue.components(separatedBy: .newlines)
                            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
                            .filter { !$0.isEmpty }
                        
                        if lines.count > 1 {
                            newItemName = ""
                            for line in lines {
                                let item = GroceryItem(
                                    name: line,
                                    aisle: selectedAisle,
                                    quantity: "1"
                                )
                                withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
                                    store.addGroceryItem(item)
                                }
                            }
                            HapticManager.shared.notification(.success)
                        } else if let single = lines.first {
                            newItemName = single
                            addNewGrocery()
                        } else {
                            newItemName = ""
                        }
                    }
                }
                
                if !newItemName.isEmpty {
                    Button(action: { newItemName = "" }) {
                        Image(systemName: "xmark.circle.fill")
                            .font(.system(size: 16))
                            .foregroundColor(.secondary.opacity(0.6))
                    }
                    .buttonStyle(.plain)
                }
                
                // 醒目的大添加按键
                Button(action: addNewGrocery) {
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 28))
                        .foregroundColor(newItemName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? BentoColors.groceryMint.opacity(0.35) : BentoColors.groceryMint)
                }
                .bouncyTap()
                .disabled(newItemName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background(Color.white.opacity(0.95))
            .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(Color.white.opacity(0.85), lineWidth: 1.2)
            )
            .shadow(color: Color(red: 145/255, green: 135/255, blue: 165/255).opacity(0.12), radius: 10, x: 0, y: 4)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            
            // 列表
            List {
                if store.groceryItems.isEmpty {
                    VStack(spacing: 8) {
                        Text("🥦")
                            .font(.system(size: 32))
                            .padding(.top, 30)
                        Text(langManager.tr("无买菜项", "無買菜項", "No Grocery Items", "買い物リストは空です", "장보기 항목 없음", "Sin compras pendientes", "Aucune course", "Keine Einkäufe"))
                            .font(.system(size: 13, weight: .medium, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                    .frame(maxWidth: .infinity)
                    .listRowBackground(Color.clear)
                } else {
                    ForEach(store.groceryItems) { item in
                        GroceryItemRow(
                            item: item,
                            onEdit: { editingItem = item },
                            onDeleteRequest: {
                                itemToDelete = item
                                isShowingDeleteAlert = true
                            }
                        )
                    }
                }
            }
            .listStyle(.insetGrouped)
            .scrollDismissesKeyboard(.interactively)
        }
        .background(BentoColors.bgPrimary.ignoresSafeArea())
        .navigationTitle(langManager.localized(.groceryTitle))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .primaryAction) {
                Menu {
                    Button(action: {
                        isShowingClearBoughtAlert = true
                    }) {
                        Label(langManager.tr("清空已买", "清空已買", "Clear Bought", "購入済を削除", "구매 완료 비우기", "Limpiar comprados", "Vider les achetés", "Gekaufte löschen"), systemImage: "checkmark.bubble")
                    }
                    .disabled(boughtCount == 0)
                } label: {
                    Image(systemName: "ellipsis.circle")
                        .font(.system(size: 15))
                }
            }
        }
        .alert(
            langManager.tr("清空已买物品？", "清空已買物品？", "Clear Bought Items?", "購入済アイテムを削除しますか？", "구매한 항목을 비울까요?", "¿Limpiar comprados?", "Supprimer les articles achetés ?", "Gekaufte Artikel löschen?"),
            isPresented: $isShowingClearBoughtAlert
        ) {
            Button(langManager.tr("清空", "清空", "Clear", "クリア", "비우기", "Limpiar", "Vider", "Leeren"), role: .destructive) {
                withAnimation {
                    store.clearCompletedGrocery()
                }
            }
            Button(langManager.localized(.cancel), role: .cancel) {}
        } message: {
            Text(langManager.tr("确定要清空已标记为已买的 \(boughtCount) 项物品吗？", "確定要清空已標記為已買的 \(boughtCount) 項物品嗎？", "Are you sure you want to clear all \(boughtCount) bought items?", "購入済の \(boughtCount) 件をすべて削除しますか？", "구매 완료로 표시된 \(boughtCount)개 항목을 모두 삭제할까요?", "¿Seguro que quieres borrar los \(boughtCount) artículos comprados?", "Supprimer les \(boughtCount) articles achetés ?", "Alle \(boughtCount) gekauften Artikel löschen?"))
        }
        .alert(
            langManager.tr("确认删除买菜项？", "確認刪除買菜項？", "Delete Grocery Item?", "買い物項目を削除しますか？", "장보기 항목을 삭제할까요?", "¿Eliminar artículo?", "Supprimer l'article ?", "Artikel löschen?"),
            isPresented: $isShowingDeleteAlert,
            presenting: itemToDelete
        ) { item in
            Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                store.deleteGroceryItem(id: item.id)
                itemToDelete = nil
            }
            Button(langManager.localized(.cancel), role: .cancel) {
                itemToDelete = nil
            }
        } message: { item in
            Text(langManager.tr("确定要删除「\(item.name)」吗？", "確定要刪除「\(item.name)」嗎？", "Are you sure you want to delete \"\(item.name)\"?", "「\(item.name)」を削除しますか？", "\"\(item.name)\" 항목을 삭제할까요?", "¿Seguro que quieres eliminar \"\(item.name)\"?", "Voulez-vous supprimer « \(item.name) » ?", "„\(item.name)“ wirklich löschen?"))
        }
        .sheet(isPresented: $isShowingFrequentDrawer) {
            FrequentGroceryDrawer()
        }
        .sheet(item: $editingItem) { item in
            EditGrocerySheet(item: item)
        }
    }
    
    private func addNewGrocery() {
        let name = newItemName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !name.isEmpty else { return }
        
        let item = GroceryItem(
            name: name,
            aisle: selectedAisle,
            quantity: "1"
        )
        withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
            store.addGroceryItem(item)
            HapticManager.shared.notification(.success)
        }
        newItemName = ""
    }
}

// MARK: - Grocery Item Row (隐藏默认的数字 1, 支持常购标识与左滑收藏)
struct GroceryItemRow: View {
    @ObservedObject var store = DataStore.shared
    let item: GroceryItem
    var onEdit: () -> Void
    var onDeleteRequest: () -> Void
    
    var isFrequent: Bool {
        store.frequentGroceryList.contains(where: { $0.name == item.name })
    }
    
    var body: some View {
        HStack(spacing: 10) {
            Button(action: {
                withAnimation(.spring()) {
                    store.toggleGroceryItem(item)
                }
            }) {
                Image(systemName: item.isBought ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 18))
                    .foregroundColor(item.isBought ? BentoColors.groceryMint : .secondary)
            }
            .buttonStyle(.plain)
            
            Text(item.aisle.icon)
                .font(.system(size: 16))
            
            HStack(spacing: 4) {
                Text(item.name)
                    .font(.system(size: 14, weight: .medium, design: .rounded))
                    .strikethrough(item.isBought, color: .secondary)
                    .foregroundColor(item.isBought ? .secondary : .primary)
                    .fixedSize(horizontal: false, vertical: true)
                
                if isFrequent {
                    Image(systemName: "star.fill")
                        .font(.system(size: 10))
                        .foregroundColor(.orange)
                }
            }
            
            Spacer()
            
            if item.quantity != "1" && !item.quantity.isEmpty {
                Text(item.quantity)
                    .font(.system(size: 10, weight: .bold, design: .rounded))
                    .foregroundColor(.secondary)
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background(BentoColors.bgCard)
                    .clipShape(Capsule())
            }
            
            Button(action: onEdit) {
                Image(systemName: "pencil")
                    .font(.system(size: 12))
                    .foregroundColor(.secondary)
                    .padding(4)
            }
            .buttonStyle(.plain)
        }
        .padding(.vertical, 2)
        .contentShape(Rectangle())
        .onTapGesture {
            onEdit()
        }
        .swipeActions(edge: .leading) {
            Button {
                withAnimation {
                    store.toggleFrequentStatus(for: item)
                }
            } label: {
                Label(
                    isFrequent ? AppLanguageManager.shared.tr("取消常购", "取消常購", "Unstar", "定番から外す", "자주 구매 해제", "Quitar de frecuentes", "Retirer favori", "Kein Favorit") : AppLanguageManager.shared.tr("设为常购", "設為常購", "Star", "定番に登録", "자주 구매 추가", "Marcar frecuente", "Ajouter favori", "Als Favorit"),
                    systemImage: isFrequent ? "star.slash" : "star.fill"
                )
            }
            .tint(.orange)
        }
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button(role: .destructive) {
                onDeleteRequest()
            } label: {
                Label(AppLanguageManager.shared.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
            }
        }
    }
}

// MARK: - Grocery Aisle Section Header (放大幼圆艺术字)
struct GroceryAisleSectionHeader: View {
    let aisle: GroceryAisle
    let count: Int
    
    var body: some View {
        HStack(spacing: 6) {
            CuteHollowTitleView(
                text: aisle.cuteTitle,
                fontSize: 16,
                strokeColor: Color(red: 120/255, green: 112/255, blue: 135/255),
                strokeWidth: 1.15,
                fillColor: Color.white
            )
            
            Spacer()
            
            Text("\(count)")
                .font(.system(size: 11, weight: .heavy, design: .rounded))
                .foregroundColor(BentoColors.groceryMint)
                .padding(.horizontal, 7)
                .padding(.vertical, 2)
                .background(BentoColors.groceryMint.opacity(0.14))
                .clipShape(Capsule())
        }
        .padding(.vertical, 3)
        .textCase(nil)
    }
}

// MARK: - Edit Grocery Sheet
struct EditGrocerySheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State var item: GroceryItem
    @State private var isShowingDeleteConfirm: Bool = false
    
    var body: some View {
        NavigationStack {
            Form {
                Section(header: Text(langManager.tr("物品名称", "物品名稱", "Item Name", "商品名", "품목명", "Nombre", "Nom de l'article", "Artikelname")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    TextField(langManager.tr("物品名", "物品名", "Item Name", "商品名", "품목명", "Artículo", "Article", "Artikel"), text: $item.name, axis: .vertical)
                        .lineLimit(1...4)
                        .submitLabel(.done)
                        .onChange(of: item.name) { oldValue, newValue in
                            if newValue.contains("\n") {
                                item.name = newValue.replacingOccurrences(of: "\n", with: "")
                            }
                        }
                }
                
                Section(header: Text(langManager.tr("物品品类", "物品品類", "Category", "カテゴリ", "카테고리", "Categoría", "Catégorie", "Kategorie")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    Picker(langManager.tr("物品品类", "物品品類", "Category", "カテゴリ", "카테고리", "Categoría", "Catégorie", "Kategorie"), selection: $item.aisle) {
                        ForEach(GroceryAisle.allCases) { aisle in
                            Text(aisle.cuteTitle).tag(aisle)
                        }
                    }
                }
                
                Section {
                    Toggle(isOn: $item.isFrequent) {
                        HStack(spacing: 6) {
                            Image(systemName: item.isFrequent ? "star.fill" : "star")
                                .foregroundColor(.orange)
                            Text(langManager.tr("设为常购物品（存入常购库）", "設為常購物品（存入常購庫）", "Save to Frequent Items", "よく買うリストに保存", "자주 구매 목록에 저장", "Guardar en frecuentes", "Enregistrer en favori", "Zu Favoriten speichern"))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                        }
                    }
                }
                
                Section {
                    Button(role: .destructive) {
                        isShowingDeleteConfirm = true
                    } label: {
                        HStack {
                            Spacer()
                            Text(langManager.tr("删除此项目", "刪除此項目", "Delete Item", "アイテムを削除", "항목 삭제", "Eliminar artículo", "Supprimer l'article", "Artikel löschen"))
                            Spacer()
                        }
                    }
                }
            }
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .navigationTitle(langManager.tr("修改物品", "修改物品", "Edit Item", "商品を編集", "품목 수정", "Editar artículo", "Modifier l'article", "Artikel bearbeiten"))
            .navigationBarTitleDisplayMode(.inline)
            .alert(
                langManager.tr("确认删除此物品？", "確認刪除此物品？", "Delete Grocery Item?", "この商品を削除しますか？", "이 품목을 삭제할까요?", "¿Eliminar artículo?", "Supprimer cet article ?", "Diesen Artikel löschen?"),
                isPresented: $isShowingDeleteConfirm
            ) {
                Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                    store.deleteGroceryItem(id: item.id)
                    dismiss()
                }
                Button(langManager.localized(.cancel), role: .cancel) {}
            } message: {
                Text(langManager.tr("确定要删除「\(item.name)」吗？", "確定要刪除「\(item.name)」嗎？", "Are you sure you want to delete \"\(item.name)\"?", "「\(item.name)」を削除しますか？", "\"\(item.name)\" 항목을 삭제할까요?", "¿Seguro que quieres eliminar \"\(item.name)\"?", "Voulez-vous supprimer « \(item.name) » ?", "„\(item.name)“ wirklich löschen?"))
            }
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.save)) {
                        store.updateGroceryItem(item)
                        HapticManager.shared.notification(.success)
                        dismiss()
                    }
                }
            }
        }
    }
}

// MARK: - Frequent Grocery Drawer (支持自定义自由添加与删除常购)
struct FrequentGroceryDrawer: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    
    @State private var newFrequentName: String = ""
    @State private var newFrequentAisle: GroceryAisle = .produce
    
    var body: some View {
        NavigationStack {
            List {
                // MARK: - 1. 自定义录入新常购
                Section(header: Text(langManager.tr("添加我的专属常购", "新增我的專屬常購", "Add Frequent Item", "定番商品を追加", "자주 구매 항목 추가", "Añadir artículo frecuente", "Ajouter un favori", "Favorit hinzufügen")).font(.system(size: 11, weight: .bold, design: .rounded))) {
                    HStack(spacing: 8) {
                        Menu {
                            ForEach(GroceryAisle.allCases) { aisle in
                                Button(aisle.cuteTitle) { 
                                    newFrequentAisle = aisle
                                    HapticManager.shared.selection()
                                }
                            }
                        } label: {
                            HStack(spacing: 4) {
                                Text(newFrequentAisle.icon)
                                    .font(.system(size: 13))
                                Text(newFrequentAisle.localized(lang: langManager.currentLanguage))
                                    .font(.system(size: 13, weight: .bold, design: .rounded))
                                    .foregroundColor(.primary)
                            }
                            .padding(.horizontal, 9)
                            .padding(.vertical, 6)
                            .background(BentoColors.groceryMint.opacity(0.14))
                            .clipShape(Capsule())
                        }
                        .bouncyTap(scale: 0.95)
                        
                        TextField(
                            langManager.tr("输入常购物品 (如 鸡蛋, 燕麦奶)...", "輸入常購物品 (如 雞蛋, 燕麥奶)...", "e.g. Eggs, Oat milk...", "例: 卵、オーツミルク...", "예: 달걀, 귀리우유...", "ej. Huevos, leche de avena...", "ex. Œufs, lait d'avoine...", "z. B. Eier, Hafermilch..."),
                            text: $newFrequentName,
                            axis: .vertical
                        )
                        .lineLimit(1...4)
                        .font(.system(size: 14, weight: .medium, design: .rounded))
                        .submitLabel(.done)
                        .onSubmit(addCustomFrequent)
                        .onChange(of: newFrequentName) { oldValue, newValue in
                            if newValue.contains("\n") {
                                let lines = newValue.components(separatedBy: .newlines)
                                    .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
                                    .filter { !$0.isEmpty }
                                
                                if lines.count > 1 {
                                    newFrequentName = ""
                                    for line in lines {
                                        let item = GroceryItem(
                                            name: line,
                                            aisle: newFrequentAisle,
                                            isFrequent: true
                                        )
                                        withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
                                            store.addFrequentGrocery(item)
                                        }
                                    }
                                    HapticManager.shared.notification(.success)
                                } else if let single = lines.first {
                                    newFrequentName = single
                                    addCustomFrequent()
                                } else {
                                    newFrequentName = ""
                                }
                            }
                        }
                        
                        Button(action: addCustomFrequent) {
                            Image(systemName: "plus.circle.fill")
                                .font(.system(size: 26))
                                .foregroundColor(newFrequentName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? BentoColors.groceryMint.opacity(0.35) : BentoColors.groceryMint)
                        }
                        .bouncyTap()
                        .disabled(newFrequentName.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                    }
                    .padding(.vertical, 3)
                }
                
                // MARK: - 2. 我的常购清单
                Section(header: HStack {
                    Text(langManager.tr("我的常购库 (\(store.frequentGroceryList.count))", "我的常購庫 (\(store.frequentGroceryList.count))", "Frequent Items (\(store.frequentGroceryList.count))", "よく買う一覧 (\(store.frequentGroceryList.count))", "자주 사는 품목 (\(store.frequentGroceryList.count))", "Frecuentes (\(store.frequentGroceryList.count))", "Favoris (\(store.frequentGroceryList.count))", "Favoriten (\(store.frequentGroceryList.count))"))
                        .font(.system(size: 11, weight: .bold, design: .rounded))
                    Spacer()
                    if !store.frequentGroceryList.isEmpty {
                        Text(langManager.tr("左滑可移出常购", "左滑可移出常購", "Swipe left to remove", "左スワイプで削除", "왼쪽으로 밀어 제거", "Desliza para quitar", "Glisser pour retirer", "Nach links wischen zum Entfernen"))
                            .font(.system(size: 10, design: .rounded))
                            .foregroundColor(.secondary)
                    }
                }) {
                    if store.frequentGroceryList.isEmpty {
                        VStack(spacing: 8) {
                            Text("🛒")
                                .font(.system(size: 34))
                                .padding(.top, 16)
                            Text(langManager.tr("常购库暂无内容", "常購庫暫無內容", "No Frequent Items", "よく買うリストは空です", "자주 구매 항목 없음", "Sin frecuentes", "Aucun favori", "Keine Favoriten"))
                                .font(.system(size: 14, weight: .bold, design: .rounded))
                            Text(langManager.tr("在上方输入物品名，轻松建立只属于您的常购清单 ✨", "在上方輸入物品名，輕鬆建立只屬於您的常購清單 ✨", "Enter item above to build your frequent grocery list ✨", "上から商品名を追加して定番リストを作ろう ✨", "위에서 품목을 추가해 나만의 목록을 만드세요 ✨", "Escribe arriba para guardar tus compras habituales ✨", "Ajoutez un article ci-dessus pour créer vos favoris ✨", "Artikel oben eingeben, um Favoriten anzulegen ✨"))
                                .font(.system(size: 12, design: .rounded))
                                .foregroundColor(.secondary)
                                .multilineTextAlignment(.center)
                                .padding(.horizontal, 16)
                                .padding(.bottom, 12)
                        }
                        .frame(maxWidth: .infinity)
                        .listRowBackground(Color.clear)
                    } else {
                        ForEach(store.frequentGroceryList) { item in
                            HStack {
                                HStack(spacing: 6) {
                                    Text(item.aisle.icon)
                                        .font(.system(size: 15))
                                    Text(item.name)
                                        .font(.system(size: 14, weight: .semibold, design: .rounded))
                                }
                                
                                Spacer()
                                
                                Text(item.aisle.localized(lang: langManager.currentLanguage))
                                    .font(.system(size: 10, weight: .bold, design: .rounded))
                                    .foregroundColor(.secondary)
                                    .padding(.horizontal, 6)
                                    .padding(.vertical, 2)
                                    .background(BentoColors.bgCard)
                                    .clipShape(Capsule())
                                
                                Button(action: {
                                    var copy = item
                                    copy.id = UUID()
                                    copy.isBought = false
                                    withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                                        store.addGroceryItem(copy)
                                        HapticManager.shared.notification(.success)
                                    }
                                }) {
                                    HStack(spacing: 3) {
                                        Image(systemName: "plus")
                                            .font(.system(size: 10, weight: .bold))
                                        Text(langManager.tr("加入买菜", "加入買菜", "Add to List", "リストに追加", "장보기에 추가", "Añadir", "Ajouter", "Hinzufügen"))
                                            .font(.system(size: 11, weight: .bold, design: .rounded))
                                    }
                                    .padding(.horizontal, 9)
                                    .padding(.vertical, 5)
                                    .background(BentoColors.groceryMint.opacity(0.14))
                                    .foregroundColor(BentoColors.groceryMint)
                                    .clipShape(Capsule())
                                }
                                .bouncyTap(scale: 0.95)
                            }
                            .swipeActions(edge: .trailing, allowsFullSwipe: true) {
                                Button(role: .destructive) {
                                    withAnimation {
                                        store.removeFrequentGrocery(id: item.id)
                                    }
                                } label: {
                                    Label(langManager.tr("移除", "移除", "Remove", "削除", "제거", "Quitar", "Retirer", "Entfernen"), systemImage: "trash")
                                }
                            }
                        }
                    }
                }
            }
            .listStyle(.insetGrouped)
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .navigationTitle(langManager.tr("我的常购库", "我的常購庫", "Frequent Items", "よく買うリスト", "자주 사는 품목", "Frecuentes", "Mes favoris", "Meine Favoriten"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.done)) { dismiss() }
                        .font(.system(size: 15, weight: .medium))
                }
                if !store.frequentGroceryList.isEmpty {
                    ToolbarItem(placement: .primaryAction) {
                        Button(role: .destructive) {
                            withAnimation {
                                store.clearAllFrequentGrocery()
                            }
                        } label: {
                            Text(langManager.tr("清空", "清空", "Clear", "すべてクリア", "비우기", "Vaciar", "Tout vider", "Leeren"))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                                .foregroundColor(.red)
                        }
                    }
                }
            }
        }
    }
    
    private func addCustomFrequent() {
        let name = newFrequentName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !name.isEmpty else { return }
        
        let item = GroceryItem(
            name: name,
            aisle: newFrequentAisle,
            isFrequent: true
        )
        withAnimation(.spring(response: 0.35, dampingFraction: 0.72)) {
            store.addFrequentGrocery(item)
        }
        newFrequentName = ""
    }
}