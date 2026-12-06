//
//  StickyNotesWallView.swift
//  Brain Sticky
//
//  Created for Brain Sticky - Personal Second Brain Super App.
//

import SwiftUI

public struct StickyNotesWallView: View {
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State private var isShowingNewSheet: Bool = false
    @State private var selectedNoteForEnlarge: StickyNoteItem? = nil
    @State private var selectedNoteForEdit: StickyNoteItem? = nil
    @State private var noteToDelete: StickyNoteItem? = nil
    @State private var isShowingDeleteAlert: Bool = false
    
    let columns = [
        GridItem(.flexible(), spacing: 12),
        GridItem(.flexible(), spacing: 12)
    ]
    
    public var body: some View {
        VStack(spacing: 0) {
            // MARK: - 居中显眼快速记录日常便签按钮
            Button(action: {
                isShowingNewSheet = true
                HapticManager.shared.impact(.medium)
            }) {
                HStack(spacing: 10) {
                    Image(systemName: "square.and.pencil")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(BentoColors.noteAmber)
                    Text(langManager.tr("✨ 记下此刻日常想法与灵感...", "✨ 記下此刻日常想法與靈感...", "✨ Capture thoughts & daily moments...", "✨ 今の思いやアイデアを記録...", "✨ 지금 떠오른 생각과 일상을 기록...", "✨ Anota tus ideas y momentos...", "✨ Notez vos idées et moments...", "✨ Gedanken & Einfälle festhalten..."))
                        .font(.system(size: 14, weight: .semibold, design: .rounded))
                        .foregroundColor(.primary.opacity(0.85))
                    Spacer()
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(BentoColors.noteAmber)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
                .background(Color.white)
                .contentShape(Rectangle())
                .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                .shadow(color: BentoColors.noteAmber.opacity(0.14), radius: 8, x: 0, y: 3)
            }
            .buttonStyle(BouncyButtonStyle())
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 6)
            
            List {
                Section {
                    if store.stickyNotes.isEmpty {
                        VStack(spacing: 12) {
                            Image(systemName: "sparkles")
                                .font(.system(size: 36))
                                .foregroundColor(BentoColors.noteAmber)
                                .padding(.top, 50)
                            Text(langManager.tr("暂无日常记录 ✨\n点击上方输入框开始记录", "暫無日常記錄 ✨\n點擊上方輸入框開始記錄", "No Drops Yet ✨\nTap above to capture thoughts", "日常メモはまだありません ✨\n上の入力欄をタップして記録", "아직 일상 기록이 없어요 ✨\n위 입력란을 눌러 기록해 보세요", "Sin notas todavía ✨\nToca arriba para escribir", "Aucune note pour l'instant ✨\nAppuyez ci-dessus pour écrire", "Noch keine Notizen ✨\nTippe oben zum Schreiben"))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                                .foregroundColor(.secondary)
                                .multilineTextAlignment(.center)
                        }
                        .frame(maxWidth: .infinity)
                        .listRowBackground(Color.clear)
                        .listRowSeparator(.hidden)
                    } else {
                        ForEach(store.stickyNotes) { note in
                            StickyNoteCardView(note: note)
                                .contentShape(Rectangle())
                                .onTapGesture {
                                    selectedNoteForEnlarge = note
                                }
                                .listRowInsets(EdgeInsets(top: 5, leading: 16, bottom: 5, trailing: 16))
                                .listRowBackground(Color.clear)
                                .listRowSeparator(.hidden)
                                .swipeActions(edge: .trailing, allowsFullSwipe: false) {
                                    Button(role: .destructive) {
                                        noteToDelete = note
                                        isShowingDeleteAlert = true
                                    } label: {
                                        Label(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
                                    }
                                }
                                .swipeActions(edge: .leading) {
                                    Button {
                                        var updated = note
                                        updated.isPinned.toggle()
                                        store.updateStickyNote(updated)
                                    } label: {
                                        Label(
                                            note.isPinned ? langManager.tr("取消置顶", "取消置頂", "Unpin", "ピン解除", "고정 해제", "Desfijar", "Détacher", "Lösen") : langManager.tr("置顶", "置頂", "Pin", "ピン留め", "상단 고정", "Fijar", "Épingler", "Anheften"),
                                            systemImage: note.isPinned ? "pin.slash" : "pin.fill"
                                        )
                                    }
                                    .tint(.orange)
                                }
                                .contextMenu {
                                    Button(action: {
                                        ShareManager.shareText("【脑雾收集站 · 日常便签】\n\(note.moodEmoji) \(note.content)\n— 记录于 脑雾收集站 (Brain Sticky)", title: "\(note.moodEmoji) 日常便签")
                                    }) {
                                        Label(langManager.tr("分享", "分享", "Share", "共有", "공유", "Compartir", "Partager", "Teilen"), systemImage: "square.and.arrow.up")
                                    }
                                    
                                    Button(action: {
                                        ShareManager.copyToClipboard("【脑雾收集站 · 日常便签】\n\(note.moodEmoji) \(note.content)\n— 记录于 脑雾收集站 (Brain Sticky)")
                                    }) {
                                        Label(langManager.tr("复制内容", "複製內容", "Copy Content", "内容をコピー", "내용 복사", "Copiar contenido", "Copier le contenu", "Inhalt kopieren"), systemImage: "doc.on.doc")
                                    }
                                    
                                    Button(action: {
                                        var updated = note
                                        updated.isPinned.toggle()
                                        store.updateStickyNote(updated)
                                    }) {
                                        Label(
                                            note.isPinned ? langManager.tr("取消置顶", "取消置頂", "Unpin", "ピン解除", "고정 해제", "Desfijar", "Détacher", "Lösen") : langManager.tr("置顶", "置頂", "Pin", "ピン留め", "상단 고정", "Fijar", "Épingler", "Anheften"),
                                            systemImage: note.isPinned ? "pin.slash" : "pin.fill"
                                        )
                                    }
                                    
                                    Button(role: .destructive, action: {
                                        noteToDelete = note
                                        isShowingDeleteAlert = true
                                    }) {
                                        Label(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), systemImage: "trash")
                                    }
                                }
                        }
                    }
                }
            }
            .listStyle(.plain)
            .scrollContentBackground(.hidden)
            .scrollDismissesKeyboard(.interactively)
        }
        .background(BentoColors.bgPrimary.ignoresSafeArea())
        .navigationTitle(langManager.localized(.dropsTitle))
        .navigationBarTitleDisplayMode(.inline)
        .alert(
            langManager.tr("确认删除便签？", "確認刪除便籤？", "Delete Note?", "このメモを削除しますか？", "메모를 삭제할까요?", "¿Eliminar nota?", "Supprimer la note ?", "Notiz löschen?"),
            isPresented: $isShowingDeleteAlert,
            presenting: noteToDelete
        ) { note in
            Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                store.deleteStickyNote(id: note.id)
                noteToDelete = nil
            }
            Button(langManager.localized(.cancel), role: .cancel) {
                noteToDelete = nil
            }
        } message: { note in
            Text(langManager.tr("删除后将无法恢复，确定要删除这条便签吗？", "刪除後將無法復原，確定要刪除這條便籤嗎？", "This action cannot be undone. Are you sure you want to delete this note?", "削除すると元に戻せません。このメモを削除しますか？", "삭제하면 복구할 수 없습니다. 이 메모를 삭제할까요?", "Esta acción no se puede deshacer. ¿Seguro que quieres eliminar esta nota?", "Cette action est irréversible. Supprimer cette note ?", "Dies kann nicht rückgängig gemacht werden. Notiz wirklich löschen?"))
        }
        .sheet(isPresented: $isShowingNewSheet) {
            OmniCaptureView()
        }
        .sheet(item: $selectedNoteForEnlarge) { note in
            EnlargedStickyNoteViewerSheet(
                note: note,
                onEdit: {
                    selectedNoteForEnlarge = nil
                    selectedNoteForEdit = note
                },
                onDelete: {
                    noteToDelete = note
                    selectedNoteForEnlarge = nil
                    isShowingDeleteAlert = true
                }
            )
        }
        .sheet(item: $selectedNoteForEdit) { note in
            EditStickyNoteSheet(note: note)
        }
    }
}

// MARK: - Single Sticky Note Card
struct StickyNoteCardView: View {
    let note: StickyNoteItem
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text(note.moodEmoji)
                    .font(.system(size: 18))
                Spacer()
                if note.isPinned {
                    HStack(spacing: 3) {
                        Image(systemName: "pin.fill")
                            .font(.system(size: 9))
                        Text(AppLanguageManager.shared.tr("置顶", "置頂", "Pinned", "固定", "고정됨", "Fijada", "Épinglée", "Angeheftet"))
                            .font(.system(size: 10, weight: .bold, design: .rounded))
                    }
                    .foregroundColor(.orange)
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background(Color.orange.opacity(0.15))
                    .clipShape(Capsule())
                }
            }
            
            Text(note.content)
                .font(.system(size: 14, weight: .medium, design: .rounded))
                .foregroundColor(BentoColors.colorForHex(note.textColorHex ?? "#1E293B"))
                .lineLimit(6)
                .multilineTextAlignment(.leading)
            
            Spacer(minLength: 2)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(BentoColors.colorForHex(note.colorHex))
                .shadow(color: Color.black.opacity(0.04), radius: 6, x: 0, y: 2)
        )
    }
}

// MARK: - Enlarged Sticky Note Viewer Sheet (便签大图卡片放大查看)
struct EnlargedStickyNoteViewerSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State var note: StickyNoteItem
    var onEdit: () -> Void
    var onDelete: () -> Void
    
    @State private var hasCopied: Bool = false
    
    private let textColorHexes = ["#1E293B", "#78350F", "#BE123C", "#065F46", "#1E40AF", "#6B21A8"]
    
    private var formattedDate: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm"
        return formatter.string(from: note.createdAt)
    }
    
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    // 大尺寸卡片容器
                    VStack(alignment: .leading, spacing: 16) {
                        // 头部：表情与时间
                        HStack(alignment: .center, spacing: 10) {
                            Text(note.moodEmoji)
                                .font(.system(size: 32))
                            
                            VStack(alignment: .leading, spacing: 2) {
                                Text(langManager.tr("便签详情", "便籤詳情", "Note Detail", "メモの詳細", "메모 상세", "Detalle de nota", "Détail de la note", "Notizdetails"))
                                    .font(.system(size: 16, weight: .bold, design: .rounded))
                                    .foregroundColor(.black.opacity(0.8))
                                
                                Text(formattedDate)
                                    .font(.system(size: 12, weight: .medium, design: .rounded))
                                    .foregroundColor(.black.opacity(0.45))
                            }
                            
                            Spacer()
                            
                            Button(action: {
                                var updated = note
                                updated.isPinned.toggle()
                                note = updated
                                store.updateStickyNote(updated)
                                HapticManager.shared.selection()
                            }) {
                                Image(systemName: note.isPinned ? "pin.fill" : "pin")
                                    .font(.system(size: 16))
                                    .foregroundColor(note.isPinned ? .orange : .black.opacity(0.4))
                                    .padding(8)
                                    .background(Color.white.opacity(0.7))
                                    .clipShape(Circle())
                            }
                        }
                        
                        Divider()
                            .background(Color.black.opacity(0.08))
                        
                        // 放大正文内容
                        Text(note.content)
                            .font(.system(size: 17, weight: .regular, design: .rounded))
                            .lineSpacing(6)
                            .foregroundColor(BentoColors.colorForHex(note.textColorHex ?? "#1E293B"))
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(.vertical, 4)
                        
                        // 便签底色挑选栏
                        HStack(spacing: 12) {
                            Text(langManager.tr("便签底色:", "便籤底色:", "Background:", "背景色:", "배경색:", "Fondo:", "Fond:", "Hintergrund:"))
                                .font(.system(size: 12, weight: .bold, design: .rounded))
                                .foregroundColor(.black.opacity(0.5))
                            
                            ForEach(BentoColors.allStickyHexes, id: \.self) { hex in
                                Circle()
                                    .fill(BentoColors.colorForHex(hex))
                                    .frame(width: 26, height: 26)
                                    .overlay(
                                        Circle().stroke(note.colorHex == hex ? Color.black.opacity(0.8) : Color.black.opacity(0.12), lineWidth: note.colorHex == hex ? 2.5 : 1)
                                    )
                                    .onTapGesture {
                                        note.colorHex = hex
                                        store.updateStickyNote(note)
                                        HapticManager.shared.selection()
                                    }
                            }
                        }
                        .padding(.top, 4)
                        
                        // 字体颜色挑选栏
                        HStack(spacing: 12) {
                            Text(langManager.tr("字体颜色:", "字體顏色:", "Font Color:", "文字色:", "글자색:", "Color de texto:", "Couleur texte :", "Textfarbe:"))
                                .font(.system(size: 12, weight: .bold, design: .rounded))
                                .foregroundColor(.black.opacity(0.5))
                            
                            ForEach(textColorHexes, id: \.self) { hex in
                                Circle()
                                    .fill(BentoColors.colorForHex(hex))
                                    .frame(width: 26, height: 26)
                                    .overlay(
                                        Circle().stroke((note.textColorHex ?? "#1E293B") == hex ? Color.black : Color.black.opacity(0.12), lineWidth: (note.textColorHex ?? "#1E293B") == hex ? 2.5 : 1)
                                    )
                                    .onTapGesture {
                                        note.textColorHex = hex
                                        store.updateStickyNote(note)
                                        HapticManager.shared.selection()
                                    }
                            }
                        }
                        .padding(.top, 2)
                    }
                    .padding(22)
                    .background(
                        RoundedRectangle(cornerRadius: 24, style: .continuous)
                            .fill(BentoColors.colorForHex(note.colorHex))
                            .shadow(color: Color.black.opacity(0.08), radius: 12, x: 0, y: 4)
                    )
                    .padding(.horizontal, 16)
                    .padding(.top, 12)
                    
                    // 底部操作区 (复制、分享、编辑)
                    HStack(spacing: 12) {
                        // 1. 复制按钮 (唯一保留的复制功能，带已复制反馈)
                        Button(action: {
                            UIPasteboard.general.string = note.content
                            HapticManager.shared.notification(.success)
                            hasCopied = true
                            DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
                                hasCopied = false
                            }
                        }) {
                            HStack(spacing: 6) {
                                Image(systemName: hasCopied ? "checkmark.circle.fill" : "doc.on.doc")
                                Text(hasCopied ? langManager.tr("已复制", "已複製", "Copied", "コピー済", "복사됨", "Copiado", "Copié", "Kopiert") : langManager.tr("复制", "複製", "Copy", "コピー", "복사", "Copiar", "Copier", "Kopieren"))
                            }
                            .font(.system(size: 14, weight: .bold, design: .rounded))
                            .foregroundColor(.primary)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(Color.white)
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                            .shadow(color: Color.black.opacity(0.05), radius: 6, x: 0, y: 2)
                        }
                        
                        // 2. 分享按钮 (支持微信、WhatsApp、短信、邮件等原生系统分享)
                        Button(action: {
                            ShareManager.shareText("【脑雾收集站 · 日常便签】\n\(note.moodEmoji) \(note.content)\n— 记录于 脑雾收集站 (Brain Sticky)", title: "\(note.moodEmoji) 日常便签")
                        }) {
                            HStack(spacing: 6) {
                                Image(systemName: "square.and.arrow.up")
                                Text(langManager.tr("分享", "分享", "Share", "共有", "공유", "Compartir", "Partager", "Teilen"))
                            }
                            .font(.system(size: 14, weight: .bold, design: .rounded))
                            .foregroundColor(.primary)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(Color.white)
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                            .shadow(color: Color.black.opacity(0.05), radius: 6, x: 0, y: 2)
                        }
                        
                        // 3. 编辑按钮
                        Button(action: onEdit) {
                            HStack(spacing: 6) {
                                Image(systemName: "pencil")
                                Text(langManager.tr("编辑", "編輯", "Edit", "編集", "수정", "Editar", "Modifier", "Bearbeiten"))
                            }
                            .font(.system(size: 14, weight: .bold, design: .rounded))
                            .foregroundColor(BentoColors.noteAmber)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(Color.white)
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                            .shadow(color: Color.black.opacity(0.05), radius: 6, x: 0, y: 2)
                        }
                        
                        // 删除按钮
                        Button(action: onDelete) {
                            Image(systemName: "trash")
                                .font(.system(size: 15, weight: .bold))
                                .foregroundColor(.red)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 12)
                                .background(Color.white)
                                .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                                .shadow(color: Color.black.opacity(0.05), radius: 6, x: 0, y: 2)
                        }
                    }
                    .padding(.horizontal, 16)
                }
            }
            .background(BentoColors.bgPrimary.ignoresSafeArea())
            .navigationTitle(langManager.tr("便签详情", "便籤詳情", "Note Detail", "メモの詳細", "메모 상세", "Detalle de nota", "Détail de la note", "Notizdetails"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.done)) {
                        dismiss()
                    }
                    .font(.system(size: 15, weight: .bold))
                }
            }
        }
    }
}

// MARK: - Edit Note Sheet
struct EditStickyNoteSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var store = DataStore.shared
    @ObservedObject var langManager = AppLanguageManager.shared
    @State var note: StickyNoteItem
    @State private var isShowingDeleteConfirm: Bool = false
    
    private let textColorHexes = ["#1E293B", "#78350F", "#BE123C", "#065F46", "#1E40AF", "#6B21A8"]
    
    var body: some View {
        NavigationStack {
            VStack(spacing: 14) {
                TextEditor(text: $note.content)
                    .font(.system(size: 16, weight: .medium, design: .rounded))
                    .foregroundColor(BentoColors.colorForHex(note.textColorHex ?? "#1E293B"))
                    .id(note.textColorHex ?? "#1E293B")
                    .padding()
                    .frame(minHeight: 140)
                    .background(BentoColors.colorForHex(note.colorHex))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                    .padding(.horizontal, 16)
                
                // 便签底色
                VStack(alignment: .leading, spacing: 6) {
                    Text(langManager.tr("便签底色", "便籤底色", "Background", "背景色", "배경색", "Fondo", "Fond", "Hintergrund"))
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .foregroundColor(.secondary)
                        .padding(.horizontal, 18)
                    
                    HStack(spacing: 12) {
                        ForEach(BentoColors.allStickyHexes, id: \.self) { hex in
                            Circle()
                                .fill(BentoColors.colorForHex(hex))
                                .frame(width: 28, height: 28)
                                .overlay(
                                    Circle().stroke(note.colorHex == hex ? Color.primary : Color.black.opacity(0.1), lineWidth: note.colorHex == hex ? 2.5 : 1)
                                )
                                .onTapGesture {
                                    note.colorHex = hex
                                }
                        }
                        Spacer()
                    }
                    .padding(.horizontal, 18)
                }
                
                // 字体颜色
                VStack(alignment: .leading, spacing: 6) {
                    HStack(spacing: 8) {
                        Text(langManager.tr("字体颜色", "字體顏色", "Font Color", "文字色", "글자색", "Color de texto", "Couleur texte", "Textfarbe"))
                            .font(.system(size: 12, weight: .bold, design: .rounded))
                            .foregroundColor(.secondary)
                        
                        HStack(spacing: 4) {
                            Text("Aa")
                                .font(.system(size: 12, weight: .heavy, design: .rounded))
                            Text(langManager.tr("字体预览", "字體預覽", "Preview", "プレビュー", "미리보기", "Vista previa", "Aperçu", "Vorschau"))
                                .font(.system(size: 11, weight: .bold, design: .rounded))
                        }
                        .foregroundColor(BentoColors.colorForHex(note.textColorHex ?? "#1E293B"))
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(BentoColors.colorForHex(note.colorHex))
                        .clipShape(Capsule())
                        .overlay(
                            Capsule().stroke(BentoColors.colorForHex(note.textColorHex ?? "#1E293B").opacity(0.25), lineWidth: 1)
                        )
                    }
                    .padding(.horizontal, 18)
                    
                    HStack(spacing: 12) {
                        ForEach(textColorHexes, id: \.self) { hex in
                            Circle()
                                .fill(BentoColors.colorForHex(hex))
                                .frame(width: 28, height: 28)
                                .overlay(
                                    Circle().stroke((note.textColorHex ?? "#1E293B") == hex ? Color.black : Color.black.opacity(0.1), lineWidth: (note.textColorHex ?? "#1E293B") == hex ? 2.5 : 1)
                                )
                                .onTapGesture {
                                    note.textColorHex = hex
                                }
                        }
                        Spacer()
                    }
                    .padding(.horizontal, 18)
                }
                
                // 分享便签 (原生兼容微信、WhatsApp 等)
                Button(action: {
                    ShareManager.shareText("【脑雾收集站 · 日常便签】\n\(note.moodEmoji) \(note.content)\n— 记录于 脑雾收集站 (Brain Sticky)", title: "\(note.moodEmoji) 日常便签")
                }) {
                    HStack {
                        Image(systemName: "square.and.arrow.up")
                        Text(langManager.tr("分享", "分享", "Share", "共有", "공유", "Compartir", "Partager", "Teilen"))
                    }
                    .font(.system(size: 14, weight: .bold, design: .rounded))
                    .foregroundColor(BentoColors.noteAmber)
                    .padding(.vertical, 4)
                }
                
                Button(action: {
                    ShareManager.copyToClipboard("【脑雾收集站 · 日常便签】\n\(note.moodEmoji) \(note.content)\n— 记录于 脑雾收集站 (Brain Sticky)")
                }) {
                    HStack {
                        Image(systemName: "doc.on.doc")
                        Text(langManager.tr("复制便签文本", "複製便籤文字", "Copy Note Text", "テキストをコピー", "텍스트 복사", "Copiar texto", "Copier le texte", "Text kopieren"))
                    }
                    .font(.system(size: 14, weight: .bold, design: .rounded))
                    .foregroundColor(.secondary)
                    .padding(.vertical, 2)
                }
                
                Button(role: .destructive, action: {
                    isShowingDeleteConfirm = true
                }) {
                    HStack {
                        Image(systemName: "trash")
                        Text(langManager.tr("删除便签", "刪除便籤", "Delete Note", "メモを削除", "메모 삭제", "Eliminar nota", "Supprimer la note", "Notiz löschen"))
                    }
                    .font(.system(size: 14, weight: .bold, design: .rounded))
                    .foregroundColor(.red)
                    .padding(.vertical, 8)
                }
                .padding(.top, 4)
                
                Spacer()
            }
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnTap()
            .navigationTitle(langManager.tr("修改便签", "修改便籤", "Edit Note", "メモを編集", "메모 수정", "Editar nota", "Modifier la note", "Notiz bearbeiten"))
            .navigationBarTitleDisplayMode(.inline)
            .alert(
                langManager.tr("确认删除便签？", "確認刪除便籤？", "Delete Note?", "このメモを削除しますか？", "메모를 삭제할까요?", "¿Eliminar nota?", "Supprimer la note ?", "Notiz löschen?"),
                isPresented: $isShowingDeleteConfirm
            ) {
                Button(langManager.tr("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen"), role: .destructive) {
                    store.deleteStickyNote(id: note.id)
                    HapticManager.shared.notification(.warning)
                    dismiss()
                }
                Button(langManager.localized(.cancel), role: .cancel) {}
            } message: {
                Text(langManager.tr("删除后将无法恢复，确定要删除这条便签吗？", "刪除後將無法復原，確定要刪除這條便籤嗎？", "This action cannot be undone. Are you sure you want to delete this note?", "削除すると元に戻せません。このメモを削除しますか？", "삭제하면 복구할 수 없습니다. 이 메모를 삭제할까요?", "Esta acción no se puede deshacer. ¿Seguro que quieres eliminar esta nota?", "Cette action est irréversible. Supprimer cette note ?", "Dies kann nicht rückgängig gemacht werden. Notiz wirklich löschen?"))
            }
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(langManager.localized(.cancel)) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(langManager.localized(.save)) {
                        let cleanContent = note.content.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !cleanContent.isEmpty else { return }
                        var updated = note
                        updated.content = cleanContent
                        store.updateStickyNote(updated)
                        dismiss()
                    }
                    .disabled(note.content.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
            }
        }
    }
}