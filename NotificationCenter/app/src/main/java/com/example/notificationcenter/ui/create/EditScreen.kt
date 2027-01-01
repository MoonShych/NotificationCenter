package com.example.notificationcenter.ui.create

import android.text.format.DateFormat
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.notificationcenter.notification.Reminder
import com.example.notificationcenter.notification.RepeatType
import com.example.notificationcenter.ui.SoundButton
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(existing: Reminder?, modifier: Modifier, onBack: () -> Unit, onSave: (Reminder) -> Unit) {
    val initial = remember { LocalDateTime.now().plusMinutes(2) }
    var title by rememberSaveable { mutableStateOf(existing?.title ?: "") }
    var message by rememberSaveable { mutableStateOf(existing?.message ?: "") }
    var day by rememberSaveable { mutableLongStateOf(existing?.startDay ?: initial.toLocalDate().toEpochDay()) }
    var hour by rememberSaveable { mutableIntStateOf(existing?.hour ?: initial.hour) }
    var minute by rememberSaveable { mutableIntStateOf(existing?.minute ?: initial.minute) }
    var repeat by rememberSaveable { mutableStateOf(existing?.repeat ?: RepeatType.ONCE) }
    var mask by rememberSaveable { mutableIntStateOf(existing?.daysMask ?: 0) }
    var sound by rememberSaveable { mutableStateOf(existing?.sound) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ กลับ") }
        Text(if (existing == null) "สร้างการแจ้งเตือน" else "แก้ไขการแจ้งเตือน", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("ชื่อ") }, singleLine = true)
        OutlinedTextField(message, { message = it }, Modifier.fillMaxWidth(), label = { Text("รายละเอียด") }, minLines = 3)

        val dateText = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("th")))
        OutlinedButton(onClick = { pickDate = true }, Modifier.fillMaxWidth()) {
            Text((if (repeat == RepeatType.ONCE) "วันที่: " else "เริ่มวันที่: ") + dateText)
        }
        OutlinedButton(onClick = { pickTime = true }, Modifier.fillMaxWidth()) {
            Text("เวลา: %02d:%02d น.".format(hour, minute))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(RepeatType.ONCE to "ครั้งเดียว", RepeatType.DAILY to "ทุกวัน", RepeatType.WEEKLY to "ทุกสัปดาห์")
                .forEach { (type, label) -> FilterChip(repeat == type, { repeat = type }, { Text(label) }) }
        }
        if (repeat == RepeatType.WEEKLY) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("จ", "อ", "พ", "พฤ", "ศ", "ส", "อา").forEachIndexed { i, label ->
                    FilterChip(mask and (1 shl i) != 0, { mask = mask xor (1 shl i) }, { Text(label) })
                }
            }
        }
        SoundButton(sound, "ตามการตั้งค่า") { sound = it }
        Button(
            onClick = {
                onSave(Reminder(
                    id = existing?.id ?: 0, title = title.trim(), message = message.trim(),
                    hour = hour, minute = minute, startDay = day, repeat = repeat,
                    daysMask = mask, sound = sound,
                ))
            },
            enabled = title.isNotBlank() && (repeat != RepeatType.WEEKLY || mask != 0),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("บันทึก") }
    }

    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = day * 86_400_000L)
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { day = it / 86_400_000L }
                    pickDate = false
                }) { Text("ตกลง") }
            },
        ) { DatePicker(state) }
    }
    if (pickTime) {
        val state = rememberTimePickerState(hour, minute, DateFormat.is24HourFormat(LocalContext.current))
        AlertDialog(
            onDismissRequest = { pickTime = false },
            text = { TimeInput(state) },
            confirmButton = {
                TextButton(onClick = { hour = state.hour; minute = state.minute; pickTime = false }) { Text("ตกลง") }
            },
        )
    }
}
