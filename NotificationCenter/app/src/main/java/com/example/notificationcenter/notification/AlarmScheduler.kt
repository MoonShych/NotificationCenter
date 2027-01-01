package com.example.notificationcenter.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

class AlarmScheduler(private val context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    fun schedule(id: Long, at: Long) {
        val pi = pendingIntent(id, at)
        if (canScheduleExact()) {
            try {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
                return
            } catch (_: SecurityException) {
                // สิทธิ์ถูกถอนระหว่างทาง: ใช้แบบไม่ตรงเป๊ะแทน
            }
        }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }

    fun cancel(id: Long) = alarms.cancel(pendingIntent(id, 0))

    // data URI ทำให้แต่ละรายการมี PendingIntent ของตัวเอง (extras ไม่ถูกนับตอนเทียบ)
    private fun pendingIntent(id: Long, at: Long): PendingIntent {
        val intent = Intent(context, NotificationReceiver::class.java)
            .setAction(NotificationReceiver.ACTION_FIRE)
            .setData(Uri.parse("reminder://$id"))
            .putExtra(NotificationReceiver.EXTRA_ID, id)
            .putExtra(NotificationReceiver.EXTRA_AT, at)
        return PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
