package com.Hottdog.wristdo.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TodoEntity::class], version = 2, exportSchema = false) // 升级为 2
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile private var INSTANCE: TodoDatabase? = null
        fun get(context: Context): TodoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, TodoDatabase::class.java, "wristdo.db"
                )
                .fallbackToDestructiveMigration() // 允许破坏性迁移
                .build().also { INSTANCE = it }
            }
        }
    }
}
