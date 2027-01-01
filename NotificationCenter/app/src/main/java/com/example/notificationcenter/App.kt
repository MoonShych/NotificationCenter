package com.example.notificationcenter

import android.app.Application
import com.example.notificationcenter.data.database.AppDatabase
import com.example.notificationcenter.data.repository.ReminderRepository
import com.example.notificationcenter.data.repository.SettingsRepository
import com.example.notificationcenter.notification.NotificationEngine
import com.example.notificationcenter.notification.NotificationEngineHost

class App : Application(), NotificationEngineHost {
    val settingsRepository by lazy { SettingsRepository(this) }
    val repository by lazy { ReminderRepository(AppDatabase.create(this), settingsRepository) }
    override val notificationEngine by lazy { NotificationEngine(this, repository) }
}
