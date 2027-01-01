package com.example.notificationcenter.notification

import android.content.Context
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** จุดเรียกใช้เดียวของระบบแจ้งเตือน ต้องมี instance เดียวต่อแอป */
class NotificationEngine(context: Context, private val store: ReminderStore) {
    private val helper = NotificationHelper(context.applicationContext)
    private val scheduler = AlarmScheduler(context.applicationContext)
    private val lock = Mutex() // กันสองงานแก้ข้อมูลพร้อมกันจนแจ้งซ้ำ

    fun canNotify() = helper.canNotify()
    fun canScheduleExact() = scheduler.canScheduleExact()

    /** สร้างหรือแก้ไข คืนค่า false ถ้าเวลาที่เลือกผ่านไปแล้ว */
    suspend fun save(reminder: Reminder): Boolean = lock.withLock {
        val next = Schedule.next(reminder, System.currentTimeMillis())
        if (next == 0L) return@withLock false
        commit(reminder.copy(enabled = true, nextAt = next, snoozeAt = 0))
        true
    }

    suspend fun delete(id: Long) = lock.withLock {
        scheduler.cancel(id)
        helper.dismiss(id)
        store.remove(id)
    }

    suspend fun setEnabled(id: Long, enabled: Boolean): Boolean = lock.withLock {
        val r = store.get(id) ?: return@withLock false
        val next = if (enabled) Schedule.next(r, System.currentTimeMillis()) else 0L
        if (enabled && next == 0L) return@withLock false
        if (!enabled) helper.dismiss(id)
        commit(r.copy(enabled = enabled, nextAt = next, snoozeAt = 0))
        true
    }

    /** fromNotification = true: นับจากตอนนี้, false: เลื่อนรอบที่กำลังรออยู่ */
    suspend fun snooze(id: Long, minutes: Int, fromNotification: Boolean) = lock.withLock {
        val r = store.get(id) ?: return@withLock
        val now = System.currentTimeMillis()
        val delay = minutes * 60_000L
        val updated = if (fromNotification || r.dueAt == 0L) {
            r.copy(enabled = true, snoozeAt = now + delay)
        } else {
            val base = r.dueAt
            val next = if (r.nextAt == base) following(r, base) else r.nextAt
            r.copy(enabled = true, nextAt = next, snoozeAt = maxOf(base, now) + delay)
        }
        helper.dismiss(id)
        commit(updated)
    }

    /** แจ้งเตือนทันที (ปุ่มทดลอง) */
    suspend fun showNow(title: String, message: String): Boolean = lock.withLock {
        val r = Reminder(title = title, message = message, hour = 0, minute = 0, startDay = 0)
        val shown = helper.show(r, store.settings())
        record(r, shown, "ทดลอง")
        shown
    }

    /** เรียกเมื่อ Alarm ดัง ถ้า scheduledAt ไม่ตรงกับข้อมูลล่าสุด แปลว่าเก่าหรือซ้ำ จะไม่ทำอะไร */
    suspend fun fire(id: Long, scheduledAt: Long) = lock.withLock {
        val r = store.get(id) ?: return@withLock
        if (r.enabled && r.dueAt == scheduledAt) deliver(r, "แจ้งเตือน")
    }

    /**
     * ตั้ง Alarm ใหม่ทั้งหมด (หลังรีบูต อัปเดตแอป หรือเปิดแอป)
     * @param timeChanged คำนวณเวลาใหม่เมื่อเปลี่ยนนาฬิกาหรือเขตเวลา
     */
    suspend fun rescheduleAll(timeChanged: Boolean = false) = lock.withLock {
        val now = System.currentTimeMillis()
        for (r in store.getAll().filter { it.enabled }) {
            when {
                r.dueAt in 1..now -> deliver(r, "ย้อนหลัง") // พลาดตอนเครื่องปิด แจ้งหนึ่งครั้ง
                timeChanged && r.snoozeAt == 0L && r.repeat != RepeatType.ONCE -> commit(r.copy(nextAt = Schedule.next(r, now)))
                else -> scheduler.schedule(r.id, r.dueAt)
            }
        }
    }

    // บันทึกรอบถัดไปก่อนแสดง เพื่อไม่ให้รอบเดิมถูกแจ้งซ้ำ
    private suspend fun deliver(r: Reminder, kind: String) {
        val now = System.currentTimeMillis()
        val next = if (r.nextAt in 1..now) following(r, now) else r.nextAt
        val snooze = if (r.snoozeAt in 1..now) 0L else r.snoozeAt
        commit(r.copy(nextAt = next, snoozeAt = snooze, enabled = next > 0 || snooze > 0))
        record(r, helper.show(r, store.settings()), kind)
    }

    // รายการครั้งเดียวไม่มีรอบต่อไป
    private fun following(r: Reminder, after: Long) =
        if (r.repeat == RepeatType.ONCE) 0L else Schedule.next(r, after)

    private suspend fun record(r: Reminder, shown: Boolean, kind: String) {
        val status = if (shown) kind else "$kind (ถูกบล็อก ไม่ได้แสดง)"
        store.addHistory(r.id, r.title, r.message, System.currentTimeMillis(), status)
    }

    private suspend fun commit(r: Reminder) {
        val id = store.put(r)
        if (r.enabled && r.dueAt > 0) scheduler.schedule(id, r.dueAt) else scheduler.cancel(id)
    }
}
