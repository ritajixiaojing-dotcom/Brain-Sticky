package com.example.brainsticky.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class AppLanguage(val code: String, val displayName: String, val shortCode: String, val isRtl: Boolean = false) {
    CHINESE("zh", "🇨🇳 简体中文", "简中"),
    ENGLISH("en", "🇺🇸 English", "EN"),
    JAPANESE("ja", "🇯🇵 日本語", "日本語"),
    KOREAN("ko", "🇰🇷 한국어", "한국어"),
    SPANISH("es", "🇪🇸 Español", "ES"),
    FRENCH("fr", "🇫🇷 Français", "FR"),
    GERMAN("de", "🇩🇪 Deutsch", "DE"),
    HINDI("hi", "🇮🇳 हिन्दी", "HI"),
    ARABIC("ar", "🇸🇦 العربية", "AR", isRtl = true),
    BENGALI("bn", "🇧🇩 বাংলা", "BN"),
    PORTUGUESE("pt", "🇧🇷 Português", "PT"),
    INDONESIAN("id", "🇮🇩 Indonesia", "ID"),
    URDU("ur", "🇵🇰 اردو", "UR", isRtl = true),
    RUSSIAN("ru", "🇷🇺 Русский", "RU"),
    NIGERIAN_PIDGIN("pcm", "🇳🇬 Naijá", "PCM"),
    MARATHI("mr", "🇮🇳 मराठी", "MR"),
    TURKISH("tr", "🇹🇷 Türkçe", "TR"),
    ITALIAN("it", "🇮🇹 Italiano", "IT"),
    VIETNAMESE("vi", "🇻🇳 Tiếng Việt", "VI"),
    THAI("th", "🇹🇭 ไทย", "TH"),
    FILIPINO("fil", "🇵🇭 Filipino", "FIL"),
    MALAY("ms", "🇲🇾 Melayu", "MS"),
    TELUGU("te", "🇮🇳 తెలుగు", "TE"),
    HAUSA("ha", "🇳🇬 Hausa", "HA"),
    TAMIL("ta", "🇮🇳 தமிழ்", "TA"),
    POLISH("pl", "🇵🇱 Polski", "PL"),
    DUTCH("nl", "🇳🇱 Nederlands", "NL"),
    UKRAINIAN("uk", "🇺🇦 Українська", "UK"),
    PERSIAN("fa", "🇮🇷 فارسی", "FA", isRtl = true);

    fun next(): AppLanguage {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    @Suppress("UNUSED_PARAMETER")
    fun pick(
        zh: String,
        zhHant: String,
        en: String,
        ja: String,
        ko: String,
        es: String,
        fr: String,
        de: String
    ): String = when (this) {
        CHINESE -> zh
        ENGLISH -> en
        JAPANESE -> ja
        KOREAN -> ko
        SPANISH -> es
        FRENCH -> fr
        GERMAN -> de
        HINDI, ARABIC, BENGALI, PORTUGUESE, INDONESIAN, URDU, RUSSIAN, NIGERIAN_PIDGIN, MARATHI, TURKISH, ITALIAN, VIETNAMESE,
        THAI, FILIPINO, MALAY, TELUGU, HAUSA, TAMIL, POLISH, DUTCH, UKRAINIAN, PERSIAN ->
            ExtraTranslations.lookup(zh, en, code)
    }

    val cancelLabel: String get() = pick("取消", "取消", "Cancel", "キャンセル", "취소", "Cancelar", "Annuler", "Abbrechen")
    val saveLabel: String get() = pick("保存", "儲存", "Save", "保存", "저장", "Guardar", "Enregistrer", "Speichern")
    val deleteLabel: String get() = pick("删除", "刪除", "Delete", "削除", "삭제", "Eliminar", "Supprimer", "Löschen")
    val clearLabel: String get() = pick("清空", "清空", "Clear", "クリア", "비우기", "Limpiar", "Effacer", "Leeren")
    val clearAllLabel: String get() = pick("清空全部", "全部清空", "Clear All", "すべて削除", "모두 삭제", "Vaciar todo", "Tout effacer", "Alles löschen")
    val okLabel: String get() = pick("确定", "確定", "OK", "OK", "확인", "Aceptar", "OK", "OK")
    val closeLabel: String get() = pick("关闭", "關閉", "Close", "閉じる", "닫기", "Cerrar", "Fermer", "Schließen")
    val shareLabel: String get() = pick("分享", "分享", "Share", "共有", "공유", "Compartir", "Partager", "Teilen")
    val editLabel: String get() = pick("编辑", "編輯", "Edit", "編集", "수정", "Editar", "Modifier", "Bearbeiten")
    val copyLabel: String get() = pick("复制", "複製", "Copy", "コピー", "복사", "Copiar", "Copier", "Kopieren")
    val copiedLabel: String get() = pick("已复制", "已複製", "Copied", "コピー済み", "복사됨", "Copiado", "Copié", "Kopiert")

    companion object {
        fun fromCode(code: String): AppLanguage = when (code.lowercase()) {
            // Legacy zh-Hant / zh-TW / zh-HK selections fall back to Simplified Chinese.
            "zh-hant", "zh-tw", "zh-hk" -> CHINESE
            "en" -> ENGLISH
            "ja" -> JAPANESE
            "ko" -> KOREAN
            "es" -> SPANISH
            "fr" -> FRENCH
            "de" -> GERMAN
            "hi" -> HINDI
            "ar", "arz" -> ARABIC
            "bn" -> BENGALI
            "pt", "pt-br", "pt-pt" -> PORTUGUESE
            "id", "in" -> INDONESIAN
            "ur" -> URDU
            "ru" -> RUSSIAN
            "pcm" -> NIGERIAN_PIDGIN
            "mr" -> MARATHI
            "tr" -> TURKISH
            "it" -> ITALIAN
            "vi" -> VIETNAMESE
            "th" -> THAI
            "fil", "tl" -> FILIPINO
            "ms" -> MALAY
            "te" -> TELUGU
            "ha" -> HAUSA
            "ta" -> TAMIL
            "pl" -> POLISH
            "nl" -> DUTCH
            "uk" -> UKRAINIAN
            "fa" -> PERSIAN
            else -> CHINESE
        }

        fun fromLocaleTag(tag: String): AppLanguage? {
            val normalized = tag.lowercase().replace('_', '-')
            val primary = normalized.substringBefore('-')
            return when (primary) {
                "zh" -> CHINESE
                "en" -> ENGLISH
                "ja" -> JAPANESE
                "ko" -> KOREAN
                "es" -> SPANISH
                "fr" -> FRENCH
                "de" -> GERMAN
                "hi" -> HINDI
                "ar", "arz" -> ARABIC
                "bn" -> BENGALI
                "pt" -> PORTUGUESE
                "id", "in" -> INDONESIAN
                "ur" -> URDU
                "ru" -> RUSSIAN
                "pcm" -> NIGERIAN_PIDGIN
                "mr" -> MARATHI
                "tr" -> TURKISH
                "it" -> ITALIAN
                "vi" -> VIETNAMESE
                "th" -> THAI
                "fil", "tl" -> FILIPINO
                "ms" -> MALAY
                "te" -> TELUGU
                "ha" -> HAUSA
                "ta" -> TAMIL
                "pl" -> POLISH
                "nl" -> DUTCH
                "uk" -> UKRAINIAN
                "fa" -> PERSIAN
                else -> null
            }
        }

        fun fromPreferredLanguageTags(tags: Iterable<String>): AppLanguage {
            for (tag in tags) {
                fromLocaleTag(tag)?.let { return it }
            }
            return ENGLISH
        }
    }
}

@Serializable
enum class BentoCategory(
    val titleZh: String,
    val titleZhHant: String,
    val titleEn: String,
    val titleJa: String,
    val titleKo: String,
    val titleEs: String,
    val titleFr: String,
    val titleDe: String,
    val icon: String,
    val colorHex: String
) {
    TODO("待办", "待辦", "Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben", "checklist", "#FF6B6B"),
    DROPS("日常", "日常", "Daily", "メモ", "일상", "Notas", "Notes", "Notizen", "sparkles", "#FF9F1C"),
    VAULT("密码", "密碼", "Vault", "金庫", "보관함", "Claves", "Coffre", "Tresor", "lock", "#9D4EDD"),
    GROCERY("买菜", "買菜", "Market", "買い物", "장보기", "Compras", "Courses", "Einkauf", "cart", "#2EC4B6"),
    WISHLIST("剁手", "剁手", "Wishlist", "欲しい物", "위시", "Deseos", "Envies", "Wünsche", "gift", "#FF4081"),
    HABIT("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten", "target", "#4D88FF");

    fun getTitle(lang: AppLanguage): String = lang.pick(titleZh, titleZhHant, titleEn, titleJa, titleKo, titleEs, titleFr, titleDe)
}

enum class OmniType(
    val titleZh: String,
    val titleZhHant: String,
    val titleEn: String,
    val titleJa: String,
    val titleKo: String,
    val titleEs: String,
    val titleFr: String,
    val titleDe: String
) {
    TODO("待办", "待辦", "Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben"),
    DROP("日常", "日常", "Daily", "メモ", "일상", "Notas", "Notes", "Notizen"),
    GROCERY("买菜", "買菜", "Market", "買い物", "장보기", "Compras", "Courses", "Einkauf"),
    WISHLIST("剁手", "剁手", "Wishlist", "欲しい物", "위시", "Deseos", "Envies", "Wünsche"),
    PASSWORD("密码", "密碼", "Vault", "金庫", "보관함", "Claves", "Coffre", "Tresor"),
    HABIT("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten");

    fun getTitle(lang: AppLanguage): String = lang.pick(titleZh, titleZhHant, titleEn, titleJa, titleKo, titleEs, titleFr, titleDe)
}

@Serializable
enum class TodoPriority(
    val labelZh: String,
    val labelZhHant: String,
    val labelEn: String,
    val labelJa: String,
    val labelKo: String,
    val labelEs: String,
    val labelFr: String,
    val labelDe: String,
    val hexColor: String
) {
    URGENT("紧急", "緊急", "Urgent", "緊急", "긴급", "Urgente", "Urgent", "Dringend", "#FF5A5F"),
    NORMAL("日常", "日常", "Normal", "通常", "보통", "Normal", "Normal", "Normal", "#FF9F1C"),
    SOMEDAY("随缘", "隨緣", "Someday", "いつか", "언젠가", "Algún día", "Un jour", "Irgendwann", "#4D88FF");

    fun getLabel(lang: AppLanguage): String =
        if (this == NORMAL && lang != AppLanguage.CHINESE) {
            lang.pick("普通", "普通", "Normal", "通常", "보통", "Normal", "Normal", "Normal")
        } else {
            lang.pick(labelZh, labelZhHant, labelEn, labelJa, labelKo, labelEs, labelFr, labelDe)
        }
}

@Serializable
data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false,
    val priority: TodoPriority = TodoPriority.NORMAL,
    val reminderMinutes: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val dueAtMillis: Long? = null
)

@Serializable
data class StickyNoteItem(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val moodEmoji: String = "✨",
    val colorHex: String = "#FFF7D1",
    val textColorHex: String = "#1E293B",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
enum class VaultCategory(
    val labelZh: String,
    val labelZhHant: String,
    val labelEn: String,
    val labelJa: String,
    val labelKo: String,
    val labelEs: String,
    val labelFr: String,
    val labelDe: String
) {
    DROP("日常", "日常", "Drops", "メモ", "일상", "Notas", "Notes", "Notizen"),
    CUSTOM("密码", "密碼", "Custom", "カスタム", "사용자", "Claves", "Coffre", "Tresor");

    fun getLabel(lang: AppLanguage): String = lang.pick(labelZh, labelZhHant, labelEn, labelJa, labelKo, labelEs, labelFr, labelDe)
}

@Serializable
data class VaultItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: VaultCategory = VaultCategory.CUSTOM,
    val accountOrKey: String = "",
    val secretValue: String,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val isMasked: Boolean = true
)

@Serializable
enum class GroceryAisle(
    val labelZh: String,
    val labelZhHant: String,
    val labelEn: String,
    val labelJa: String,
    val labelKo: String,
    val labelEs: String,
    val labelFr: String,
    val labelDe: String,
    val icon: String
) {
    PRODUCE("果蔬", "蔬果", "Produce", "青果", "채소·과일", "Verduras", "Primeurs", "Obst & Gemüse", "🥬"),
    MEAT("肉禽", "肉禽", "Meat", "肉類", "정육", "Carnes", "Viandes", "Fleisch", "🥩"),
    DAIRY("乳品", "乳品", "Dairy", "乳製品", "유제품", "Lácteos", "Crèmerie", "Milchprodukte", "🥛"),
    SNACKS("零食", "零食", "Snacks", "お菓子", "간식", "Snacks", "Snacks", "Snacks", "🍿"),
    ESSENTIALS("粮油", "糧油", "Pantry", "調味料", "식료품", "Despensa", "Épicerie", "Vorrat", "🌾"),
    DAILY("百货", "百貨", "Daily", "日用品", "생활용품", "Hogar", "Maison", "Haushalt", "🧴"),
    OTHERS("其他", "其他", "Other", "その他", "기타", "Otros", "Autres", "Sonstiges", "📦");

    fun getLabel(lang: AppLanguage): String = lang.pick(labelZh, labelZhHant, labelEn, labelJa, labelKo, labelEs, labelFr, labelDe)
    fun getCuteTitle(lang: AppLanguage): String = "$icon ${getLabel(lang)}"
}

@Serializable
data class GroceryItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val aisle: GroceryAisle = GroceryAisle.OTHERS,
    val quantity: String = "1",
    val isBought: Boolean = false,
    val isFrequent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
enum class WishlistCurrency(
    val symbol: String,
    val nameZh: String,
    val nameZhHant: String,
    val nameEn: String,
    val nameJa: String,
    val nameKo: String,
    val nameEs: String,
    val nameFr: String,
    val nameDe: String
) {
    CNY("¥", "元", "元", "CNY", "元", "위안", "CNY", "CNY", "CNY"),
    USD("$", "美元", "美元", "USD", "米ドル", "달러", "USD", "USD", "USD"),
    JPY("円", "日币", "日圓", "JPY", "日本円", "엔", "JPY", "JPY", "JPY"),
    EUR("€", "欧元", "歐元", "EUR", "ユーロ", "유로", "EUR", "EUR", "EUR");

    fun getName(lang: AppLanguage): String = lang.pick(nameZh, nameZhHant, nameEn, nameJa, nameKo, nameEs, nameFr, nameDe)

    fun format(price: Double): String {
        val isWhole = kotlin.math.abs(price % 1.0) < 0.001
        val magnitudeStr = if (isWhole) {
            kotlin.math.abs(price.toLong()).toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", kotlin.math.abs(price)).trimEnd('0').trimEnd('.')
        }
        return if (this == JPY) {
            if (price < 0) "-$magnitudeStr 円" else "$magnitudeStr 円"
        } else {
            if (price < 0) "-$symbol$magnitudeStr" else "$symbol$magnitudeStr"
        }
    }

    companion object {
        fun formatEditablePrice(price: Double): String {
            if (price == 0.0) return ""
            return if (kotlin.math.abs(price % 1.0) < 0.001) {
                price.toLong().toString()
            } else {
                String.format(java.util.Locale.US, "%.2f", price).trimEnd('0').trimEnd('.')
            }
        }

        fun parsePriceInput(raw: String): Double {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return 0.0
            val normalized = if (trimmed.contains(",") && !trimmed.contains(".")) {
                val parts = trimmed.split(",")
                if (parts.size == 2 && parts[1].length in 1..2 && parts[1].all { it.isDigit() }) {
                    "${parts[0]}.${parts[1]}"
                } else {
                    trimmed.replace(",", "")
                }
            } else {
                trimmed.replace(",", "")
            }
            return normalized.toDoubleOrNull()?.let { if (it == -0.0) 0.0 else it } ?: 0.0
        }
        fun fromSymbol(sym: String): WishlistCurrency {
            return when (sym) {
                "$", "USD" -> USD
                "円", "JPY", "JP¥" -> JPY
                "€", "EUR" -> EUR
                else -> CNY
            }
        }
    }
}

@Serializable
data class WishlistItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val targetPrice: Double = 0.0,
    val currency: String = "¥",
    val coolOffDaysTotal: Int = 14,
    val coolOffStartDate: Long = System.currentTimeMillis(),
    val notes: String = "",
    val isPurchased: Boolean = false,
    val isAbandoned: Boolean = false
) {
    val daysPassed: Int
        get() {
            val diff = System.currentTimeMillis() - coolOffStartDate
            return (diff / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
        }

    val daysRemaining: Int
        get() = if (coolOffDaysTotal >= 9999) 9999 else (coolOffDaysTotal - daysPassed).coerceAtLeast(0)

    val coolOffProgress: Float
        get() {
            if (coolOffDaysTotal >= 9999) return 0f
            if (coolOffDaysTotal <= 0) return 1f
            return (daysPassed.toFloat() / coolOffDaysTotal.toFloat()).coerceIn(0f, 1f)
        }
}

@Serializable
data class CustomEntryItem(
    val id: String = UUID.randomUUID().toString(),
    val icon: String = "⭐️",
    val title: String,
    val detail: String = "",
    val isCompleted: Boolean = false,
    val streakDays: Int = 0,
    val count: Int = 0,
    val lastCompletedDate: String = "",
    val historyDates: List<String> = emptyList(),
    val lastCheckedInTimestamp: Long = 0L
) {
    /**
     * Canonical check-in active state shared by HabitsScreen, Dashboard cards, and Clouds overview.
     * Prevents checked-in habits from ever remaining inside pending "Clouds" while locked.
     */
    fun isCheckedInActive(
        nowMillis: Long = System.currentTimeMillis(),
        todayStr: String = ""
    ): Boolean {
        if (!isCompleted && count <= 0) return false
        if (lastCheckedInTimestamp > 0L) {
            return (nowMillis - lastCheckedInTimestamp) < DAY_MILLIS
        }
        return if (todayStr.isBlank()) {
            isCompleted || count > 0
        } else {
            isCompleted && lastCompletedDate == todayStr
        }
    }

    val isCheckedInWithin24Hours: Boolean
        get() = isCheckedInActive()

    companion object {
        const val DAY_MILLIS: Long = 24L * 3600L * 1000L
    }

    fun nextCheckInCountdown(lang: AppLanguage): String {
        if (lastCheckedInTimestamp <= 0L) {
            return lang.pick(
                "24小时后可再次打卡",
                "24小時後可再次打卡",
                "Next check-in in 24h",
                "24時間後に再チェック可能",
                "24시간 후 다시 체크인",
                "Próximo registro en 24h",
                "Prochain dans 24 h",
                "Nächster Check-in in 24 Std."
            )
        }
        val elapsed = System.currentTimeMillis() - lastCheckedInTimestamp
        val total24h = 24L * 3600L * 1000L
        if (elapsed >= total24h) {
            return lang.pick(
                "已满24小时，可+1打卡 ✨",
                "已滿24小時，可+1打卡 ✨",
                "24h reached, ready for +1 ✨",
                "24時間経過・+1できます ✨",
                "24시간 경과 · +1 가능 ✨",
                "¡24h cumplidas, listo para +1! ✨",
                "24 h écoulées · prêt pour +1 ✨",
                "24 Std. um · bereit für +1 ✨"
            )
        }
        val remaining = total24h - elapsed
        val hours = (remaining / (1000 * 3600)).toInt()
        val minutes = ((remaining % (1000 * 3600)) / (1000 * 60)).toInt()
        val safeMins = kotlin.math.max(1, minutes)
        return lang.pick(
            if (hours > 0) "24小时倒数：${hours}小时${minutes}分后可再次打卡" else "24小时倒数：${safeMins}分钟后可再次打卡",
            if (hours > 0) "24小時倒數：${hours}小時${minutes}分後可再次打卡" else "24小時倒數：${safeMins}分鐘後可再次打卡",
            if (hours > 0) "Next +1 available in ${hours}h ${minutes}m" else "Next +1 available in ${safeMins}m",
            if (hours > 0) "次の+1まで ${hours}時間${minutes}分" else "次の+1まで ${safeMins}分",
            if (hours > 0) "다음 +1까지 ${hours}시간 ${minutes}분" else "다음 +1까지 ${safeMins}분",
            if (hours > 0) "Próximo +1 en ${hours}h ${minutes}m" else "Próximo +1 en ${safeMins}m",
            if (hours > 0) "Prochain +1 dans ${hours} h ${minutes} min" else "Prochain +1 dans ${safeMins} min",
            if (hours > 0) "Nächstes +1 in ${hours} Std. ${minutes} Min." else "Nächstes +1 in ${safeMins} Min."
        )
    }
}

@Serializable
data class CustomModule(
    val id: String = "habit_module",
    val title: String = "打卡",
    val subtitle: String = "坚持微小日常，日积月累 ✨",
    val icon: String = "target",
    val themeColorHex: String = "#4D88FF",
    val entries: List<CustomEntryItem> = emptyList(),
    val totalCheckInDays: Int = 0,
    val checkInHistoryDates: List<String> = emptyList()
) {
    /// 每满 30 天奖励一个星星 ⭐
    val starCount: Int
        get() = totalCheckInDays / 30
}

data class BuiltinHabitPreset(
    val icon: String,
    val titleZh: String,
    val titleZhHant: String,
    val titleEn: String,
    val titleJa: String,
    val titleKo: String,
    val titleEs: String,
    val titleFr: String,
    val titleDe: String,
    val detailZh: String,
    val detailZhHant: String,
    val detailEn: String,
    val detailJa: String,
    val detailKo: String,
    val detailEs: String,
    val detailFr: String,
    val detailDe: String
) {
    fun getTitle(lang: AppLanguage): String = lang.pick(titleZh, titleZhHant, titleEn, titleJa, titleKo, titleEs, titleFr, titleDe)
    fun getDetail(lang: AppLanguage): String = lang.pick(detailZh, detailZhHant, detailEn, detailJa, detailKo, detailEs, detailFr, detailDe)

    companion object {
        val ALL = listOf(
            BuiltinHabitPreset("🏃", "晨跑锻炼", "晨跑鍛煉", "Morning Run", "朝ラン", "아침 러닝", "Correr", "Course", "Laufen",
                "有氧 20 分钟", "有氧 20 分鐘", "20 mins cardio", "有酸素 20分", "유산소 20분", "20 min de cardio", "20 min de cardio", "20 Min. Cardio"),
            BuiltinHabitPreset("💧", "多喝水", "多喝水", "Drink Water", "水分補給", "물 마시기", "Beber agua", "Boire de l'eau", "Wasser trinken",
                "每天 8 杯温水", "每天 8 杯溫水", "8 cups of water", "1日8杯のお水", "하루 물 8잔", "8 vasos al día", "8 verres par jour", "8 Gläser täglich"),
            BuiltinHabitPreset("🌙", "早睡早起", "早睡早起", "Sleep Early", "早寝", "일찍 자기", "Dormir pronto", "Dormir tôt", "Früh schlafen",
                "23:00 前放下手机", "23:00 前放下手機", "No phone after 11 PM", "23時前に就寝", "23시 전 취침", "Sin móvil a las 23:00", "Sans écran à 23 h", "Kein Handy ab 23 Uhr"),
            BuiltinHabitPreset("📖", "每日阅读", "每日閱讀", "Daily Reading", "読書", "독서", "Lectura diaria", "Lecture", "Lesen",
                "读 10 页好书", "讀 10 頁好書", "Read 10 pages", "毎日10ページ", "매일 10페이지", "Leer 10 páginas", "Lire 10 pages", "10 Seiten lesen"),
            BuiltinHabitPreset("🧘", "正念冥想", "正念冥想", "Meditation", "瞑想", "명상", "Meditación", "Méditation", "Meditation",
                "深呼吸放空 10 分钟", "深呼吸放空 10 分鐘", "10 mins breathing", "深呼吸 10分", "명상 10분", "10 min de respiración", "10 min de respiration", "10 Min. Atmung"),
            BuiltinHabitPreset("🦉", "多邻国", "多鄰國", "Duolingo", "Duolingo", "듀오링고", "Duolingo", "Duolingo", "Duolingo",
                "今日语言练习打卡", "今日語言練習打卡", "Daily language lesson", "語学レッスン1回", "매일 1레슨", "Lección diaria", "1 leçon par jour", "1 Lektion täglich"),
            BuiltinHabitPreset("🍳", "在家做饭", "在家做飯", "Home Cooking", "自炊", "집밥 요리", "Cocinar en casa", "Cuisiner", "Selbst kochen",
                "健康饮食少外卖", "健康飲食少外賣", "Healthy home-cooked meal", "ヘルシーな手料理", "건강한 집밥", "Comida casera sana", "Fait maison sain", "Gesund kochen"),
            BuiltinHabitPreset("🐱", "照顾宠物", "照顧寵物", "Pet Care", "ペットの世話", "반려동물 돌봄", "Mascotas", "Animaux", "Haustier",
                "喂食铲屎与陪伴", "餵食清潔與陪伴", "Feed & cuddle pets", "ごはんとお散歩", "산책과 급식", "Cuidar y pasear", "Nourrir et promener", "Füttern & Gassi"),
            BuiltinHabitPreset("👶", "耐心带娃", "耐心帶娃", "Parenting", "育児", "육아 타임", "Crianza", "Enfants", "Familienzeit",
                "温柔陪伴好脾气", "溫柔陪伴好脾氣", "Mindful & gentle parenting", "やさしく寄り添う", "다정한 돌봄", "Tiempo en familia", "Moments doux", "Geduldige Zeit"),
            BuiltinHabitPreset("🧹", "整理房间", "整理房間", "Tidy Room", "お片付け", "방 정리", "Ordenar", "Ranger", "Aufräumen",
                "随手收拾整洁空间", "隨手收拾整潔空間", "Clean & tidy living space", "きれいな部屋づくり", "깔끔한 공간", "Espacio ordenado", "Espace rangé", "Ordnung halten"),
            BuiltinHabitPreset("🧘‍♀️", "瑜伽", "瑜伽", "Yoga", "ヨガ", "요가", "Yoga", "Yoga", "Yoga",
                "拉伸舒展与塑形", "拉伸舒展與塑形", "Stretch & body alignment", "ストレッチ", "스트레칭", "Estirar y relajar", "Étirements", "Dehnen & Yoga"),
            BuiltinHabitPreset("☕️", "咖啡茶饮", "咖啡茶飲", "Coffee & Tea", "コーヒー・お茶", "커피·차", "Café y té", "Café & Thé", "Kaffee & Tee",
                "享受一杯惬意慢时光", "享受一杯愜意慢時光", "Mindful sip & slow time", "ホッと一息", "여유로운 한 잔", "Pausa relajante", "Pause détente", "Auszeit genießen"),
            BuiltinHabitPreset("💰", "今日记账", "今日記帳", "Expense Tracking", "家計簿", "가계부", "Gastos diarios", "Dépenses", "Ausgaben",
                "记录每一笔开销", "記錄每一筆開銷", "Log all daily spendings", "支出を記録", "지출 기록", "Anotar gastos", "Suivre les dépenses", "Ausgaben notieren"),
            BuiltinHabitPreset("🧴", "早晚护肤", "早晚護膚", "Skincare Routine", "スキンケア", "스킨케어", "Cuidado facial", "Soin peau", "Hautpflege",
                "防晒与补水", "防曬與補水", "Moisturize & sunscreen", "保湿とUVケア", "보습과 선크림", "Hidratación y solar", "Hydratation & SPF", "Pflege & Sonnenschutz"),
            BuiltinHabitPreset("✨", "自定义", "自訂", "Custom", "カスタム", "직접 입력", "Personalizado", "Personnalisé", "Eigenes",
                "", "", "", "", "", "", "", "")
        )
    }
}
