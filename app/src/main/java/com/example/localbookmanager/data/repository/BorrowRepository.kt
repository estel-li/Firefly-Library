package com.example.localbookmanager.data.repository

import androidx.room.withTransaction
import com.example.localbookmanager.data.AppDatabase
import com.example.localbookmanager.data.dao.BookDao
import com.example.localbookmanager.data.dao.BorrowRecordDao
import com.example.localbookmanager.data.entity.BorrowRecordEntity
import com.example.localbookmanager.data.model.BorrowedBookItem
import com.example.localbookmanager.data.model.OverdueBookItem
import com.example.localbookmanager.util.DateUtils
import kotlinx.coroutines.flow.Flow

sealed interface BorrowBookResult {
    data object Success : BorrowBookResult
    data class Error(val message: String) : BorrowBookResult
}

sealed interface ReturnBookResult {
    data object Success : ReturnBookResult
    data class Error(val message: String) : ReturnBookResult
}

class BorrowRepository(
    private val db: AppDatabase,
    private val bookDao: BookDao,
    private val borrowRecordDao: BorrowRecordDao
) {
    suspend fun borrowBook(
        bookId: Long,
        school: String,
        borrowerName: String,
        className: String,
        loanDays: Int
    ): BorrowBookResult = db.withTransaction {
        val normalizedSchool = school.trim()
        val normalizedName = borrowerName.trim()
        val normalizedClassName = className.trim()

        if (bookDao.getById(bookId) == null) return@withTransaction BorrowBookResult.Error("图书不存在")
        if (borrowRecordDao.getActiveRecordForBook(bookId) != null) {
            return@withTransaction BorrowBookResult.Error("该图书已借出")
        }
        if (normalizedSchool.isBlank()) return@withTransaction BorrowBookResult.Error("请输入学校")
        if (normalizedName.isBlank()) return@withTransaction BorrowBookResult.Error("请输入姓名")
        if (normalizedClassName.isBlank()) return@withTransaction BorrowBookResult.Error("请输入班级")
        if (loanDays !in 1..3650) return@withTransaction BorrowBookResult.Error("借书期限需为 1 到 3650 天")

        val today = DateUtils.todayEpochDay()
        borrowRecordDao.insert(
            BorrowRecordEntity(
                bookId = bookId,
                school = normalizedSchool,
                borrowerName = normalizedName,
                className = normalizedClassName,
                borrowDateEpochDay = today,
                dueDateEpochDay = DateUtils.addDays(today, loanDays),
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
        BorrowBookResult.Success
    }

    suspend fun returnBook(recordId: Long): ReturnBookResult = db.withTransaction {
        val record = borrowRecordDao.getById(recordId)
            ?: return@withTransaction ReturnBookResult.Error("借阅记录不存在")
        if (record.returnDateEpochDay != null) {
            return@withTransaction ReturnBookResult.Error("该记录已归还")
        }
        val changedRows = borrowRecordDao.markReturned(recordId, DateUtils.todayEpochDay())
        if (changedRows == 1) ReturnBookResult.Success else ReturnBookResult.Error("该记录已归还")
    }

    fun observeBorrowedBooks(@Suppress("UNUSED_PARAMETER") todayEpochDay: Long): Flow<List<BorrowedBookItem>> =
        borrowRecordDao.observeBorrowedBooks()

    fun observeOverdueBooks(todayEpochDay: Long): Flow<List<OverdueBookItem>> =
        borrowRecordDao.observeOverdueBooks(todayEpochDay)
}
