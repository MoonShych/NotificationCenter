package com.example.notificationcenter.notification

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** คำนวณเวลาล้วน ๆ (ไม่พึ่ง Android) จึงเขียน unit test ได้ */
object Schedule {
    fun next(r: Reminder, after: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val time = LocalTime.of(r.hour, r.minute)
        fun at(day: LocalDate) = day.atTime(time).atZone(zone).toInstant().toEpochMilli()
        val start = LocalDate.ofEpochDay(r.startDay)
        if (r.repeat == RepeatType.ONCE) return at(start).takeIf { it > after } ?: 0
        val today = Instant.ofEpochMilli(after).atZone(zone).toLocalDate()
        var day = maxOf(start, today)
        repeat(8) {
            val dayMatches = r.repeat == RepeatType.DAILY ||
                r.daysMask and (1 shl (day.dayOfWeek.value - 1)) != 0
            if (dayMatches && at(day) > after) return at(day)
            day = day.plusDays(1)
        }
        return 0
    }
}
