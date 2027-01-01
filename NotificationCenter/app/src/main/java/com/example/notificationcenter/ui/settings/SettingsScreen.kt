package com.example.notificationcenter.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notificationcenter.MainViewModel
import com.example.notificationcenter.data.repository.DarkMode
import com.example.notificationcenter.ui.PermissionCards
import com.example.notificationcenter.ui.SoundButton
import com.example.notificationcenter.ui.openAppNotificationSettings

@Composable
fun SettingsScreen(vm: MainViewModel, modifier: Modifier) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val engine = settings.engine
    val context = LocalContext.current

    @Composable
    fun toggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) =
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f))
            Switch(value, onChange)
        }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("ตั้งค่า", style = MaterialTheme.typography.headlineMedium)
        toggle("เสียง", engine.soundEnabled) { vm.saveSettings(settings.copy(engine = engine.copy(soundEnabled = it))) }
        SoundButton(engine.defaultSound, "ของเครื่อง") {
            vm.saveSettings(settings.copy(engine = engine.copy(defaultSound = it)))
        }
        toggle("การสั่น", engine.vibrate) { vm.saveSettings(settings.copy(engine = engine.copy(vibrate = it))) }
        Text("Dark Mode")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(DarkMode.SYSTEM to "ตามระบบ", DarkMode.LIGHT to "สว่าง", DarkMode.DARK to "มืด").forEach { (mode, label) ->
                FilterChip(settings.darkMode == mode, { vm.saveSettings(settings.copy(darkMode = mode)) }, { Text(label) })
            }
        }
        HorizontalDivider()
        Text("สิทธิ์การแจ้งเตือน")
        PermissionCards(vm.engine)
        OutlinedButton(onClick = { openAppNotificationSettings(context) }) { Text("จัดการการแจ้งเตือนของแอป") }
        OutlinedButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }) { Text("ตั้งค่าการประหยัดแบตเตอรี่") }
        Text(
            "หากกด Force Stop หรือระบบจำกัดการทำงานของแอป การแจ้งเตือนอาจไม่ทำงานจนกว่าจะเปิดแอปอีกครั้ง",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
