package com.example.localbookmanager.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.localbookmanager.data.AppDatabase
import com.example.localbookmanager.data.dao.BookDao
import com.example.localbookmanager.data.dao.BorrowRecordDao
import com.example.localbookmanager.data.entity.BookEntity
import kotlinx.coroutines.flow.Flow

sealed interface AddBookResult {
    data object Success : AddBookResult
    data class Error(val message: String) : AddBookResult
}

class BookRepository(
    private val db: AppDatabase,
    private val bookDao: BookDao,
    private val borrowRecordDao: BorrowRecordDao
) {
    suspend fun addBook(
        barcode: String,
        title: String,
        author: String?,
        remark: String?
    ): AddBookResult {
        val normalizedBarcode = barcode.trim()
        val normalizedTitle = title.trim()
        val normalizedAuthor = author?.trim().orEmpty().ifBlank { null }
        val normalizedRemark = remark?.trim().orEmpty().ifBlank { null }

        if (normalizedBarcode.isBlank()) return AddBookResult.Error("请输入条码")
        if (normalizedTitle.isBlank()) return AddBookResult.Error("请输入书名")
        if (bookDao.getByBarcode(normalizedBarcode) != null) return AddBookResult.Error("该条码已入库")

        return try {
            bookDao.insert(
                BookEntity(
                    barcode = normalizedBarcode,
                    title = normalizedTitle,
                    author = normalizedAuthor,
                    remark = normalizedRemark,
                    createdAtEpochMillis = System.currentTimeMillis()
                )
            )
            AddBookResult.Success
        } catch (_: SQLiteConstraintException) {
            AddBookResult.Error("该条码已入库")
        }
    }

    suspend fun updateBook(
        bookId: Long,
        barcode: String,
        title: String,
        author: String?,
        remark: String?
    ): AddBookResult {
        val book = bookDao.getById(bookId) ?: return AddBookResult.Error("图书不存在")
        val normalizedBarcode = barcode.trim()
        val normalizedTitle = title.trim()
        val normalizedAuthor = author?.trim().orEmpty().ifBlank { null }
        val normalizedRemark = remark?.trim().orEmpty().ifBlank { null }

        if (normalizedBarcode.isBlank()) return AddBookResult.Error("请输入条码")
        if (normalizedTitle.isBlank()) return AddBookResult.Error("请输入书名")

        val existing = bookDao.getByBarcode(normalizedBarcode)
        if (existing != null && existing.id != bookId) return AddBookResult.Error("该条码已入库")

        return try {
            val changed = bookDao.update(
                book.copy(
                    barcode = normalizedBarcode,
                    title = normalizedTitle,
                    author = normalizedAuthor,
                    remark = normalizedRemark
                )
            )
            if (changed == 1) AddBookResult.Success else AddBookResult.Error("保存失败")
        } catch (_: SQLiteConstraintException) {
            AddBookResult.Error("该条码已入库")
        }
    }

    suspend fun deleteBook(bookId: Long): AddBookResult = db.withTransaction {
        val book = bookDao.getById(bookId) ?: return@withTransaction AddBookResult.Error("图书不存在")
        if (borrowRecordDao.getActiveRecordForBook(book.id) != null) {
            return@withTransaction AddBookResult.Error("已借出的图书不能删除，请先还书")
        }
        borrowRecordDao.deleteByBookId(book.id)
        val deleted = bookDao.deleteById(book.id)
        if (deleted == 1) AddBookResult.Success else AddBookResult.Error("删除失败")
    }

    suspend fun getBookByBarcode(barcode: String): BookEntity? = bookDao.getByBarcode(barcode.trim())

    fun observeAllBooks(): Flow<List<BookEntity>> = bookDao.observeAllBooks()

    fun observeAvailableBooks(): Flow<List<BookEntity>> = bookDao.observeAvailableBooks()

    fun searchBooks(keyword: String): Flow<List<BookEntity>> = bookDao.searchBooksBasic(keyword.trim())
}
