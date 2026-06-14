package com.example.localbookmanager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.localbookmanager.data.dao.BookDao
import com.example.localbookmanager.data.dao.BorrowRecordDao
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.entity.BorrowRecordEntity

@Database(
    entities = [BookEntity::class, BorrowRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun borrowRecordDao(): BorrowRecordDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "local_book_manager.db"
                ).build().also { instance = it }
            }
    }
}
