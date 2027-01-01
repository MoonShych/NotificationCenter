package com.example.notificationcenter.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.notificationcenter.R

class NotificationHelper(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    fun canNotify(): Boolean {
        val granted = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        return granted && manager.areNotificationsEnabled()
    }

    // Android 8+ ผูกเสียง/การสั่นไว้กับ Channel และแก้ภายหลังไม่ได้ จึงสร้าง Channel แยกตามค่า
    private fun channel(sound: Uri?, vibrate: Boolean): NotificationChannel {
        val id = "reminder_${sound?.toString()?.hashCode() ?: "silent"}_$vibrate"
        val soundName = if (sound == null) "เงียบ" else
            RingtoneManager.getRingtone(context, sound)?.getTitle(context) ?: "เสียง"
        val name = "เตือน: $soundName" + if (vibrate) " + สั่น" else ""
        manager.createNotificationChannel(
            NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(sound, AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION).build())
                enableVibration(vibrate)
                if (vibrate) vibrationPattern = longArrayOf(0, 300, 200, 300)
            }
        )
        return manager.getNotificationChannel(id)
    }

    /** คืนค่า false ถ้าระบบบล็อกการแจ้งเตือน */
    @SuppressLint("MissingPermission")
    fun show(reminder: Reminder, settings: EngineSettings): Boolean {
        if (!canNotify()) return false
        val chosen = reminder.sound ?: settings.defaultSound
        val sound = when {
            !settings.soundEnabled || chosen == "" -> null
            chosen == null -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            else -> Uri.parse(chosen)
        }
        val channel = channel(sound, settings.vibrate)
        if (channel.importance == NotificationManager.IMPORTANCE_NONE) return false

        val builder = NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(reminder.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)

        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            builder.setContentIntent(
                PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
            )
        }
        if (reminder.id > 0) {
            val snooze = Intent(context, NotificationReceiver::class.java)
                .setAction(NotificationReceiver.ACTION_SNOOZE)
                .setData(Uri.parse("reminder://${reminder.id}"))
                .putExtra(NotificationReceiver.EXTRA_ID, reminder.id)
            builder.addAction(0, "เลื่อน 10 นาที", PendingIntent.getBroadcast(
                context, 0, snooze,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ))
        }
        manager.notify(reminder.id.toInt(), builder.build())
        return true
    }

    fun dismiss(id: Long) = manager.cancel(id.toInt())
}
