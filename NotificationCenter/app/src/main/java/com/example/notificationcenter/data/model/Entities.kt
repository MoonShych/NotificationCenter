package com.example.notificationcenter.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val title: String,
    val message: String,
    val hour: Int,
    val minute: Int,
    val startDay: Long,
    val repeat: String,
    val daysMask: Int,
    val sound: String?,
    val enabled: Boolean,
    val nextAt: Long,
    val snoozeAt: Long,
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reminderId: Long,
    val title: String,
    val message: String,
    val shownAt: Long,
    val status: String,
)
