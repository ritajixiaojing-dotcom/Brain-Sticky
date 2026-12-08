package com.example.brainsticky.theme

import androidx.compose.runtime.Composable

@Suppress("UNUSED_PARAMETER")
@Composable
fun BrainStickyTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    BrainStickyTheme(darkTheme = false, content = content)
}
