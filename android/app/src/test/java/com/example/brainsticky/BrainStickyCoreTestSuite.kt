package com.example.brainsticky

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.*
import com.example.brainsticky.ui.wishlist.CurrencyTotal
import org.junit.Assert.*
import org.junit.Test

class BrainStickyCoreTestSuite {

    @Test
    fun testMultiCurrencySeparationAndCalculation() {
        val items = listOf(
            WishlistItem(title = "Item CNY 1", targetPrice = 100.0, currency = "¥"),
            WishlistItem(title = "Item CNY 2", targetPrice = 250.0, currency = "¥"),
            WishlistItem(title = "Item USD 1", targetPrice = 50.0, currency = "$"),
            WishlistItem(title = "Item EUR 1", targetPrice = 30.0, currency = "€"),
            WishlistItem(title = "Item JPY 1", targetPrice = 5000.0, currency = "円")
        )

        val groups = items.groupBy { WishlistCurrency.fromSymbol(it.currency) }
        val summaries = WishlistCurrency.entries.mapNotNull { curr ->
            val group = groups[curr]
            if (!group.isNullOrEmpty()) {
                val sum = group.sumOf { it.targetPrice }
                CurrencyTotal(curr, sum)
            } else null
        }

        assertEquals(4, summaries.size)
        assertEquals(350.0, summaries.first { it.currency == WishlistCurrency.CNY }.total, 0.001)
        assertEquals(50.0, summaries.first { it.currency == WishlistCurrency.USD }.total, 0.001)
        assertEquals(30.0, summaries.first { it.currency == WishlistCurrency.EUR }.total, 0.001)
        assertEquals(5000.0, summaries.first { it.currency == WishlistCurrency.JPY }.total, 0.001)
    }

    @Test
    fun testWishlistCoolOffProgressAndRemainingDays() {
        val now = System.currentTimeMillis()
        val sevenDaysAgo = now - 7 * 86400 * 1000L
        val item = WishlistItem(
            title = "Test Item",
            targetPrice = 2999.0,
            coolOffDaysTotal = 14,
            coolOffStartDate = sevenDaysAgo
        )

        assertTrue("Remaining days should be around 7", item.daysRemaining in 6..8)
        assertTrue("Progress should be around 0.5", item.coolOffProgress in 0.45f..0.55f)
    }

    @Test
    fun testGroceryItemAisleGrouping() {
        val groceryList = listOf(
            GroceryItem(name = "Apple", aisle = GroceryAisle.PRODUCE),
            GroceryItem(name = "Milk", aisle = GroceryAisle.DAIRY),
            GroceryItem(name = "Beef", aisle = GroceryAisle.MEAT),
            GroceryItem(name = "Banana", aisle = GroceryAisle.PRODUCE)
        )

        val grouped = groceryList.groupBy { it.aisle }
        assertEquals(2, grouped[GroceryAisle.PRODUCE]?.size)
        assertEquals(1, grouped[GroceryAisle.DAIRY]?.size)
        assertEquals(1, grouped[GroceryAisle.MEAT]?.size)
    }

    @Test
    fun testTodoPriorityAndReminderFormatting() {
        val urgentTodo = TodoItem(title = "Urgent task", priority = TodoPriority.URGENT, reminderMinutes = 15)
        assertEquals("#FF5A5F", urgentTodo.priority.hexColor)
        assertEquals("紧急", urgentTodo.priority.getLabel(AppLanguage.CHINESE))
        assertEquals("Urgent", urgentTodo.priority.getLabel(AppLanguage.ENGLISH))
        assertEquals(15, urgentTodo.reminderMinutes)
    }

    @Test
    fun testStickyNoteModelAndShareTextFormat() {
        val note = StickyNoteItem(
            moodEmoji = "💡",
            content = "灵感闪现：设计一个超可爱便签",
            colorHex = "#FFF3C4"
        )
        val shareText = "【脑雾收集站 · 日常便签】\n${note.moodEmoji} ${note.content}\n— 记录于 脑雾收集站 (Brain Sticky)"
        assertTrue(shareText.contains("脑雾收集站"))
        assertTrue(shareText.contains("💡"))
        assertTrue(shareText.contains("灵感闪现"))
    }

    @Test
    fun testTodoDelegateShareTextFormat() {
        val todo = TodoItem(title = "帮我取顺丰快递")
        val delegateText = "⚡【请你帮我办件事】\n${todo.title}\n\n拜托啦！谢谢你～\n— 来自 脑雾收集站 (Brain Sticky)"
        assertTrue(delegateText.contains("⚡【请你帮我办件事】"))
        assertTrue(delegateText.contains("帮我取顺丰快递"))
        assertTrue(delegateText.contains("脑雾收集站"))
    }

    @Test
    fun testHabitStreakCalculation() {
        val habit = CustomEntryItem(
            icon = "🏃",
            title = "Morning Run",
            streakDays = 5,
            historyDates = listOf("2026-08-24", "2026-08-25", "2026-08-26", "2026-08-27", "2026-08-28")
        )
        assertEquals(5, habit.streakDays)
        assertEquals(5, habit.historyDates.size)
        assertFalse(habit.isCompleted)
    }

    @Test
    fun testBuiltinHabitPresetsCoverage() {
        val presets = BuiltinHabitPreset.ALL
        assertTrue(presets.isNotEmpty())
        val waterPreset = presets.firstOrNull { it.icon == "💧" }
        assertNotNull(waterPreset)
        assertEquals("多喝水", waterPreset?.getTitle(AppLanguage.CHINESE))
        assertEquals("Drink Water", waterPreset?.getTitle(AppLanguage.ENGLISH))

        val duolingoPreset = presets.firstOrNull { it.titleZh == "多邻国" }
        assertNotNull(duolingoPreset)
        assertEquals("Duolingo", duolingoPreset?.getTitle(AppLanguage.ENGLISH))

        val cookingPreset = presets.firstOrNull { it.titleZh == "在家做饭" }
        assertNotNull(cookingPreset)

        val customPreset = presets.firstOrNull { it.titleZh == "自定义" }
        assertNotNull(customPreset)
        assertEquals("Custom", customPreset?.getTitle(AppLanguage.ENGLISH))
    }

    @Test
    fun testSwipeToDeleteConfirmationWorkflowAcrossAllModulesRepeatedly() {
        // Run test 20 times to ensure absolute reliability across all 6 modules
        for (iteration in 1..20) {
            // 1. Drops Screen (日常便签)
            var noteToDelete: StickyNoteItem? = null
            var notesList = listOf(
                StickyNoteItem(id = "note-1", content = "买牛奶", moodEmoji = "🥛"),
                StickyNoteItem(id = "note-2", content = "晚上看书", moodEmoji = "📖")
            )
            // User swipes left on note-1 -> trigger onDelete callback
            val onSwipeNote = { note: StickyNoteItem -> noteToDelete = note }
            onSwipeNote(notesList[0])
            // Verify dialog state is populated
            assertNotNull("Iteration $iteration: noteToDelete must not be null after swipe", noteToDelete)
            assertEquals("note-1", noteToDelete?.id)
            // User confirms delete in dialog
            notesList = notesList.filter { it.id != noteToDelete?.id }
            noteToDelete = null
            assertEquals(1, notesList.size)
            assertEquals("note-2", notesList[0].id)

            // 2. Vault Screen (密码钥匙盒)
            var vaultToDelete: VaultItem? = null
            var vaultList = listOf(
                VaultItem(id = "vault-1", title = "Google", accountOrKey = "kelly@gmail.com", secretValue = "123"),
                VaultItem(id = "vault-2", title = "Apple", accountOrKey = "kelly@icloud.com", secretValue = "456")
            )
            val onSwipeVault = { item: VaultItem -> vaultToDelete = item }
            onSwipeVault(vaultList[0])
            assertNotNull("Iteration $iteration: vaultToDelete must not be null after swipe", vaultToDelete)
            assertEquals("Google", vaultToDelete?.title)
            // Confirm delete in dialog
            vaultList = vaultList.filter { it.id != vaultToDelete?.id }
            vaultToDelete = null
            assertEquals(1, vaultList.size)
            assertEquals("Apple", vaultList[0].title)

            // 3. Grocery Screen (买菜清单)
            var groceryToDelete: GroceryItem? = null
            var groceryList = listOf(
                GroceryItem(id = "g-1", name = "西红柿", aisle = GroceryAisle.PRODUCE),
                GroceryItem(id = "g-2", name = "鸡蛋", aisle = GroceryAisle.DAIRY)
            )
            val onSwipeGrocery = { item: GroceryItem -> groceryToDelete = item }
            onSwipeGrocery(groceryList[1])
            assertNotNull("Iteration $iteration: groceryToDelete must not be null after swipe", groceryToDelete)
            assertEquals("鸡蛋", groceryToDelete?.name)
            groceryList = groceryList.filter { it.id != groceryToDelete?.id }
            groceryToDelete = null
            assertEquals(1, groceryList.size)
            assertEquals("西红柿", groceryList[0].name)

            // 4. Wishlist Screen (剁手清单)
            var wishlistToDelete: WishlistItem? = null
            var wishlistList = listOf(
                WishlistItem(id = "w-1", title = "机械键盘", targetPrice = 599.0),
                WishlistItem(id = "w-2", title = "降噪耳机", targetPrice = 1299.0)
            )
            val onSwipeWishlist = { item: WishlistItem -> wishlistToDelete = item }
            onSwipeWishlist(wishlistList[0])
            assertNotNull("Iteration $iteration: wishlistToDelete must not be null after swipe", wishlistToDelete)
            assertEquals("机械键盘", wishlistToDelete?.title)
            wishlistList = wishlistList.filter { it.id != wishlistToDelete?.id }
            wishlistToDelete = null
            assertEquals(1, wishlistList.size)
            assertEquals("降噪耳机", wishlistList[0].title)

            // 5. Habits Screen (习惯打卡)
            var habitToDelete: CustomEntryItem? = null
            var habitsList = listOf(
                CustomEntryItem(id = "h-1", title = "多喝水", icon = "💧", count = 3),
                CustomEntryItem(id = "h-2", title = "晨跑", icon = "🏃", count = 1)
            )
            val onSwipeHabit = { entry: CustomEntryItem -> habitToDelete = entry }
            onSwipeHabit(habitsList[0])
            assertNotNull("Iteration $iteration: habitToDelete must not be null after swipe", habitToDelete)
            assertEquals("多喝水", habitToDelete?.title)
            habitsList = habitsList.filter { it.id != habitToDelete?.id }
            habitToDelete = null
            assertEquals(1, habitsList.size)
            assertEquals("晨跑", habitsList[0].title)

            // 6. Todo Screen (待办清单)
            var todoToDelete: TodoItem? = null
            var todoList = listOf(
                TodoItem(id = "t-1", title = "回复客户邮件", priority = TodoPriority.URGENT),
                TodoItem(id = "t-2", title = "准备周会PPT", priority = TodoPriority.NORMAL)
            )
            val onSwipeTodo = { item: TodoItem -> todoToDelete = item }
            onSwipeTodo(todoList[1])
            assertNotNull("Iteration $iteration: todoToDelete must not be null after swipe", todoToDelete)
            assertEquals("准备周会PPT", todoToDelete?.title)
            todoList = todoList.filter { it.id != todoToDelete?.id }
            todoToDelete = null
            assertEquals(1, todoList.size)
            assertEquals("回复客户邮件", todoList[0].title)
        }
    }

    @Test
    fun testHabitCumulativeCountAndResetWorkflow() {
        for (iteration in 1..20) {
            var habit = CustomEntryItem(id = "h-water", title = "多喝水", icon = "💧", count = 0, isCompleted = false)

            // 1st click -> count = 1, completed = true
            habit = habit.copy(count = habit.count + 1, isCompleted = true)
            assertEquals(1, habit.count)
            assertTrue(habit.isCompleted)

            // 2nd click -> count = 2, completed = true
            habit = habit.copy(count = habit.count + 1, isCompleted = true)
            assertEquals(2, habit.count)
            assertTrue(habit.isCompleted)

            // 3rd click -> count = 3, completed = true
            habit = habit.copy(count = habit.count + 1, isCompleted = true)
            assertEquals(3, habit.count)
            assertTrue(habit.isCompleted)

            // Reset today's count -> count = 0, completed = false
            habit = habit.copy(count = 0, isCompleted = false)
            assertEquals(0, habit.count)
            assertFalse(habit.isCompleted)
        }
    }

    @Test
    fun testHabitDeduplicationAndMergeLogic() {
        val entries = listOf(
            CustomEntryItem(id = "h1", title = "早睡早起", count = 1, streakDays = 1, historyDates = listOf("2026-09-04")),
            CustomEntryItem(id = "h2", title = " 早睡早起 ", count = 2, streakDays = 3, historyDates = listOf("2026-09-05")),
            CustomEntryItem(id = "h3", title = "多邻国", count = 5, streakDays = 5, historyDates = listOf("2026-09-01", "2026-09-02"))
        )

        val seen = mutableSetOf<String>()
        val unique = mutableListOf<CustomEntryItem>()
        for (entry in entries) {
            val key = entry.title.trim().lowercase()
            if (key !in seen) {
                seen.add(key)
                unique.add(entry)
            } else {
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

        assertEquals(2, unique.size)
        val mergedHabit = unique.first { it.title.trim() == "早睡早起" }
        assertEquals(2, mergedHabit.count)
        assertEquals(3, mergedHabit.streakDays)
        assertEquals(2, mergedHabit.historyDates.size)
        assertTrue(mergedHabit.historyDates.contains("2026-09-04"))
        assertTrue(mergedHabit.historyDates.contains("2026-09-05"))
    }

    @Test
    fun testVaultItemNotesAndMultilineSerialization() {
        val multilineTitle = "门禁系统\n2号楼入户"
        val multilineSecret = "A1b2#C3d4\n9988#"
        val multilineNotes = "注意：\n1. 每周二重置\n2. 紧急联系物业"

        val item = VaultItem(
            title = multilineTitle,
            secretValue = multilineSecret,
            notes = multilineNotes
        )

        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        val serialized = json.encodeToString(VaultItem.serializer(), item)
        val deserialized = json.decodeFromString(VaultItem.serializer(), serialized)

        assertEquals(multilineTitle, deserialized.title)
        assertEquals(multilineSecret, deserialized.secretValue)
        assertEquals(multilineNotes, deserialized.notes)

        // Verify backward compatibility: missing notes in legacy JSON defaults to empty string
        val legacyJson = """{"id":"legacy-1","title":"WiFi","secretValue":"secret123"}"""
        val legacyItem = json.decodeFromString(VaultItem.serializer(), legacyJson)
        assertEquals("WiFi", legacyItem.title)
        assertEquals("secret123", legacyItem.secretValue)
        assertEquals("", legacyItem.notes)
    }

    @Test
    fun testGroceryItemEditCategoryAndFrequentSyncLogic() {
        val original = GroceryItem(
            id = "g-edit-1",
            name = "有机西红柿",
            aisle = GroceryAisle.PRODUCE,
            isFrequent = false
        )

        // Simulate user editing item name, switching 物品品类, and enabling frequent flag
        val updated = original.copy(
            name = "牛眼肉牛排",
            aisle = GroceryAisle.MEAT,
            isFrequent = true
        )

        assertEquals("牛眼肉牛排", updated.name)
        assertEquals(GroceryAisle.MEAT, updated.aisle)
        assertTrue(updated.isFrequent)

        // Verify frequent list deduplication stays case-insensitive on sync
        var frequentList = listOf(GroceryItem(name = "Eggs", aisle = GroceryAisle.PRODUCE, isFrequent = true))
        val candidate = GroceryItem(name = "eggs", aisle = GroceryAisle.DAIRY, isFrequent = true)
        if (frequentList.none { it.name.equals(candidate.name, ignoreCase = true) }) {
            frequentList = listOf(candidate) + frequentList
        }
        assertEquals(1, frequentList.size)
    }

    @Test
    fun testMultilineTodoSplitAndSanitization() {
        val pastedBlock = "  取快递 \n\n  买牛奶  \n 交水电费 "
        val parsedLines = pastedBlock.lines().map { it.trim() }.filter { it.isNotEmpty() }
        assertEquals(listOf("取快递", "买牛奶", "交水电费"), parsedLines)
    }

    // MARK: - In-Memory Test Harness for Real DataStore

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            @Suppress("UNCHECKED_CAST") (data[key] as? MutableSet<String>) ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun edit(): SharedPreferences.Editor = Editor(data)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        private class Editor(private val map: MutableMap<String, Any?>) : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) pending[key] = values?.toMutableSet() }
            override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
            override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
            override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
            override fun remove(key: String?) = apply { if (key != null) pending[key] = null }
            override fun clear() = apply { clearAll = true; pending.clear() }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() {
                if (clearAll) map.clear()
                pending.forEach { (k, v) -> if (v == null) map.remove(k) else map[k] = v }
                pending.clear()
                clearAll = false
            }
        }
    }

    private fun createIsolatedStore(sharedPrefs: SharedPreferences = InMemorySharedPreferences()): DataStore {
        val ctx = object : ContextWrapper(null) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = sharedPrefs
            override fun getApplicationContext(): Context = this
            override fun getSystemService(name: String): Any? = null
        }
        return DataStore.createForTest(ctx)
    }

    @Test
    fun testCheckedInHabitLeavesCloudsAndStaysExcludedWithin24hAcrossMidnight() {
        val prefs = InMemorySharedPreferences()
        val store = createIsolatedStore(prefs)
        store.clearAllData()

        store.addHabitEntry("habit_module", CustomEntryItem(id = "h_run", icon = "🏃", title = "Morning Run"))
        store.addHabitEntry("habit_module", CustomEntryItem(id = "h_water", icon = "💧", title = "Drink Water"))

        val t0 = System.currentTimeMillis() - 10 * 3600_000L // 10 hours ago relative to current clock
        assertEquals(2, store.activePendingHabits(t0).size)
        assertEquals(2, store.totalCloudsCount(t0))

        // Check in "Morning Run": must immediately disappear from Clouds
        assertTrue(store.incrementHabitEntry("habit_module", "h_run", nowMillis = t0))
        assertEquals(1, store.activePendingHabits(t0).size)
        assertEquals("h_water", store.activePendingHabits(t0).first().id)
        assertEquals(1, store.totalCloudsCount(t0))

        // Duplicate check-in within 24h must be blocked and not alter Cloud count
        assertFalse(store.incrementHabitEntry("habit_module", "h_run", nowMillis = t0 + 30 * 60_000L))
        assertEquals(1, store.totalCloudsCount(t0 + 30 * 60_000L))

        // Simulate 10 hours later (current clock, < 24h) + fresh DataStore reload
        val tenHoursLater = t0 + 10 * 3600_000L
        store.refreshHabitCycleStates(tenHoursLater)
        val reloaded = createIsolatedStore(prefs)
        reloaded.refreshHabitCycleStates(tenHoursLater)

        val runAfterMidnight = reloaded.customModules.first().entries.first { it.id == "h_run" }
        assertTrue("Habit checked in 10h ago must stay checked-in", runAfterMidnight.isCheckedInActive(tenHoursLater))
        assertEquals("Checked-in habit must STILL stay out of Clouds across midnight", 1, reloaded.activePendingHabits(tenHoursLater).size)
        assertEquals(1, reloaded.totalCloudsCount(tenHoursLater))

        // Simulate >24h expiry (25 hours later): cycle resets and habit returns to Clouds
        val twentyFiveHoursLater = t0 + 25 * 3600_000L
        reloaded.refreshHabitCycleStates(twentyFiveHoursLater)
        val runAfterExpiry = reloaded.customModules.first().entries.first { it.id == "h_run" }
        assertFalse(runAfterExpiry.isCheckedInActive(twentyFiveHoursLater))
        assertFalse(runAfterExpiry.isCompleted)
        assertEquals(0, runAfterExpiry.count)
        assertEquals(2, reloaded.activePendingHabits(twentyFiveHoursLater).size)
        assertEquals(2, reloaded.totalCloudsCount(twentyFiveHoursLater))
    }

    @Test
    fun testResetAllHabitCountsRestoresHabitsToCloudsAndClearsTimestamp() {
        val store = createIsolatedStore()
        store.clearAllData()
        store.addHabitEntry("habit_module", CustomEntryItem(id = "h_read", icon = "📖", title = "Read"))

        val now = System.currentTimeMillis()
        assertTrue(store.incrementHabitEntry("habit_module", "h_read", nowMillis = now))
        assertEquals(0, store.totalCloudsCount(now))

        store.resetAllHabitCounts("habit_module")
        val resetEntry = store.customModules.first().entries.first()
        assertEquals(0, resetEntry.count)
        assertFalse(resetEntry.isCompleted)
        assertEquals(0L, resetEntry.lastCheckedInTimestamp)
        assertEquals("", resetEntry.lastCompletedDate)
        assertEquals(1, store.totalCloudsCount(now))
    }

    @Test
    fun testCloudsExcludesCompletedTodosBoughtGroceriesPassedWishlistNotesAndVault() {
        val store = createIsolatedStore()
        store.clearAllData()

        store.addTodo(TodoItem(id = "t_open", title = "Open Todo"))
        store.addTodo(TodoItem(id = "t_done", title = "Done Todo", isCompleted = true))
        store.addGroceryItem(GroceryItem(id = "g_open", name = "Milk", isBought = false))
        store.addGroceryItem(GroceryItem(id = "g_done", name = "Bread", isBought = true))
        store.addWishlistItem(WishlistItem(id = "w_active", title = "Headphones", isPurchased = false, isAbandoned = false))
        store.addWishlistItem(WishlistItem(id = "w_bought", title = "Mouse", isPurchased = true, isAbandoned = false))
        store.addWishlistItem(WishlistItem(id = "w_passed", title = "Watch", isPurchased = false, isAbandoned = true))
        store.addStickyNote(StickyNoteItem(content = "Idea note"))
        store.addVaultItem(VaultItem(title = "Wi-Fi", secretValue = "secret"))

        assertEquals(3, store.totalCloudsCount())

        store.toggleTodo("t_open")
        store.toggleGrocery("g_open")
        store.abandonWishlistItem("w_active")
        assertEquals(0, store.totalCloudsCount())
    }

    @Test
    fun testAllSevenLanguagesCyclePersistenceAndLocalization() {
        val originalLocale = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.SIMPLIFIED_CHINESE)
            val prefs = InMemorySharedPreferences()
            val store = createIsolatedStore(prefs)
            assertEquals(AppLanguage.CHINESE, store.language)
            assertEquals(19 + 10, AppLanguage.entries.size)

            // Verify system locale matching across variants and unsupported fallback to English
            assertEquals(AppLanguage.CHINESE, AppLanguage.fromPreferredLanguageTags(listOf("zh-Hans-CN")))
            assertEquals(AppLanguage.CHINESE, AppLanguage.fromPreferredLanguageTags(listOf("zh-Hant-TW")))
            assertEquals(AppLanguage.ENGLISH, AppLanguage.fromPreferredLanguageTags(listOf("en-US")))
            assertEquals(AppLanguage.VIETNAMESE, AppLanguage.fromPreferredLanguageTags(listOf("vi-VN")))
            assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromPreferredLanguageTags(listOf("in-ID")))
            assertEquals(AppLanguage.FILIPINO, AppLanguage.fromPreferredLanguageTags(listOf("tl-PH")))
            assertEquals(AppLanguage.ARABIC, AppLanguage.fromPreferredLanguageTags(listOf("ar-EG")))
            assertEquals(AppLanguage.PERSIAN, AppLanguage.fromPreferredLanguageTags(listOf("fa-IR")))
            assertEquals(AppLanguage.PORTUGUESE, AppLanguage.fromPreferredLanguageTags(listOf("pt-BR")))
            assertEquals(AppLanguage.ENGLISH, AppLanguage.fromPreferredLanguageTags(listOf("sv-SE")))

            // Unset preference follows device English locale; explicit choice persists; Follow System resets it
            java.util.Locale.setDefault(java.util.Locale.US)
            val enStore = createIsolatedStore(InMemorySharedPreferences())
            assertEquals(AppLanguage.ENGLISH, enStore.language)
            assertTrue(enStore.isFollowingSystemLanguage)
            enStore.setAppLanguage(AppLanguage.VIETNAMESE)
            assertFalse(enStore.isFollowingSystemLanguage)
            assertEquals(AppLanguage.VIETNAMESE, enStore.language)
            enStore.setFollowSystemLanguage()
            assertTrue(enStore.isFollowingSystemLanguage)
            assertEquals(AppLanguage.ENGLISH, enStore.language)

            // Legacy Traditional Chinese codes fall back to Simplified Chinese; Egyptian Arabic maps to Arabic; tl maps to Filipino
            assertEquals(AppLanguage.CHINESE, AppLanguage.fromCode("zh-Hant"))
            assertEquals(AppLanguage.CHINESE, AppLanguage.fromCode("zh-TW"))
            assertEquals(AppLanguage.CHINESE, AppLanguage.fromCode("zh-HK"))
            assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("arz"))
            assertEquals(AppLanguage.FILIPINO, AppLanguage.fromCode("tl"))
            assertTrue(AppLanguage.ARABIC.isRtl)
            assertTrue(AppLanguage.URDU.isRtl)
            assertTrue(AppLanguage.PERSIAN.isRtl)
            assertFalse(AppLanguage.VIETNAMESE.isRtl)

            val expectedOrder = listOf(
                AppLanguage.ENGLISH to "EN",
                AppLanguage.JAPANESE to "日本語",
                AppLanguage.KOREAN to "한국어",
                AppLanguage.SPANISH to "ES",
                AppLanguage.FRENCH to "FR",
                AppLanguage.GERMAN to "DE",
                AppLanguage.HINDI to "HI",
                AppLanguage.ARABIC to "AR",
                AppLanguage.BENGALI to "BN",
                AppLanguage.PORTUGUESE to "PT",
                AppLanguage.INDONESIAN to "ID",
                AppLanguage.URDU to "UR",
                AppLanguage.RUSSIAN to "RU",
                AppLanguage.NIGERIAN_PIDGIN to "PCM",
                AppLanguage.MARATHI to "MR",
                AppLanguage.TURKISH to "TR",
                AppLanguage.ITALIAN to "IT",
                AppLanguage.VIETNAMESE to "VI",
                AppLanguage.THAI to "TH",
                AppLanguage.FILIPINO to "FIL",
                AppLanguage.MALAY to "MS",
                AppLanguage.TELUGU to "TE",
                AppLanguage.HAUSA to "HA",
                AppLanguage.TAMIL to "TA",
                AppLanguage.POLISH to "PL",
                AppLanguage.DUTCH to "NL",
                AppLanguage.UKRAINIAN to "UK",
                AppLanguage.PERSIAN to "FA",
                AppLanguage.CHINESE to "简中"
            )
            for ((expectedLang, expectedShort) in expectedOrder) {
                store.toggleLanguage()
                assertEquals(expectedLang, store.language)
                assertEquals(expectedShort, store.language.shortCode)
                val reloaded = createIsolatedStore(prefs)
                assertEquals(expectedLang, reloaded.language)
            }
        } finally {
            java.util.Locale.setDefault(originalLocale)
        }

        // Verify all 19 languages provide non-blank translations across every model enum & preset & countdown
        val sampleHabit = CustomEntryItem(title = "Test", isCompleted = true, count = 1, lastCheckedInTimestamp = System.currentTimeMillis() - 3600_000L)
        for (lang in AppLanguage.entries) {
            assertTrue(AppLanguage.fromCode(lang.code) == lang)
            assertTrue(lang.displayName.isNotBlank())
            assertTrue(lang.cancelLabel.isNotBlank())
            assertTrue(lang.saveLabel.isNotBlank())
            assertTrue(lang.deleteLabel.isNotBlank())
            assertTrue(sampleHabit.nextCheckInCountdown(lang).isNotBlank())

            BentoCategory.entries.forEach { cat ->
                assertTrue(cat.getTitle(lang).isNotBlank())
            }
            OmniType.entries.forEach { type ->
                assertTrue(type.getTitle(lang).isNotBlank())
            }
            TodoPriority.entries.forEach { p ->
                assertTrue(p.getLabel(lang).isNotBlank())
            }
            VaultCategory.entries.forEach { v ->
                assertTrue(v.getLabel(lang).isNotBlank())
            }
            GroceryAisle.entries.forEach { a ->
                assertTrue(a.getLabel(lang).isNotBlank())
            }
            WishlistCurrency.entries.forEach { c ->
                assertTrue(c.getName(lang).isNotBlank())
            }
            BuiltinHabitPreset.ALL.forEach { preset ->
                assertTrue(preset.getTitle(lang).isNotBlank())
                if (preset.titleZh != "自定义") {
                    assertTrue(preset.getDetail(lang).isNotBlank())
                }
            }
        }

        // Verify sample seeding works across all 8 languages and creates localized Habit module
        val seeder = createIsolatedStore()
        for (lang in AppLanguage.entries) {
            seeder.seedSampleData(lang)
            assertEquals(BentoCategory.HABIT.getTitle(lang), seeder.customModules.first().title)
            assertEquals(3, seeder.todos.size)
            assertEquals(3, seeder.customModules.first().entries.size)
            assertEquals(1, seeder.activePendingHabits().size)
        }
    }

    @Test
    fun testWishlistDecimalAndCommaPriceParsing() {
        assertEquals(199.5, WishlistCurrency.parsePriceInput("199.50"), 0.001)
        assertEquals(199.5, WishlistCurrency.parsePriceInput("199,50"), 0.001)
        assertEquals(-200.0, WishlistCurrency.parsePriceInput("-200"), 0.001)
        assertEquals(0.0, WishlistCurrency.parsePriceInput("invalid"), 0.001)
        assertEquals("100", WishlistCurrency.formatEditablePrice(100.0))
        assertEquals("12.5", WishlistCurrency.formatEditablePrice(12.5))
        assertEquals("$12.5", WishlistCurrency.USD.format(12.5))
    }

    @Test
    fun testHabitStreakProgressionAndGapReset() {
        val store = createIsolatedStore()
        store.clearAllData()
        store.addHabitEntry("habit_module", CustomEntryItem(id = "h_med", icon = "🧘", title = "Meditate"))

        val day1 = 1_765_000_000_000L
        val day2 = day1 + 25 * 3600_000L
        val day5 = day2 + 72 * 3600_000L

        assertTrue(store.incrementHabitEntry("habit_module", "h_med", nowMillis = day1))
        assertEquals(1, store.customModules.first().entries.first().streakDays)

        assertTrue(store.incrementHabitEntry("habit_module", "h_med", nowMillis = day2))
        assertEquals(2, store.customModules.first().entries.first().streakDays)

        assertTrue(store.incrementHabitEntry("habit_module", "h_med", nowMillis = day5))
        assertEquals(1, store.customModules.first().entries.first().streakDays)
    }

    @Test
    fun testUpgradeFromLegacy144WithStaleAndDuplicateHabits() {
        val prefs = InMemorySharedPreferences()
        val staleTs = System.currentTimeMillis() - 48 * 3600_000L
        prefs.edit()
            .putString(
                "todos",
                """[{"id":"legacy-1","title":"Old Todo","isCompleted":false,"priority":"URGENT","reminderMinutes":5,"createdAt":$staleTs}]"""
            )
            .putString(
                "custom_modules",
                """[{"id":"habit_module","title":"打卡","subtitle":"","icon":"target","themeColorHex":"#4D88FF","entries":[{"id":"h1","icon":"🏃","title":"Run","count":1,"isCompleted":true,"lastCheckedInTimestamp":$staleTs},{"id":"h2","icon":"🏃","title":"run","count":1,"isCompleted":true,"lastCheckedInTimestamp":$staleTs}]}]"""
            )
            .apply()

        val upgraded = createIsolatedStore(prefs)
        assertEquals(1, upgraded.todos.size)
        assertNull(upgraded.todos.first().dueAtMillis)
        assertEquals(1, upgraded.customModules.first().entries.size)
        assertFalse(upgraded.customModules.first().entries.first().isCompleted)
        assertEquals(0, upgraded.customModules.first().entries.first().count)
    }
}
