package com.example.notificationcenter.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notificationcenter.MainViewModel
import com.example.notificationcenter.notification.Reminder
import com.example.notificationcenter.notification.RepeatType
import com.example.notificationcenter.ui.PermissionCards
import com.example.notificationcenter.ui.formatDateTime

@Composable
fun HomeScreen(vm: MainViewModel, reminders: List<Reminder>, modifier: Modifier, onEdit: (Long) -> Unit) {
    var deleting by remember { mutableStateOf<Reminder?>(null) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("การแจ้งเตือน", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            PermissionCards(vm.engine)
            Button(onClick = { onEdit(0) }, Modifier.fillMaxWidth()) { Text("+ สร้างการแจ้งเตือน") }
            OutlinedButton(onClick = { vm.test() }, Modifier.fillMaxWidth()) { Text("ทดลองแจ้งเตือนทันที") }
        }
        if (reminders.isEmpty()) item { Text("ยังไม่มีรายการ") }
        items(reminders, key = { it.id }) { r ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("%02d:%02d".format(r.hour, r.minute), style = MaterialTheme.typography.headlineSmall)
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = r.enabled, onCheckedChange = { vm.setEnabled(r.id, it) })
                    }
                    if (r.message.isNotBlank()) Text(r.message, maxLines = 2)
                    val repeat = when (r.repeat) {
                        RepeatType.ONCE -> "ครั้งเดียว"
                        RepeatType.DAILY -> "ทุกวัน"
                        RepeatType.WEEKLY -> "ทุกสัปดาห์: " + listOf("จ", "อ", "พ", "พฤ", "ศ", "ส", "อา")
                            .filterIndexed { i, _ -> r.daysMask and (1 shl i) != 0 }.joinToString(" ")
                    }
                    Text(repeat, style = MaterialTheme.typography.bodySmall)
                    Text(
                        if (r.enabled && r.dueAt > 0) "ครั้งถัดไป: ${formatDateTime(r.dueAt)}" else "ปิดอยู่",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
                    )
                    Row {
                        TextButton(onClick = { onEdit(r.id) }) { Text("แก้ไข") }
                        var menu by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { menu = true }, enabled = r.enabled) { Text("เลื่อนเวลา") }
                            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                                listOf(5, 10, 30, 60).forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text("$m นาที") },
                                        onClick = { menu = false; vm.snooze(r.id, m) },
                                    )
                                }
                            }
                        }
                        TextButton(onClick = { deleting = r }) { Text("ลบ", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }
    deleting?.let { r ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("ลบ “${r.title}” ?") },
            confirmButton = { TextButton(onClick = { vm.delete(r.id); deleting = null }) { Text("ลบ") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("ยกเลิก") } },
        )
    }
}
