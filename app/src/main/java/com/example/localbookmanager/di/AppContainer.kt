package com.example.localbookmanager.di

import android.content.Context
import com.example.localbookmanager.data.AppDatabase
import com.example.localbookmanager.data.repository.BookRepository
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.data.repository.DashboardRepository

class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val bookDao = db.bookDao()
    private val borrowRecordDao = db.borrowRecordDao()

    val bookRepository = BookRepository(db, bookDao, borrowRecordDao)
    val borrowRepository = BorrowRepository(db, bookDao, borrowRecordDao)
    val dashboardRepository = DashboardRepository(bookDao, borrowRecordDao)
}
