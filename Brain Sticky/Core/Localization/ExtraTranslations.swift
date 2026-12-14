//
//  ExtraTranslations.swift
//  Brain Sticky
//
//  Shared runtime lookup for the 12 additional languages (hi, ar, bn, pt, id, ur, ru, pcm, mr, tr, it, vi)
//  backed by extra_translations.json bundled in Core/Localization.
//

import Foundation

public enum ExtraTranslations {
    private struct BundlePayload: Decodable {
        let exact: [String: [String: String]]
        let templates: [String: [String: String]]
    }

    private static let payload: BundlePayload = {
        guard let url = Bundle.main.url(forResource: "extra_translations", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let decoded = try? JSONDecoder().decode(BundlePayload.self, from: data) else {
            return BundlePayload(exact: [:], templates: [:])
        }
        return decoded
    }()

    private struct TemplateRule {
        let id: String
        let regex: NSRegularExpression
    }

    private static let rules: [TemplateRule] = {
        let patterns: [(String, String)] = [
            ("clouds_emoji", #"^☁️\s*(\d+)\s*朵$"#),
            ("clouds_plain", #"^(\d+)\s*朵$"#),
            ("items_unit", #"^(\d+)\s*件$"#),
            ("entries_unit", #"^(\d+)\s*项$"#),
            ("more_items", #"^\+\s*还有\s*(\d+)\s*项，点击进入查看详情\s*›$"#),
            ("cool_days_left", #"^冷静还剩\s*(\d+)\s*天$"#),
            ("days_left", #"^还剩\s*(\d+)\s*天$"#),
            ("total_checkin_days", #"^累计打卡\s*(\d+)\s*天$"#),
            ("total_days_short", #"^累计\s*(\d+)\s*天$"#),
            ("kept_days", #"^已坚持\s*(\d+)\s*天$"#),
            ("streak_days", #"^🔥\s*连续\s*(\d+)\s*天$"#),
            ("today_count", #"^今日\s*(\d+)\s*次$"#),
            ("matches_count", #"^共匹配\s*(\d+)\s*条$"#),
            ("saved_notes", #"^已存\s*(\d+)\s*条灵感$"#),
            ("saved_vault", #"^已存\s*(\d+)\s*条凭证$"#),
            ("collected_pending", #"^共收集\s*(\d+)\s*项待办/待打卡外脑记录$"#),
            ("pending_jump", #"^当前累计\s*(\d+)\s*项待办/记录，点击可直达：$"#),
            ("header_todos", #"^📋\s*待办事项\s*\((\d+)\)$"#),
            ("header_grocery", #"^🥦\s*待买补货\s*\((\d+)\)$"#),
            ("header_wishlist", #"^🛍️\s*剁手冷静\s*\((\d+)\)$"#),
            ("header_habits", #"^🎯\s*今日待打卡\s*\((\d+)\)$"#),
            ("today_done_pair", #"^今日打卡：(\d+)\s*/\s*(\d+)\s*已完成$"#),
            ("done_pair", #"^(\d+)\s*/\s*(\d+)\s*已完成$"#),
            ("frequent_count", #"^我的常购库\s*\((\d+)\)$"#),
            ("custom_mins", #"^自定义\((\d+)分\)$"#),
            ("mins_vibrate", #"^(\d+)分后\s*📳$"#),
            ("in_mins", #"^(\d+)分钟后$"#),
            ("countdown_hm", #"^24小时倒数：(\d+)小时(\d+)分后可再次打卡$"#),
            ("countdown_m", #"^24小时倒数：(\d+)分钟后可再次打卡$"#),
            ("lockout_try", #"^绘错次数过多，请\s*(\d+)\s*秒后再试$"#),
            ("lockout_five", #"^绘错\s*5\s*次，已暂停\s*(\d+)\s*秒$"#),
            ("confirm_clear_bought", #"^确定要清空已标记为已买的\s*(\d+)\s*项物品吗？$"#),
            ("confirm_delete_vault", #"^确定要删除「(.+)」的密码记录吗？此操作无法撤销。$"#),
            ("confirm_delete_vault_short", #"^确定要删除「(.+)」的密码记录吗？$"#),
            ("confirm_delete_todo", #"^确定要删除待办「(.+)」吗？$"#),
            ("confirm_delete_grocery", #"^确定要从买菜清单中删除「(.+)」吗？$"#),
            ("confirm_delete_undo", #"^确定要删除「(.+)」吗？此操作无法撤销。$"#),
            ("confirm_delete_generic", #"^确定要删除「(.+)」吗？$"#),
            ("added_grocery", #"^已将「(.+)」加入买菜清单$"#),
            ("no_search_results", #"^🔍\s*未找到与「(.+)」相关的脑雾记录$"#),
            ("habit_exists_plain", #"^「(.+)」已在打卡列表中，无需重复添加\s*✨$"#),
            ("already_checked_in", #"^「(.+)」今日已打卡，不可重复打卡\s*✨$"#),
            ("checked_in_toast", #"^(.+)【(.+)】今日已打卡！✨$"#),
            ("todo_time_up", #"^「(.+)」设定时间已到，快去完成吧～$"#),
            ("wishlist_cool_ended", #"^「(.+)」的冷静期已结束，来看看现在是否依然想买？$"#),
            ("biometric_guard", #"^(.+)\s*硬件守护$"#),
            ("todo_due_soon", #"^「(.+)」还有\s*(\d+)\s*分钟到期$"#),
            ("habit_pending_alert", #"^今日还有\s*(\d+)\s*项习惯未打卡，别忘记完成哦\s*✨$"#)
        ]
        return patterns.compactMap { id, pat in
            guard let rx = try? NSRegularExpression(pattern: pat, options: [.dotMatchesLineSeparators]) else { return nil }
            return TemplateRule(id: id, regex: rx)
        }
    }()

    nonisolated public static func lookup(zh: String, en: String, langCode: String) -> String {
        if let translated = payload.exact[zh]?[langCode], !translated.isEmpty {
            return translated
        }
        let fullRange = NSRange(zh.startIndex..<zh.endIndex, in: zh)
        for rule in rules {
            guard let match = rule.regex.firstMatch(in: zh, range: fullRange),
                  var template = payload.templates[rule.id]?[langCode], !template.isEmpty else {
                continue
            }
            for idx in 1..<match.numberOfRanges {
                let r = match.range(at: idx)
                let val = Range(r, in: zh).map { String(zh[$0]) } ?? ""
                template = template.replacingOccurrences(of: "{\(idx - 1)}", with: val)
            }
            return template
        }
        return en
    }
}
