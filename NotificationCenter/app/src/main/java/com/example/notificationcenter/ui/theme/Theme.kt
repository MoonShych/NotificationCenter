package com.example.notificationcenter.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF2563EB), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF0B2A6B),
    secondaryContainer = Color(0xFFE8EEFB),
    background = Color.White, surface = Color.White,
    surfaceContainer = Color(0xFFF7F8FA), surfaceContainerHigh = Color(0xFFF2F4F7),
    surfaceContainerHighest = Color(0xFFEEF0F4),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF93B4FF), onPrimary = Color(0xFF07214F),
    background = Color(0xFF101114), surface = Color(0xFF101114),
)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light) {
        Surface(content = content)
    }
