package com.example.notificationcenter

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notificationcenter.data.repository.DarkMode
import com.example.notificationcenter.ui.create.EditScreen
import com.example.notificationcenter.ui.history.HistoryScreen
import com.example.notificationcenter.ui.home.HomeScreen
import com.example.notificationcenter.ui.settings.SettingsScreen
import com.example.notificationcenter.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val dark = when (settings.darkMode) {
                DarkMode.SYSTEM -> isSystemInDarkTheme()
                DarkMode.LIGHT -> false
                DarkMode.DARK -> true
            }
            LaunchedEffect(dark) {
                val bar = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(bar, bar)
            }
            AppTheme(dark) { Root() }
        }
    }

    @Composable
    private fun Root() {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var editing by rememberSaveable { mutableStateOf<Long?>(null) } // 0 = สร้างใหม่
        val reminders by vm.reminders.collectAsStateWithLifecycle()
        val snackbar = remember { SnackbarHostState() }

        LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }
        // ตั้ง Alarm ใหม่ทุกครั้งที่กลับเข้าแอป (กู้คืนหลังถูก Force Stop)
        LifecycleResumeEffect(Unit) {
            vm.refresh()
            onPauseOrDispose { }
        }
        BackHandler(editing != null || tab != 0) {
            if (editing != null) editing = null else tab = 0
        }

        val tabs = listOf(
            "หน้าหลัก" to Icons.Default.Home,
            "ประวัติ" to Icons.Default.DateRange,
            "ตั้งค่า" to Icons.Default.Settings,
        )
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (editing == null) NavigationBar {
                    tabs.forEachIndexed { i, (label, icon) ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Icon(icon, null) }, label = { Text(label) },
                        )
                    }
                }
            },
        ) { padding ->
            val modifier = Modifier.padding(padding)
            val id = editing
            when {
                id != null -> {
                    val existing = reminders.find { it.id == id }
                    // รอข้อมูลจากฐานข้อมูลก่อนเปิดฟอร์มแก้ไข
                    if (id == 0L || existing != null) {
                        EditScreen(existing, modifier, onBack = { editing = null }) {
                            vm.save(it) { editing = null }
                        }
                    }
                }
                tab == 0 -> HomeScreen(vm, reminders, modifier) { editing = it }
                tab == 1 -> HistoryScreen(vm, modifier)
                else -> SettingsScreen(vm, modifier)
            }
        }
    }
}
