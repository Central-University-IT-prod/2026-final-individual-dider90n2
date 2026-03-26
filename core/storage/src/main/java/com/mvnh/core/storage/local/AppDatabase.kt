package com.mvnh.core.storage.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mvnh.core.storage.local.dao.LoanApplicationDraftDao
import com.mvnh.core.storage.local.entity.LoanApplicationEntity

@Database(
    entities = [LoanApplicationEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(ApplicationStatusConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun loanApplicationDraftDao(): LoanApplicationDraftDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE loan_application_drafts ADD COLUMN isImported INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
