package com.example.localbookmanager.data.repository

import com.example.localbookmanager.data.dao.BookDao
import com.example.localbookmanager.data.dao.BorrowRecordDao
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.model.BorrowedBookItem
import com.example.localbookmanager.data.model.DashboardStats
import com.example.localbookmanager.data.model.OverdueBookItem
import com.example.localbookmanager.data.model.SearchResultItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

class DashboardRepository(
    private val bookDao: BookDao,
    private val borrowRecordDao: BorrowRecordDao
) {
    fun observeStats(todayEpochDay: Long): Flow<DashboardStats> =
        combine(
            bookDao.observeTotalBookCount(),
            borrowRecordDao.observeBorrowedCount(),
            borrowRecordDao.observeOverdueCount(todayEpochDay)
        ) { total, borrowed, overdue ->
            DashboardStats(
                availableCount = total - borrowed,
                borrowedCount = borrowed,
                overdueCount = overdue
            )
        }

    fun observeAvailableBooks(): Flow<List<BookEntity>> = bookDao.observeAvailableBooks()

    fun observeBorrowedBooks(): Flow<List<BorrowedBookItem>> = borrowRecordDao.observeBorrowedBooks()

    fun observeOverdueBooks(todayEpochDay: Long): Flow<List<OverdueBookItem>> =
        borrowRecordDao.observeOverdueBooks(todayEpochDay)

    fun search(keyword: String, todayEpochDay: Long): Flow<List<SearchResultItem>> {
        val normalized = keyword.trim()
        return if (normalized.isBlank()) {
            flowOf(emptyList())
        } else {
            borrowRecordDao.searchLibrary(normalized, todayEpochDay)
        }
    }
}
