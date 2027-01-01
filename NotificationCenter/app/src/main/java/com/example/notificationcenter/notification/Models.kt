package com.example.notificationcenter.notification

// ไฟล์นี้คือ "สัญญา" ของ Engine: ไม่รู้จัก UI, Room หรือ DataStore

enum class RepeatType { ONCE, DAILY, WEEKLY }

/** sound: null = ใช้เสียงจากหน้าตั้งค่า, "" = เงียบ, อื่น ๆ = URI ของเสียง */
data class Reminder(
    val id: Long = 0,
    val title: String,
    val message: String = "",
    val hour: Int,
    val minute: Int,
    val startDay: Long,          // LocalDate.toEpochDay()
    val repeat: RepeatType = RepeatType.ONCE,
    val daysMask: Int = 0,       // bit 0 = จันทร์ ... bit 6 = อาทิตย์
    val sound: String? = null,
    val enabled: Boolean = true,
    val nextAt: Long = 0,        // รอบถัดไปตามตาราง (0 = ไม่มี)
    val snoozeAt: Long = 0,      // รอบที่ถูกเลื่อน (0 = ไม่มี)
) {
    /** เวลาที่ Alarm ต้องดังจริง */
    val dueAt: Long get() = listOf(nextAt, snoozeAt).filter { it > 0 }.minOrNull() ?: 0
}

data class EngineSettings(
    val soundEnabled: Boolean = true,
    val vibrate: Boolean = true,
    val defaultSound: String? = null, // null = เสียงแจ้งเตือนของเครื่อง
)

/** โปรเจกต์ที่นำ Engine ไปใช้ต้อง implement interface นี้ */
interface ReminderStore {
    suspend fun get(id: Long): Reminder?
    suspend fun getAll(): List<Reminder>
    suspend fun put(reminder: Reminder): Long
    suspend fun remove(id: Long)
    suspend fun addHistory(reminderId: Long, title: String, message: String, shownAt: Long, status: String)
    suspend fun settings(): EngineSettings
}

/** ให้คลาส Application implement */
interface NotificationEngineHost {
    val notificationEngine: NotificationEngine
}
