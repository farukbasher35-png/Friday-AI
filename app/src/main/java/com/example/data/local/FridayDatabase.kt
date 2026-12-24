package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromPriority(priority: MissionPriority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): MissionPriority = try {
        MissionPriority.valueOf(value)
    } catch (_: Exception) {
        MissionPriority.ROUTINE
    }
}

@Database(entities = [MissionEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class FridayDatabase : RoomDatabase() {
    abstract fun missionDao(): MissionDao

    companion object {
        @Volatile
        private var INSTANCE: FridayDatabase? = null

        fun getDatabase(context: Context): FridayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FridayDatabase::class.java,
                    "friday_mission_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
