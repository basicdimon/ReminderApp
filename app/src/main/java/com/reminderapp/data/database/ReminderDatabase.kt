package com.reminderapp.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.reminderapp.data.database.converters.DateTimeConverters
import com.reminderapp.data.database.converters.ListConverters
import com.reminderapp.data.database.dao.ReminderDao
import com.reminderapp.data.database.entities.ReminderEntity

@Database(
    entities = [ReminderEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateTimeConverters::class, ListConverters::class)
abstract class ReminderDatabase : RoomDatabase() {
    
    abstract fun reminderDao(): ReminderDao
    
    companion object {
        const val DATABASE_NAME = "reminder_database"
        
        @Volatile
        private var INSTANCE: ReminderDatabase? = null
        
        fun getDatabase(context: Context): ReminderDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReminderDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        // Пример миграции для будущих версий
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Здесь будут SQL команды для миграции
                // Например:
                // database.execSQL("ALTER TABLE reminders ADD COLUMN newColumn TEXT")
            }
        }
    }
}