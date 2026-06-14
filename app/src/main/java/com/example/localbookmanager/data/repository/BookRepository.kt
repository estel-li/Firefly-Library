package com.example.localbookmanager.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.localbookmanager.data.dao.BookDao
import com.example.localbookmanager.data.entity.BookEntity
import kotlinx.coroutines.flow.Flow

sealed interface AddBookResult {
    data object Success : AddBookResult
    data class Error(val message: String) : AddBookResult
}

class BookRepository(
    private val bookDao: BookDao
) {
    suspend fun addBook(
        barcode: String,
        title: String,
        author: String?
    ): AddBookResult {
        val normalizedBarcode = barcode.trim()
        val normalizedTitle = title.trim()
        val normalizedAuthor = author?.trim().orEmpty().ifBlank { null }

        if (normalizedBarcode.isBlank()) return AddBookResult.Error("请输入条码")
        if (normalizedTitle.isBlank()) return AddBookResult.Error("请输入书名")
        if (bookDao.getByBarcode(normalizedBarcode) != null) return AddBookResult.Error("该条码已入库")

        return try {
            bookDao.insert(
                BookEntity(
                    barcode = normalizedBarcode,
                    title = normalizedTitle,
                    author = normalizedAuthor,
                    createdAtEpochMillis = System.currentTimeMillis()
                )
            )
            AddBookResult.Success
        } catch (_: SQLiteConstraintException) {
            AddBookResult.Error("该条码已入库")
        }
    }

    fun observeAvailableBooks(): Flow<List<BookEntity>> = bookDao.observeAvailableBooks()

    fun searchBooks(keyword: String): Flow<List<BookEntity>> = bookDao.searchBooksBasic(keyword.trim())
}
