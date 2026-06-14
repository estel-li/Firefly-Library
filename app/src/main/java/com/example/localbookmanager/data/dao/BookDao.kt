package com.example.localbookmanager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.localbookmanager.data.entity.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert
    suspend fun insert(book: BookEntity): Long

    @Query("SELECT * FROM books WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): BookEntity?

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): BookEntity?

    @Query("SELECT * FROM books ORDER BY createdAtEpochMillis DESC")
    fun observeAllBooks(): Flow<List<BookEntity>>

    @Update
    suspend fun update(book: BookEntity): Int

    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteById(bookId: Long): Int

    @Query(
        """
        SELECT * FROM books
        WHERE NOT EXISTS (
            SELECT 1 FROM borrow_records r
            WHERE r.bookId = books.id
            AND r.returnDateEpochDay IS NULL
        )
        ORDER BY createdAtEpochMillis DESC
        """
    )
    fun observeAvailableBooks(): Flow<List<BookEntity>>

    @Query("SELECT COUNT(*) FROM books")
    fun observeTotalBookCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM books
        WHERE title LIKE '%' || :keyword || '%'
           OR barcode LIKE '%' || :keyword || '%'
           OR IFNULL(author, '') LIKE '%' || :keyword || '%'
           OR IFNULL(remark, '') LIKE '%' || :keyword || '%'
        ORDER BY createdAtEpochMillis DESC
        """
    )
    fun searchBooksBasic(keyword: String): Flow<List<BookEntity>>
}
