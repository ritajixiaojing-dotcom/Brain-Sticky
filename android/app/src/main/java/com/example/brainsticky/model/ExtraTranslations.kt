package com.example.brainsticky.model

import android.content.Context
import org.json.JSONObject

/**
 * Shared runtime lookup for the 12 additional languages
 * (hi, ar, bn, pt, id, ur, ru, pcm, mr, tr, it, vi)
 * backed by assets/extra_translations.json.
 */
object ExtraTranslations {
    @Volatile
    private var initialized = false
    private var exactMap: Map<String, Map<String, String>> = emptyMap()
    private var templateMap: Map<String, Map<String, String>> = emptyMap()

    private data class TemplateRule(val id: String, val regex: Regex)

    private val rules: List<TemplateRule> = listOf(
        TemplateRule("clouds_emoji", Regex("""^☁️\s*(\d+)\s*朵$""")),
        TemplateRule("clouds_plain", Regex("""^(\d+)\s*朵$""")),
        TemplateRule("items_unit", Regex("""^(\d+)\s*件$""")),
        TemplateRule("entries_unit", Regex("""^(\d+)\s*项$""")),
        TemplateRule("more_items", Regex("""^\+\s*还有\s*(\d+)\s*项，点击进入查看详情\s*›$""")),
        TemplateRule("cool_days_left", Regex("""^冷静还剩\s*(\d+)\s*天$""")),
        TemplateRule("days_left", Regex("""^还剩\s*(\d+)\s*天$""")),
        TemplateRule("total_checkin_days", Regex("""^累计打卡\s*(\d+)\s*天$""")),
        TemplateRule("total_days_short", Regex("""^累计\s*(\d+)\s*天$""")),
        TemplateRule("kept_days", Regex("""^已坚持\s*(\d+)\s*天$""")),
        TemplateRule("streak_days", Regex("""^🔥\s*连续\s*(\d+)\s*天$""")),
        TemplateRule("today_count", Regex("""^今日\s*(\d+)\s*次$""")),
        TemplateRule("matches_count", Regex("""^共匹配\s*(\d+)\s*条$""")),
        TemplateRule("saved_notes", Regex("""^已存\s*(\d+)\s*条灵感$""")),
        TemplateRule("saved_vault", Regex("""^已存\s*(\d+)\s*条凭证$""")),
        TemplateRule("collected_pending", Regex("""^共收集\s*(\d+)\s*项待办/待打卡外脑记录$""")),
        TemplateRule("pending_jump", Regex("""^当前累计\s*(\d+)\s*项待办/记录，点击可直达：$""")),
        TemplateRule("header_todos", Regex("""^📋\s*待办事项\s*\((\d+)\)$""")),
        TemplateRule("header_grocery", Regex("""^🥦\s*待买补货\s*\((\d+)\)$""")),
        TemplateRule("header_wishlist", Regex("""^🛍️\s*剁手冷静\s*\((\d+)\)$""")),
        TemplateRule("header_habits", Regex("""^🎯\s*今日待打卡\s*\((\d+)\)$""")),
        TemplateRule("today_done_pair", Regex("""^今日打卡：(\d+)\s*/\s*(\d+)\s*已完成$""")),
        TemplateRule("done_pair", Regex("""^(\d+)\s*/\s*(\d+)\s*已完成$""")),
        TemplateRule("frequent_count", Regex("""^我的常购库\s*\((\d+)\)$""")),
        TemplateRule("custom_mins", Regex("""^自定义\((\d+)分\)$""")),
        TemplateRule("mins_vibrate", Regex("""^(\d+)分后\s*📳$""")),
        TemplateRule("in_mins", Regex("""^(\d+)分钟后$""")),
        TemplateRule("countdown_hm", Regex("""^24小时倒数：(\d+)小时(\d+)分后可再次打卡$""")),
        TemplateRule("countdown_m", Regex("""^24小时倒数：(\d+)分钟后可再次打卡$""")),
        TemplateRule("lockout_try", Regex("""^绘错次数过多，请\s*(\d+)\s*秒后再试$""")),
        TemplateRule("lockout_five", Regex("""^绘错\s*5\s*次，已暂停\s*(\d+)\s*秒$""")),
        TemplateRule("confirm_clear_bought", Regex("""^确定要清空已标记为已买的\s*(\d+)\s*项物品吗？$""")),
        TemplateRule("confirm_delete_vault", Regex("""^确定要删除「(.+)」的密码记录吗？此操作无法撤销。$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("confirm_delete_vault_short", Regex("""^确定要删除「(.+)」的密码记录吗？$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("confirm_delete_todo", Regex("""^确定要删除待办「(.+)」吗？$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("confirm_delete_grocery", Regex("""^确定要从买菜清单中删除「(.+)」吗？$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("confirm_delete_undo", Regex("""^确定要删除「(.+)」吗？此操作无法撤销。$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("confirm_delete_generic", Regex("""^确定要删除「(.+)」吗？$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("added_grocery", Regex("""^已将「(.+)」加入买菜清单$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("no_search_results", Regex("""^🔍\s*未找到与「(.+)」相关的脑雾记录$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("habit_exists_plain", Regex("""^「(.+)」已在打卡列表中，无需重复添加\s*✨$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("already_checked_in", Regex("""^「(.+)」今日已打卡，不可重复打卡\s*✨$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("checked_in_toast", Regex("""^(.+)【(.+)】今日已打卡！✨$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("todo_time_up", Regex("""^「(.+)」设定时间已到，快去完成吧～$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("wishlist_cool_ended", Regex("""^「(.+)」的冷静期已结束，来看看现在是否依然想买？$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("biometric_guard", Regex("""^(.+)\s*硬件守护$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("todo_due_soon", Regex("""^「(.+)」还有\s*(\d+)\s*分钟到期$""", RegexOption.DOT_MATCHES_ALL)),
        TemplateRule("habit_pending_alert", Regex("""^今日还有\s*(\d+)\s*项习惯未打卡，别忘记完成哦\s*✨$""", RegexOption.DOT_MATCHES_ALL))
    )

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            try {
                val raw = context.applicationContext.assets.open("extra_translations.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JSONObject(raw)
                exactMap = parseSection(root.optJSONObject("exact"))
                templateMap = parseSection(root.optJSONObject("templates"))
            } catch (_: Exception) {
                exactMap = emptyMap()
                templateMap = emptyMap()
            } finally {
                initialized = true
            }
        }
    }

    private fun parseSection(obj: JSONObject?): Map<String, Map<String, String>> {
        if (obj == null) return emptyMap()
        val result = HashMap<String, Map<String, String>>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val inner = obj.optJSONObject(k) ?: continue
            val map = HashMap<String, String>(inner.length())
            val langs = inner.keys()
            while (langs.hasNext()) {
                val lc = langs.next()
                map[lc] = inner.optString(lc)
            }
            result[k] = map
        }
        return result
    }

    fun lookup(zh: String, en: String, langCode: String): String {
        exactMap[zh]?.get(langCode)?.takeIf { it.isNotEmpty() }?.let { return it }
        for (rule in rules) {
            val match = rule.regex.matchEntire(zh) ?: continue
            var template = templateMap[rule.id]?.get(langCode)?.takeIf { it.isNotEmpty() } ?: continue
            for (idx in 1 until match.groupValues.size) {
                template = template.replace("{${idx - 1}}", match.groupValues[idx])
            }
            return template
        }
        return en
    }
}
