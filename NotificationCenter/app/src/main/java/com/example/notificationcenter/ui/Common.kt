package com.example.notificationcenter.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.notificationcenter.notification.NotificationEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("d MMM yyyy HH:mm น.", Locale("th", "TH")).format(Date(millis))

fun openAppNotificationSettings(context: Context) = context.startActivity(
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
)

/** การ์ดเตือนเรื่องสิทธิ์ แสดงเฉพาะสิทธิ์ที่ยังขาด */
@Composable
fun PermissionCards(engine: NotificationEngine) {
    val context = LocalContext.current
    var notify by remember { mutableStateOf(engine.canNotify()) }
    var exact by remember { mutableStateOf(engine.canScheduleExact()) }
    fun check() { notify = engine.canNotify(); exact = engine.canScheduleExact() }
    LifecycleResumeEffect(Unit) { check(); onPauseOrDispose { } }

    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        check()
        // ถ้าถูกปฏิเสธถาวร ระบบจะไม่ถามอีก จึงพาไปหน้าตั้งค่า
        val activity = context as? Activity
        if (!granted && Build.VERSION.SDK_INT >= 33 && activity != null &&
            !activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
        ) openAppNotificationSettings(context)
    }

    @Composable
    fun warning(text: String, action: () -> Unit) = Card(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text)
            TextButton(onClick = action) { Text("อนุญาต") }
        }
    }

    if (!notify) warning("ยังไม่ได้อนุญาตการแจ้งเตือน คุณจะไม่เห็นการแจ้งเตือนใด ๆ") {
        if (Build.VERSION.SDK_INT >= 33) request.launch(Manifest.permission.POST_NOTIFICATIONS)
        else openAppNotificationSettings(context)
    }
    if (!exact) warning("ยังไม่ได้อนุญาตการตั้งปลุกแบบตรงเวลา การแจ้งเตือนอาจล่าช้า") {
        if (Build.VERSION.SDK_INT >= 31) context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
        )
    }
}

/** เลือกเสียงจากตัวเลือกเสียงของเครื่องจริง null = ค่าเริ่มต้น, "" = เงียบ */
@Composable
fun SoundButton(value: String?, defaultLabel: String, onChange: (String?) -> Unit) {
    val context = LocalContext.current
    val systemDefault = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri = it.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            onChange(uri?.toString() ?: "")
        }
    }
    val label = when (value) {
        null -> defaultLabel
        "" -> "เงียบ"
        else -> RingtoneManager.getRingtone(context, Uri.parse(value))?.getTitle(context) ?: "เสียงที่เลือก"
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
            picker.launch(
                Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                    .putExtra(
                        RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                        if (value.isNullOrEmpty()) systemDefault else Uri.parse(value),
                    )
            )
        }) { Text("เสียง: $label") }
        if (value != null) TextButton(onClick = { onChange(null) }) { Text("ใช้ค่าเริ่มต้น") }
    }
}
