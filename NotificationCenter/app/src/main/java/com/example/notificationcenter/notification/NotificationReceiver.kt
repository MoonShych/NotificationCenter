package com.example.notificationcenter.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

internal fun BroadcastReceiver.runEngine(context: Context, block: suspend (NotificationEngine) -> Unit) {
    val engine = (context.applicationContext as NotificationEngineHost).notificationEngine
    val pending = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            block(engine)
        } catch (e: Exception) {
            Log.e("NotificationEngine", "receiver failed", e)
        } finally {
            pending.finish()
        }
    }
}

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, 0)
        if (id <= 0) return
        when (intent.action) {
            ACTION_FIRE -> runEngine(context) { it.fire(id, intent.getLongExtra(EXTRA_AT, 0)) }
            ACTION_SNOOZE -> runEngine(context) { it.snooze(id, 10, fromNotification = true) }
        }
    }

    companion object {
        const val ACTION_FIRE = "notification.FIRE"
        const val ACTION_SNOOZE = "notification.SNOOZE"
        const val EXTRA_ID = "id"
        const val EXTRA_AT = "at"
    }
}
