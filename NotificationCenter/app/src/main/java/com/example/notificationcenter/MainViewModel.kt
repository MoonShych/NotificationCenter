package com.example.notificationcenter

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notificationcenter.data.repository.AppSettings
import com.example.notificationcenter.notification.Reminder
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as App
    val engine = app.notificationEngine

    val reminders = app.repository.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val history = app.repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val settings = app.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val messages = MutableSharedFlow<String>(extraBufferCapacity = 4)

    fun refresh() = viewModelScope.launch { engine.rescheduleAll() }

    fun save(reminder: Reminder, onSaved: () -> Unit) = viewModelScope.launch {
        if (engine.save(reminder)) {
            onSaved()
            messages.emit(
                if (engine.canNotify()) "บันทึกแล้ว"
                else "บันทึกแล้ว แต่ยังไม่อนุญาตการแจ้งเตือน"
            )
        } else messages.emit("เวลาที่เลือกผ่านไปแล้ว")
    }

    fun delete(id: Long) = viewModelScope.launch { engine.delete(id) }

    fun setEnabled(id: Long, on: Boolean) = viewModelScope.launch {
        if (!engine.setEnabled(id, on)) messages.emit("เวลาผ่านไปแล้ว กรุณาแก้ไขวันและเวลา")
    }

    fun snooze(id: Long, minutes: Int) = viewModelScope.launch {
        engine.snooze(id, minutes, fromNotification = false)
        messages.emit("เลื่อนออกไป $minutes นาที")
    }

    fun test() = viewModelScope.launch {
        val shown = engine.showNow("ทดลองแจ้งเตือน", "ระบบแจ้งเตือนทำงานแล้ว")
        messages.emit(if (shown) "ส่งการแจ้งเตือนแล้ว" else "ถูกบล็อก: กรุณาอนุญาตการแจ้งเตือนในหน้าตั้งค่า")
    }

    fun saveSettings(value: AppSettings) = viewModelScope.launch { app.settingsRepository.save(value) }
    fun clearHistory() = viewModelScope.launch { app.repository.clearHistory() }
}
