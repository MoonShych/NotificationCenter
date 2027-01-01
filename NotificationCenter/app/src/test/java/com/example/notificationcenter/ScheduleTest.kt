package com.example.notificationcenter

import com.example.notificationcenter.notification.Reminder
import com.example.notificationcenter.notification.RepeatType
import com.example.notificationcenter.notification.Schedule
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleTest {
    private val zone = ZoneId.of("Asia/Bangkok")
    private fun ms(d: Int, h: Int, m: Int = 0) =
        LocalDateTime.of(2027, 1, d, h, m).atZone(zone).toInstant().toEpochMilli()
    // 4 ม.ค. 2027 เป็นวันจันทร์
    private fun r(repeat: RepeatType, mask: Int = 0, day: Int = 4) = Reminder(
        title = "t", hour = 9, minute = 0, repeat = repeat, daysMask = mask,
        startDay = LocalDateTime.of(2027, 1, day, 0, 0).toLocalDate().toEpochDay(),
    )
    private fun next(r: Reminder, after: Long) = Schedule.next(r, after, zone)

    @Test fun onceFuture() = assertEquals(ms(4, 9), next(r(RepeatType.ONCE), ms(4, 8)))
    @Test fun oncePast() = assertEquals(0L, next(r(RepeatType.ONCE), ms(4, 9)))
    @Test fun dailyRollsOver() = assertEquals(ms(5, 9), next(r(RepeatType.DAILY), ms(4, 9)))
    @Test fun dailyWaitsForStart() = assertEquals(ms(10, 9), next(r(RepeatType.DAILY, day = 10), ms(4, 8)))
    @Test fun weeklyPicksWednesday() = assertEquals(ms(6, 9), next(r(RepeatType.WEEKLY, 0b0000100), ms(4, 8)))
    @Test fun weeklySameDayNextWeek() = assertEquals(ms(11, 9), next(r(RepeatType.WEEKLY, 0b0000001), ms(4, 9)))
    @Test fun weeklyNoDays() = assertEquals(0L, next(r(RepeatType.WEEKLY), ms(4, 8)))
}
