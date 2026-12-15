package com.example.brainsticky.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.brainsticky.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class DataStore private constructor(context: Context) {
    // Must be declared FIRST before init { loadAll() } so property access never sees null.
    private val appContext: Context = context.applicationContext ?: context
    private val prefs: SharedPreferences = appContext.getSharedPreferences("brain_sticky_data", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private var isLoading = false

    var language by mutableStateOf(AppLanguage.CHINESE)
        private set

    var isFollowingSystemLanguage by mutableStateOf(true)
        private set

    var searchText by mutableStateOf("")

    var todos by mutableStateOf<List<TodoItem>>(emptyList())
        private set

    var stickyNotes by mutableStateOf<List<StickyNoteItem>>(emptyList())
        private set

    var vaultItems by mutableStateOf<List<VaultItem>>(emptyList())
        private set

    var groceryItems by mutableStateOf<List<GroceryItem>>(emptyList())
        private set

    var frequentGroceryList by mutableStateOf<List<GroceryItem>>(emptyList())
        private set

    var wishlistItems by mutableStateOf<List<WishlistItem>>(emptyList())
        private set

    var customModules by mutableStateOf<List<CustomModule>>(emptyList())
        private set

    var enableHaptics by mutableStateOf(true)
        private set

    init {
        ExtraTranslations.init(context)
        loadAll()
    }

    // MARK: - Language
    fun setAppLanguage(lang: AppLanguage) {
        isFollowingSystemLanguage = false
        language = lang
        prefs.edit().putString("app_lang", lang.code).apply()
        if (!isLoading) com.example.brainsticky.widget.BrainStickyWidgetProvider.updateAllWidgets(appContext, this)
    }

    fun setFollowSystemLanguage() {
        prefs.edit().remove("app_lang").apply()
        isFollowingSystemLanguage = true
        language = detectSystemLanguage()
        if (!isLoading) com.example.brainsticky.widget.BrainStickyWidgetProvider.updateAllWidgets(appContext, this)
    }

    fun toggleLanguage() {
        setAppLanguage(language.next())
    }

    private fun detectSystemLanguage(): AppLanguage {
        val tags = mutableListOf<String>()
        try {
            val locales = appContext.resources?.configuration?.locales
            if (locales != null) {
                for (i in 0 until locales.size()) {
                    tags.add(locales[i].toLanguageTag())
                }
            }
        } catch (_: Throwable) {
            // JVM unit tests without Android Resources fall through to Locale.getDefault().
        }
        tags.add(java.util.Locale.getDefault().toLanguageTag())
        return AppLanguage.fromPreferredLanguageTags(tags)
    }

    fun refreshSystemLanguageIfUnset() {
        if (prefs.getString("app_lang", null) == null) {
            isFollowingSystemLanguage = true
            val detected = detectSystemLanguage()
            if (detected != language) {
                language = detected
            }
        }
    }

    // MARK: - Canonical Dashboard & Clouds State
    val pendingTodos: List<TodoItem>
        get() = todos.filter { !it.isCompleted }

    val pendingGroceryItems: List<GroceryItem>
        get() = groceryItems.filter { !it.isBought }

    val activeWishlistItems: List<WishlistItem>
        get() = wishlistItems.filter { !it.isPurchased && !it.isAbandoned }

    fun activePendingHabits(nowMillis: Long = System.currentTimeMillis()): List<CustomEntryItem> {
        val todayStr = getTodayDateString(nowMillis)
        return customModules.flatMap { mod ->
            mod.entries.filter { !it.isCheckedInActive(nowMillis, todayStr) }
        }
    }

    fun totalCloudsCount(nowMillis: Long = System.currentTimeMillis()): Int {
        return pendingTodos.size +
            pendingGroceryItems.size +
            activeWishlistItems.size +
            activePendingHabits(nowMillis).size
    }

    // MARK: - Haptics (触觉震动)
    fun setHapticsEnabled(enabled: Boolean) {
        enableHaptics = enabled
        prefs.edit().putBoolean("enable_haptics", enabled).apply()
    }

    // MARK: - Persistence
    private fun loadAll() {
        isLoading = true
        try {
            val savedLang = prefs.getString("app_lang", null)
        if (savedLang != null) {
            isFollowingSystemLanguage = false
            language = AppLanguage.fromCode(savedLang)
        } else {
            isFollowingSystemLanguage = true
            language = detectSystemLanguage()
        }
        enableHaptics = prefs.getBoolean("enable_haptics", true)

        val todosJson = prefs.getString("todos", null)
        val notesJson = prefs.getString("notes", null)

        todos = if (todosJson != null) try { json.decodeFromString(todosJson) } catch (e: Exception) { emptyList() } else emptyList()
        stickyNotes = if (notesJson != null) try { json.decodeFromString(notesJson) } catch (e: Exception) { emptyList() } else emptyList()

        val vaultJson = prefs.getString("vault", null)
        vaultItems = if (vaultJson != null) try { json.decodeFromString(vaultJson) } catch (e: Exception) { emptyList() } else emptyList()

        val groceryJson = prefs.getString("grocery", null)
        groceryItems = if (groceryJson != null) try { json.decodeFromString(groceryJson) } catch (e: Exception) { emptyList() } else emptyList()

        val freqJson = prefs.getString("frequent_grocery", null)
        frequentGroceryList = if (freqJson != null) try { json.decodeFromString(freqJson) } catch (e: Exception) { emptyList() } else emptyList()

        val wishlistJson = prefs.getString("wishlist", null)
        wishlistItems = if (wishlistJson != null) try { json.decodeFromString(wishlistJson) } catch (e: Exception) { emptyList() } else emptyList()

        val customModulesJson = prefs.getString("custom_modules", null)
        customModules = if (customModulesJson != null) try { json.decodeFromString(customModulesJson) } catch (e: Exception) { emptyList() } else emptyList()

        if (customModules.isEmpty()) {
            customModules = listOf(
                CustomModule(
                    id = "habit_module",
                    title = language.pick("打卡", "打卡", "Habits", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten"),
                    subtitle = language.pick(
                        "坚持微小日常，日积月累 ✨",
                        "堅持微小日常，日積月累 ✨",
                        "Small daily habits, compounding over time ✨",
                        "小さな毎日の習慣をコツコツ積み重ねよう ✨",
                        "작은 일상을 꾸준히 쌓아가요 ✨",
                        "Pequeños hábitos diarios que suman ✨",
                        "De petites habitudes quotidiennes qui s'accumulent ✨",
                        "Kleine tägliche Gewohnheiten, die sich summieren ✨"
                    ),
                    icon = "target",
                    themeColorHex = "#4D88FF",
                    entries = emptyList()
                )
            )
        }

        // Deduplicate any duplicate habit entries with identical title
        var hadDuplicates = false
        customModules = customModules.map { mod ->
            val seen = mutableSetOf<String>()
            val unique = mutableListOf<CustomEntryItem>()
            for (entry in mod.entries) {
                val key = entry.title.trim().lowercase()
                if (key !in seen) {
                    seen.add(key)
                    unique.add(entry)
                } else {
                    hadDuplicates = true
                    val idx = unique.indexOfFirst { it.title.trim().lowercase() == key }
                    if (idx != -1) {
                        val existing = unique[idx]
                        unique[idx] = existing.copy(
                            count = maxOf(existing.count, entry.count),
                            streakDays = maxOf(existing.streakDays, entry.streakDays),
                            isCompleted = existing.isCompleted || entry.isCompleted,
                            historyDates = (existing.historyDates + entry.historyDates).distinct()
                        )
                    }
                }
            }
            mod.copy(entries = unique)
        }
        if (hadDuplicates) {
            saveCustomModules()
        }
        refreshHabitCycleStates()
        } finally {
            isLoading = false
        }
    }

    /**
     * Synchronizes each habit entry's `isCompleted` and `count` with its active check-in cycle so
     * HabitsScreen, Dashboard BentoCard, and CloudsOverview always stay 100% consistent.
     */
    fun refreshHabitCycleStates(nowMillis: Long = System.currentTimeMillis()) {
        val todayStr = getTodayDateString(nowMillis)
        var changed = false
        val updated = customModules.map { mod ->
            val refreshedEntries = mod.entries.map { entry ->
                val active = entry.isCheckedInActive(nowMillis, todayStr)
                if (active && (!entry.isCompleted || entry.count < 1)) {
                    changed = true
                    entry.copy(isCompleted = true, count = entry.count.coerceAtLeast(1))
                } else if (!active && (entry.isCompleted || entry.count != 0)) {
                    changed = true
                    entry.copy(isCompleted = false, count = 0)
                } else {
                    entry
                }
            }
            mod.copy(entries = refreshedEntries)
        }
        if (changed) {
            customModules = updated
            saveCustomModules()
        }
    }

    private fun saveTodos() {
        prefs.edit().putString("todos", json.encodeToString(todos)).apply()
        if (!isLoading) com.example.brainsticky.widget.BrainStickyWidgetProvider.updateAllWidgets(appContext, this)
    }
    private fun saveNotes() = prefs.edit().putString("notes", json.encodeToString(stickyNotes)).apply()
    private fun saveVault() = prefs.edit().putString("vault", json.encodeToString(vaultItems)).apply()
    private fun saveGrocery() {
        prefs.edit().putString("grocery", json.encodeToString(groceryItems)).apply()
        if (!isLoading) com.example.brainsticky.widget.BrainStickyWidgetProvider.updateAllWidgets(appContext, this)
    }
    private fun saveFrequentGrocery() = prefs.edit().putString("frequent_grocery", json.encodeToString(frequentGroceryList)).apply()
    private fun saveWishlist() {
        prefs.edit().putString("wishlist", json.encodeToString(wishlistItems)).apply()
        if (!isLoading) com.example.brainsticky.widget.BrainStickyWidgetProvider.updateAllWidgets(appContext, this)
    }
    private fun saveCustomModules() {
        prefs.edit().putString("custom_modules", json.encodeToString(customModules)).apply()
        if (!isLoading) com.example.brainsticky.widget.BrainStickyWidgetProvider.updateAllWidgets(appContext, this)
    }

    // MARK: - Todos
    fun addTodo(item: TodoItem) {
        val normalized = if (item.reminderMinutes != null && item.reminderMinutes > 0 && item.dueAtMillis == null) {
            item.copy(dueAtMillis = System.currentTimeMillis() + item.reminderMinutes * 60_000L)
        } else item
        todos = listOf(normalized) + todos
        saveTodos()
        com.example.brainsticky.notifications.TodoReminderManager.scheduleTodoReminder(appContext, normalized)
    }
    fun toggleTodo(id: String) {
        todos = todos.map { if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it }
        saveTodos()
        val item = todos.find { it.id == id }
        if (item != null) {
            if (item.isCompleted) {
                com.example.brainsticky.notifications.TodoReminderManager.cancelTodoReminder(appContext, id)
            } else {
                com.example.brainsticky.notifications.TodoReminderManager.scheduleTodoReminder(appContext, item)
            }
        }
    }
    fun updateTodo(item: TodoItem) {
        val previous = todos.find { it.id == item.id }
        val normalized = when {
            item.isCompleted || item.reminderMinutes == null || item.reminderMinutes <= 0 -> item.copy(dueAtMillis = null)
            previous != null && previous.reminderMinutes == item.reminderMinutes && previous.dueAtMillis != null -> item.copy(dueAtMillis = previous.dueAtMillis)
            else -> item.copy(dueAtMillis = System.currentTimeMillis() + item.reminderMinutes * 60_000L)
        }
        todos = todos.map { if (it.id == normalized.id) normalized else it }
        saveTodos()
        if (normalized.isCompleted) {
            com.example.brainsticky.notifications.TodoReminderManager.cancelTodoReminder(appContext, normalized.id)
        } else {
            com.example.brainsticky.notifications.TodoReminderManager.scheduleTodoReminder(appContext, normalized)
        }
    }
    fun deleteTodo(id: String) {
        com.example.brainsticky.notifications.TodoReminderManager.cancelTodoReminder(appContext, id)
        todos = todos.filter { it.id != id }
        saveTodos()
    }

    // MARK: - Sticky Notes (Drops)
    fun addStickyNote(note: StickyNoteItem) {
        stickyNotes = listOf(note) + stickyNotes
        saveNotes()
    }
    fun updateStickyNote(note: StickyNoteItem) {
        stickyNotes = stickyNotes.map { if (it.id == note.id) note else it }
        saveNotes()
    }
    fun deleteStickyNote(id: String) {
        stickyNotes = stickyNotes.filter { it.id != id }
        saveNotes()
    }

    // MARK: - Vault
    fun addVaultItem(item: VaultItem) {
        vaultItems = listOf(item) + vaultItems
        saveVault()
    }
    fun updateVaultItem(item: VaultItem) {
        vaultItems = vaultItems.map { if (it.id == item.id) item else it }
        saveVault()
    }
    fun toggleVaultMask(id: String) {
        vaultItems = vaultItems.map { if (it.id == id) it.copy(isMasked = !it.isMasked) else it }
        saveVault()
    }
    fun deleteVaultItem(id: String) {
        vaultItems = vaultItems.filter { it.id != id }
        saveVault()
    }

    // MARK: - Grocery
    fun addGroceryItem(item: GroceryItem) {
        groceryItems = groceryItems + item
        saveGrocery()
    }
    fun toggleGrocery(id: String) {
        groceryItems = groceryItems.map { if (it.id == id) it.copy(isBought = !it.isBought) else it }
        saveGrocery()
    }
    fun updateGroceryItem(item: GroceryItem) {
        val cleanedName = item.name.trim()
        val updated = if (cleanedName.isNotEmpty()) item.copy(name = cleanedName) else item
        groceryItems = groceryItems.map { if (it.id == updated.id) updated else it }
        saveGrocery()

        if (updated.isFrequent && updated.name.isNotBlank()) {
            val existingIdx = frequentGroceryList.indexOfFirst { it.name.equals(updated.name, ignoreCase = true) }
            if (existingIdx != -1) {
                frequentGroceryList = frequentGroceryList.mapIndexed { idx, freq ->
                    if (idx == existingIdx) freq.copy(aisle = updated.aisle, isFrequent = true) else freq
                }
                saveFrequentGrocery()
            } else {
                addFrequentGrocery(updated)
            }
        } else {
            val beforeSize = frequentGroceryList.size
            frequentGroceryList = frequentGroceryList.filterNot { it.name.equals(updated.name, ignoreCase = true) }
            if (frequentGroceryList.size != beforeSize) {
                saveFrequentGrocery()
            }
        }
    }
    fun deleteGroceryItem(id: String) {
        groceryItems = groceryItems.filter { it.id != id }
        saveGrocery()
    }
    fun clearBoughtGrocery() {
        groceryItems = groceryItems.filter { !it.isBought }
        saveGrocery()
    }
    fun addFrequentGrocery(item: GroceryItem) {
        val trimmed = item.name.trim()
        if (trimmed.isEmpty()) return
        if (frequentGroceryList.none { it.name.equals(trimmed, ignoreCase = true) }) {
            frequentGroceryList = listOf(item.copy(id = UUID.randomUUID().toString(), name = trimmed, isBought = false, isFrequent = true)) + frequentGroceryList
            saveFrequentGrocery()
        }
    }
    fun removeFrequentGrocery(id: String) {
        frequentGroceryList = frequentGroceryList.filter { it.id != id }
        saveFrequentGrocery()
    }
    fun clearAllFrequentGrocery() {
        frequentGroceryList = emptyList()
        saveFrequentGrocery()
    }

    // MARK: - Wishlist
    fun addWishlistItem(item: WishlistItem) {
        wishlistItems = listOf(item) + wishlistItems
        saveWishlist()
    }
    fun updateWishlistItem(item: WishlistItem) {
        wishlistItems = wishlistItems.map { if (it.id == item.id) item else it }
        saveWishlist()
    }
    fun toggleWishlistPurchased(id: String) {
        wishlistItems = wishlistItems.map { if (it.id == id) it.copy(isPurchased = !it.isPurchased, isAbandoned = false) else it }
        saveWishlist()
    }
    fun abandonWishlistItem(id: String) {
        wishlistItems = wishlistItems.map { if (it.id == id) it.copy(isAbandoned = true, isPurchased = false) else it }
        saveWishlist()
    }
    fun restoreWishlistItem(id: String) {
        wishlistItems = wishlistItems.map { if (it.id == id) it.copy(isAbandoned = false, isPurchased = false) else it }
        saveWishlist()
    }
    fun deleteWishlistItem(id: String) {
        wishlistItems = wishlistItems.filter { it.id != id }
        saveWishlist()
    }

    private fun getTodayDateString(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return sdf.format(java.util.Date(nowMillis))
    }

    private fun getYesterdayDateString(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = nowMillis
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return sdf.format(cal.time)
    }

    // MARK: - Custom Habits (Daily Check-in & Streak Calculation)
    fun incrementHabitEntry(
        moduleId: String,
        entryId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val todayStr = getTodayDateString(nowMillis)
        val yesterdayStr = getYesterdayDateString(nowMillis)
        var didCheckIn = false

        customModules = customModules.map { mod ->
            if (mod.id == moduleId) {
                val updatedEntries = mod.entries.map { entry ->
                    if (entry.id == entryId) {
                        if (entry.isCheckedInActive(nowMillis, todayStr)) {
                            return@map entry
                        }
                        didCheckIn = true
                        val newStreak = when {
                            entry.historyDates.contains(yesterdayStr) || entry.lastCompletedDate == yesterdayStr ->
                                entry.streakDays + 1
                            entry.lastCompletedDate == todayStr ->
                                entry.streakDays.coerceAtLeast(1)
                            else -> 1
                        }
                        val updatedHistory = (entry.historyDates + todayStr).distinct()
                        entry.copy(
                            isCompleted = true,
                            count = 1,
                            streakDays = newStreak,
                            lastCompletedDate = todayStr,
                            historyDates = updatedHistory,
                            lastCheckedInTimestamp = nowMillis
                        )
                    } else entry
                }

                if (!didCheckIn) {
                    mod
                } else {
                    // 模块级别按自然日去重累计总打卡天数（每满 30 天自动奖励一颗星）
                    val isNewCheckInDay = !mod.checkInHistoryDates.contains(todayStr)
                    val updatedModuleDates = if (isNewCheckInDay) (mod.checkInHistoryDates + todayStr).distinct() else mod.checkInHistoryDates
                    val updatedTotalDays = if (isNewCheckInDay) mod.totalCheckInDays + 1 else mod.totalCheckInDays

                    mod.copy(
                        entries = updatedEntries,
                        totalCheckInDays = updatedTotalDays,
                        checkInHistoryDates = updatedModuleDates
                    )
                }
            } else mod
        }
        if (didCheckIn) {
            saveCustomModules()
        }
        return didCheckIn
    }

    /// 测试与模拟专用：设置打卡天数以验证 30 天里程碑与星星展示
    fun setModuleCheckInDaysForTesting(moduleId: String, days: Int) {
        customModules = customModules.map { mod ->
            if (mod.id == moduleId) {
                mod.copy(totalCheckInDays = days.coerceAtLeast(0))
            } else mod
        }
        saveCustomModules()
    }

    fun toggleHabitEntry(moduleId: String, entryId: String) {
        incrementHabitEntry(moduleId, entryId)
    }

    fun resetAllHabitCounts(moduleId: String) {
        customModules = customModules.map { mod ->
            if (mod.id == moduleId) {
                val updatedEntries = mod.entries.map { entry ->
                    entry.copy(
                        isCompleted = false,
                        count = 0,
                        lastCompletedDate = "",
                        lastCheckedInTimestamp = 0L
                    )
                }
                mod.copy(entries = updatedEntries)
            } else mod
        }
        saveCustomModules()
    }

    fun clearAllHabitEntries(moduleId: String) {
        customModules = customModules.map { mod ->
            if (mod.id == moduleId) mod.copy(entries = emptyList()) else mod
        }
        saveCustomModules()
    }

    fun addHabitEntry(moduleId: String, entry: CustomEntryItem): Boolean {
        var added = false
        customModules = customModules.map { mod ->
            if (mod.id == moduleId) {
                val exists = mod.entries.any { it.title.trim().equals(entry.title.trim(), ignoreCase = true) }
                if (exists) {
                    mod
                } else {
                    added = true
                    mod.copy(entries = mod.entries + entry)
                }
            } else mod
        }
        if (added) {
            saveCustomModules()
        }
        return added
    }
    fun updateHabitEntry(moduleId: String, entry: CustomEntryItem) {
        customModules = customModules.map { mod ->
            if (mod.id == moduleId) {
                mod.copy(entries = mod.entries.map { if (it.id == entry.id) entry else it })
            } else mod
        }
        saveCustomModules()
    }
    fun deleteHabitEntry(moduleId: String, entryId: String) {
        customModules = customModules.map { mod ->
            if (mod.id == moduleId) {
                mod.copy(entries = mod.entries.filter { it.id != entryId })
            } else mod
        }
        saveCustomModules()
    }
    fun updateHabitModule(module: CustomModule) {
        customModules = customModules.map { if (it.id == module.id) module else it }
        saveCustomModules()
    }

    // MARK: - Sample Data & Reset
    fun seedSampleData(lang: AppLanguage = language) {
        val todayStr = getTodayDateString()
        val now = System.currentTimeMillis()
        val currencySym = when (lang) {
            AppLanguage.CHINESE -> "¥"
            AppLanguage.JAPANESE -> "円"
            AppLanguage.SPANISH, AppLanguage.FRENCH, AppLanguage.GERMAN, AppLanguage.ITALIAN -> "€"
            else -> "$"
        }
        todos = listOf(
            TodoItem(
                title = lang.pick(
                    "出门关掉厨房燃气与电源", "出門關掉廚房瓦斯與電源",
                    "Turn off kitchen stove & lights before leaving", "外出前にコンロと照明を消す",
                    "외출 전 가스레인지와 전원 끄기", "Apagar la estufa y luces antes de salir",
                    "Éteindre le gaz et les lumières avant de partir", "Herd und Licht vor dem Gehen ausschalten"
                ),
                priority = TodoPriority.URGENT,
                reminderMinutes = 15
            ),
            TodoItem(
                title = lang.pick(
                    "去菜鸟驿站取快件包裹", "去超商領取快遞包裹",
                    "Pick up packages from parcel locker", "宅配ボックスから荷物を受け取る",
                    "무인 택배함에서 택배 찾기", "Recoger paquetes del casillero",
                    "Récupérer les colis en point relais", "Pakete aus der Packstation abholen"
                ),
                priority = TodoPriority.NORMAL,
                reminderMinutes = 30
            ),
            TodoItem(
                title = lang.pick(
                    "整理周末徒步装备清单", "整理週末健行裝備清單",
                    "Pack hiking & outdoor gear for weekend", "週末のハイキング装備を準備する",
                    "주말 등산 및 야외 장비 챙기기", "Preparar equipo de senderismo para el finde",
                    "Préparer l'équipement de randonnée du week-end", "Wanderausrüstung fürs Wochenende packen"
                ),
                priority = TodoPriority.SOMEDAY
            )
        )
        stickyNotes = listOf(
            StickyNoteItem(
                content = lang.pick(
                    "今天晚霞特别美，像打翻了粉橙色的气泡水 🌇",
                    "今天晚霞特別美，像打翻了粉橙色的氣泡水 🌇",
                    "Gorgeous sunset today, looks like fizzy peach soda spilled across the sky 🌇",
                    "今日の夕焼けがピーチソーダみたいにきれいだった 🌇",
                    "오늘 노을이 복숭아 소다를 엎지른 것처럼 예쁘다 🌇",
                    "Qué atardecer tan bonito hoy, el cielo parece refresco de durazno 🌇",
                    "Superbe coucher de soleil ce soir, comme un soda à la pêche dans le ciel 🌇",
                    "Wunderschöner Sonnenuntergang heute, wie Pfirsichlimo am Himmel 🌇"
                ),
                moodEmoji = "✨",
                colorHex = "#FFF7D1"
            ),
            StickyNoteItem(
                content = lang.pick(
                    "想法：做一个极简的多语言个人第二大脑，清空所有脑雾与琐事 💡",
                    "想法：做一個極簡的多語言個人第二大腦，清空所有腦霧與瑣事 💡",
                    "Idea: A minimal second brain to clear all brain fog & mental clutter 💡",
                    "アイデア：ブレインフォグと雑事をすべて整理するミニマルな第2の脳 💡",
                    "아이디어: 브레인 포그와 잡념을 비우는 미니멀한 세컨드 브레인 💡",
                    "Idea: Un segundo cerebro minimalista para despejar toda la niebla mental 💡",
                    "Idée : Un second cerveau minimaliste pour dissiper le brouillard mental 💡",
                    "Idee: Ein minimalistisches zweites Gehirn gegen Brain Fog 💡"
                ),
                moodEmoji = "💡",
                colorHex = "#E8F5E9"
            )
        )
        vaultItems = listOf(
            VaultItem(
                title = lang.pick("门禁与入户密码", "門禁與大門密碼", "Home Gate & Entry Code", "玄関オートロック暗証番号", "현관 공동현관 비밀번호", "Código de entrada", "Code d'entrée immeuble", "Hauseingangscode"),
                accountOrKey = lang.pick("入户大门", "大門", "Front Door", "玄関ドア", "정문", "Puerta principal", "Porte principale", "Haustür"),
                secretValue = "9527#"
            ),
            VaultItem(
                title = lang.pick("家庭 Wi-Fi 口令", "家中 Wi-Fi 密碼", "Home Wi-Fi Password", "自宅 Wi-Fi パスワード", "우리 집 와이파이 비밀번호", "Contraseña Wi-Fi de casa", "Mot de passe Wi-Fi maison", "WLAN-Passwort zu Hause"),
                accountOrKey = "5G-Home-Ultra",
                secretValue = "SuperBrain2026!"
            )
        )
        groceryItems = listOf(
            GroceryItem(name = lang.pick("羽衣甘蓝 & 罗马生菜", "羽衣甘藍 & 蘿蔓生菜", "Organic Kale & Romaine Lettuce", "ケール & ロメインレタス", "유기농 케일 & 로메인", "Col rizada orgánica y lechuga", "Chou kale bio & laitue romaine", "Bio-Grünkohl & Römersalat"), aisle = GroceryAisle.PRODUCE),
            GroceryItem(name = lang.pick("高钙燕麦奶 1L", "高鈣燕麥奶 1L", "High Calcium Oat Milk 1L", "カルシウム入りオーツミルク 1L", "고칼슘 귀리우유 1L", "Leche de avena con calcio 1L", "Lait d'avoine enrichi 1L", "Haferdrink mit Kalzium 1L"), aisle = GroceryAisle.DAIRY),
            GroceryItem(name = lang.pick("原切牛眼肉牛排", "原切肋眼牛排", "Prime Ribeye Steak", "特選リブロースステーキ", "프라임 등심 스테이크", "Filete Ribeye selecto", "Entrecôte de bœuf", "Ribeye-Steak"), aisle = GroceryAisle.MEAT)
        )
        frequentGroceryList = listOf(
            GroceryItem(name = lang.pick("无抗鲜鸡蛋 10枚", "新鮮放牧雞蛋 10顆", "Fresh Organic Eggs 10-pack", "新鮮たまご 10個パック", "유기농 계란 10구", "Huevos orgánicos frescos (10 u.)", "Œufs bio frais (boîte de 10)", "Bio-Eier (10er-Pack)"), aisle = GroceryAisle.PRODUCE, isFrequent = true),
            GroceryItem(name = lang.pick("零卡气泡苏打水", "零卡氣泡蘇打水", "Zero Calorie Sparkling Soda", "ゼロカロリー炭酸水", "제로 칼로리 탄산수", "Agua con gas sin calorías", "Eau pétillante zéro calorie", "Sprudelwasser ohne Kalorien"), aisle = GroceryAisle.SNACKS, isFrequent = true)
        )
        wishlistItems = listOf(
            WishlistItem(
                title = lang.pick("降噪头戴式无线耳机", "降噪耳罩式無線耳機", "Noise-Canceling Wireless Headphones", "ノイズキャンセリングヘッドホン", "노이즈 캔슬링 무선 헤드폰", "Auriculares con cancelación de ruido", "Casque sans fil à réduction de bruit", "Noise-Cancelling-Kopfhörer"),
                targetPrice = if (lang == AppLanguage.JAPANESE) 39800.0 else if (lang == AppLanguage.CHINESE) 2299.0 else 299.0,
                currency = currencySym,
                coolOffDaysTotal = 14,
                coolOffStartDate = now - (1000L * 60 * 60 * 24 * 3),
                notes = lang.pick("等大促降价，先冷静两周看是否真需降噪", "等特價再看，先冷靜兩週確認需求", "Wait for seasonal sale, test if truly needed", "セール待ち・本当に必要か2週間様子見", "할인 시즌까지 2주 냉각기 갖고 고민하기", "Esperar oferta y evaluar si hace falta", "Attendre les promos et réfléchir 2 semaines", "Auf Angebot warten und 2 Wochen überlegen")
            ),
            WishlistItem(
                title = lang.pick("人体工学电脑升降桌", "人體工學電動升降桌", "Ergonomic Standing Desk", "昇降式エルゴノミクスデスク", "모션 데스크 스탠딩 책상", "Escritorio ergonómico elevable", "Bureau assis-debout ergonomique", "Ergonomischer Stehschreibtisch"),
                targetPrice = if (lang == AppLanguage.JAPANESE) 54000.0 else if (lang == AppLanguage.CHINESE) 1699.0 else 399.0,
                currency = currencySym,
                coolOffDaysTotal = 30,
                coolOffStartDate = now - (1000L * 60 * 60 * 24 * 12),
                notes = lang.pick("缓解颈椎酸痛", "舒緩肩頸痠痛", "Relieve neck and back strain", "首や肩の負担を軽減", "목과 허리 피로 완화", "Aliviar tensión de cuello y espalda", "Soulager les tensions du dos", "Nacken und Rücken entlasten")
            )
        )
        customModules = listOf(
            CustomModule(
                id = "habit_module",
                title = BentoCategory.HABIT.getTitle(lang),
                subtitle = lang.pick(
                    "坚持微小日常，日积月累 ✨", "堅持微小日常，日積月累 ✨",
                    "Small daily habits, compounding over time ✨", "小さな習慣の積み重ね ✨",
                    "작은 습관이 모여 큰 변화로 ✨", "Pequeños hábitos diarios, gran progreso ✨",
                    "De petits gestes quotidiens pour durer ✨", "Kleine tägliche Schritte zählen ✨"
                ),
                icon = "target",
                themeColorHex = "#4D88FF",
                entries = listOf(
                    CustomEntryItem(icon = "🏃", title = BuiltinHabitPreset.ALL[0].getTitle(lang), detail = BuiltinHabitPreset.ALL[0].getDetail(lang), streakDays = 7, count = 1, isCompleted = true, lastCompletedDate = todayStr, historyDates = listOf(todayStr), lastCheckedInTimestamp = now),
                    CustomEntryItem(icon = "💧", title = BuiltinHabitPreset.ALL[1].getTitle(lang), detail = BuiltinHabitPreset.ALL[1].getDetail(lang), streakDays = 12, count = 1, isCompleted = true, lastCompletedDate = todayStr, historyDates = listOf(todayStr), lastCheckedInTimestamp = now),
                    CustomEntryItem(icon = "📖", title = BuiltinHabitPreset.ALL[3].getTitle(lang), detail = BuiltinHabitPreset.ALL[3].getDetail(lang), streakDays = 5, isCompleted = false)
                )
            )
        )

        saveTodos()
        saveNotes()
        saveVault()
        saveGrocery()
        saveFrequentGrocery()
        saveWishlist()
        saveCustomModules()
    }

    fun clearAllData() {
        todos = emptyList()
        stickyNotes = emptyList()
        vaultItems = emptyList()
        groceryItems = emptyList()
        frequentGroceryList = emptyList()
        wishlistItems = emptyList()
        customModules = listOf(
            CustomModule(
                id = "habit_module",
                title = language.pick("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten"),
                subtitle = language.pick(
                    "坚持微小日常，日积月累 ✨",
                    "堅持微小日常，日積月累 ✨",
                    "Small daily habits, compounding over time ✨",
                    "小さな習慣の積み重ね ✨",
                    "작은 습관이 모여 큰 변화로 ✨",
                    "Pequeños hábitos diarios, gran progreso ✨",
                    "De petits gestes quotidiens pour durer ✨",
                    "Kleine tägliche Schritte zählen ✨"
                ),
                icon = "target",
                themeColorHex = "#4D88FF",
                entries = emptyList()
            )
        )

        saveTodos()
        saveNotes()
        saveVault()
        saveGrocery()
        saveFrequentGrocery()
        saveWishlist()
        saveCustomModules()
    }

    companion object {
        @Volatile
        private var instance: DataStore? = null

        fun getInstance(context: Context): DataStore {
            return instance ?: synchronized(this) {
                instance ?: DataStore(context.applicationContext).also { instance = it }
            }
        }

        internal fun createForTest(context: Context): DataStore = DataStore(context)
    }
}
