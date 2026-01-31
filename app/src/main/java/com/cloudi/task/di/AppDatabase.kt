package com.cloudi.task.di

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cloudi.task.data.dao.CategoryDao
import com.cloudi.task.data.dao.TaskDao
import com.cloudi.task.data.dao.UserDao
import com.cloudi.task.data.model.CategoryEntity
import com.cloudi.task.data.model.TaskEntity
import com.cloudi.task.data.model.UserEntity

@Database(
    entities = [
        TaskEntity::class,
        CategoryEntity::class,
        UserEntity::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class, UriTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cloudi_task_db"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}