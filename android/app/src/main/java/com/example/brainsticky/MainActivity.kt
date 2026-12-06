package com.example.brainsticky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.theme.BrainStickyTheme
import com.example.brainsticky.ui.*
import com.example.brainsticky.ui.drops.DropsScreen
import com.example.brainsticky.ui.grocery.GroceryScreen
import com.example.brainsticky.ui.habits.HabitsScreen
import com.example.brainsticky.ui.settings.SettingsScreen
import com.example.brainsticky.ui.todo.TodoScreen
import com.example.brainsticky.ui.vault.VaultScreen
import com.example.brainsticky.ui.wishlist.WishlistScreen

import androidx.compose.runtime.saveable.rememberSaveable
import android.content.Intent
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest

class MainActivity : ComponentActivity() {
    private var pendingRoute by mutableStateOf<ScreenRoute?>(null)

    private fun parseRouteFromIntent(intent: Intent?): ScreenRoute? {
        return when (intent?.getStringExtra("route")) {
            "todo" -> ScreenRoute.TODO
            "grocery" -> ScreenRoute.GROCERY
            "drops" -> ScreenRoute.DROPS
            "vault" -> ScreenRoute.VAULT
            "wishlist" -> ScreenRoute.WISHLIST
            "habits" -> ScreenRoute.HABITS
            else -> null
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseRouteFromIntent(intent)?.let { pendingRoute = it }
    }

    override fun onResume() {
        super.onResume()
        DataStore.getInstance(this).refreshHabitCycleStates()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingRoute = parseRouteFromIntent(intent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val dataStore = DataStore.getInstance(this)
        dataStore.refreshHabitCycleStates()

        setContent {
            BrainStickyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentRoute by rememberSaveable { mutableStateOf(pendingRoute ?: ScreenRoute.DASHBOARD) }

                    LaunchedEffect(pendingRoute) {
                        pendingRoute?.let {
                            currentRoute = it
                            pendingRoute = null
                        }
                    }

                    val navigateToHome = {
                        dataStore.searchText = ""
                        currentRoute = ScreenRoute.DASHBOARD
                    }

                    // Hardware/Gesture Back Handler
                    BackHandler(enabled = currentRoute != ScreenRoute.DASHBOARD) {
                        navigateToHome()
                    }

                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "ScreenTransition"
                    ) { route ->
                        when (route) {
                            ScreenRoute.DASHBOARD -> BentoDashboardScreen(
                                dataStore = dataStore,
                                onNavigate = { currentRoute = it }
                            )
                            ScreenRoute.TODO -> TodoScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                            ScreenRoute.DROPS -> DropsScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                            ScreenRoute.VAULT -> VaultScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                            ScreenRoute.GROCERY -> GroceryScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                            ScreenRoute.WISHLIST -> WishlistScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                            ScreenRoute.HABITS -> HabitsScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                            ScreenRoute.SETTINGS -> SettingsScreen(
                                dataStore = dataStore,
                                onBack = navigateToHome
                            )
                        }
                    }
                }
            }
        }
    }
}
