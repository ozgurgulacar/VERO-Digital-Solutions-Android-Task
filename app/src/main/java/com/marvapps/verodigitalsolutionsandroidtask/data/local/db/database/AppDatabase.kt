package com.marvapps.verodigitalsolutionsandroidtask.data.local.db.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.dao.TaskDao
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.entity.TaskEntity
import android.content.Context
import androidx.room.Room

@Database(entities = [TaskEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}