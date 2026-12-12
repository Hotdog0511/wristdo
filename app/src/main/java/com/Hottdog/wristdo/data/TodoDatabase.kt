package com.Hottdog.wristdo.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// 确保 version = 2
@Database(entities = [TodoEntity::class], version = 2, exportSchema = false)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile private var INSTANCE: TodoDatabase? = null
        fun get(context: Context): TodoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, TodoDatabase::class.java, "wristdo.db"
                )
                // 如果旧数据库结构冲突，直接清空重建（非常关键的防闪退代码）
                .fallbackToDestructiveMigration() 
                .build().also { INSTANCE = it }
            }
        }
    }
}
