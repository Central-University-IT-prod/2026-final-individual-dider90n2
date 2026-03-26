package com.mvnh.core.storage.local

import androidx.room.TypeConverter
import com.mvnh.core.storage.local.entity.ApplicationStatus

class ApplicationStatusConverter {
    @TypeConverter
    fun fromStatus(status: ApplicationStatus): String = status.name

    @TypeConverter
    fun toStatus(name: String): ApplicationStatus =
        ApplicationStatus.entries.firstOrNull { it.name == name } ?: ApplicationStatus.DRAFT
}
