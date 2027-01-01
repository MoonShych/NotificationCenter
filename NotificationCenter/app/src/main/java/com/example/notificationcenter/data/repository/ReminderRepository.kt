package com.example.notificationcenter.data.repository

import com.example.notificationcenter.data.database.AppDatabase
import com.example.notificationcenter.data.model.HistoryEntity
import com.example.notificationcenter.data.model.ReminderEntity
import com.example.notificationcenter.notification.Reminder
import com.example.notificationcenter.notification.ReminderStore
import com.example.notificationcenter.notification.RepeatType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ReminderRepository(
    private val db: AppDatabase,
    private val settingsRepo: SettingsRepository,
) : ReminderStore {
    val reminders = db.reminders().observe().map { list -> list.map { it.toModel() } }
    val history = db.history().observe()

    override suspend fun get(id: Long) = db.reminders().get(id)?.toModel()
    override suspend fun getAll() = db.reminders().getAll().map { it.toModel() }
    override suspend fun put(reminder: Reminder): Long = db.reminders().put(reminder.toEntity())
    override suspend fun remove(id: Long) = db.reminders().delete(id)
    override suspend fun settings() = settingsRepo.settings.first().engine

    override suspend fun addHistory(reminderId: Long, title: String, message: String, shownAt: Long, status: String) =
        db.history().add(HistoryEntity(0, reminderId, title, message, shownAt, status))

    suspend fun clearHistory() = db.history().clear()

    private fun ReminderEntity.toModel() = Reminder(
        id, title, message, hour, minute, startDay, RepeatType.valueOf(repeat),
        daysMask, sound, enabled, nextAt, snoozeAt,
    )

    private fun Reminder.toEntity() = ReminderEntity(
        id, title, message, hour, minute, startDay, repeat.name,
        daysMask, sound, enabled, nextAt, snoozeAt,
    )
}
