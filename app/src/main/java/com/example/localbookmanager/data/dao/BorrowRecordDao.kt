package com.example.localbookmanager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.localbookmanager.data.entity.BorrowRecordEntity
import com.example.localbookmanager.data.model.BorrowedBookItem
import com.example.localbookmanager.data.model.OverdueBookItem
import com.example.localbookmanager.data.model.SearchResultItem
import kotlinx.coroutines.flow.Flow

@Dao
interface BorrowRecordDao {
    @Insert
    suspend fun insert(record: BorrowRecordEntity): Long

    @Query(
        """
        SELECT * FROM borrow_records
        WHERE bookId = :bookId
        AND returnDateEpochDay IS NULL
        LIMIT 1
        """
    )
    suspend fun getActiveRecordForBook(bookId: Long): BorrowRecordEntity?

    @Query("SELECT * FROM borrow_records WHERE id = :recordId LIMIT 1")
    suspend fun getById(recordId: Long): BorrowRecordEntity?

    @Query("DELETE FROM borrow_records WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long): Int

    @Query(
        """
        UPDATE borrow_records
        SET returnDateEpochDay = :returnDateEpochDay
        WHERE id = :recordId
        AND returnDateEpochDay IS NULL
        """
    )
    suspend fun markReturned(recordId: Long, returnDateEpochDay: Long): Int

    @Query(
        """
        SELECT COUNT(*) FROM borrow_records
        WHERE returnDateEpochDay IS NULL
        """
    )
    fun observeBorrowedCount(): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM borrow_records
        WHERE returnDateEpochDay IS NULL
        AND dueDateEpochDay < :todayEpochDay
        """
    )
    fun observeOverdueCount(todayEpochDay: Long): Flow<Int>

    @Query(
        """
        SELECT
            r.id AS recordId,
            b.id AS bookId,
            b.barcode AS barcode,
            b.title AS title,
            b.author AS author,
            b.remark AS remark,
            r.school AS school,
            r.borrowerName AS borrowerName,
            r.className AS className,
            r.borrowDateEpochDay AS borrowDateEpochDay,
            r.dueDateEpochDay AS dueDateEpochDay,
            r.returnDateEpochDay AS returnDateEpochDay
        FROM borrow_records r
        INNER JOIN books b ON b.id = r.bookId
        WHERE r.returnDateEpochDay IS NULL
        ORDER BY r.dueDateEpochDay ASC, r.createdAtEpochMillis DESC
        """
    )
    fun observeBorrowedBooks(): Flow<List<BorrowedBookItem>>

    @Query(
        """
        SELECT
            r.id AS recordId,
            b.id AS bookId,
            b.barcode AS barcode,
            b.title AS title,
            b.author AS author,
            b.remark AS remark,
            r.school AS school,
            r.borrowerName AS borrowerName,
            r.className AS className,
            r.borrowDateEpochDay AS borrowDateEpochDay,
            r.dueDateEpochDay AS dueDateEpochDay,
            r.returnDateEpochDay AS returnDateEpochDay
        FROM borrow_records r
        INNER JOIN books b ON b.id = r.bookId
        WHERE r.returnDateEpochDay IS NULL
        AND r.dueDateEpochDay < :todayEpochDay
        ORDER BY r.dueDateEpochDay ASC, r.createdAtEpochMillis DESC
        """
    )
    fun observeOverdueBooks(todayEpochDay: Long): Flow<List<OverdueBookItem>>

    @Query(
        """
        SELECT
            b.id AS bookId,
            b.barcode AS barcode,
            b.title AS title,
            b.author AS author,
            b.remark AS remark,
            r.id AS recordId,
            r.school AS school,
            r.borrowerName AS borrowerName,
            r.className AS className,
            r.borrowDateEpochDay AS borrowDateEpochDay,
            r.dueDateEpochDay AS dueDateEpochDay,
            r.returnDateEpochDay AS returnDateEpochDay,
            CASE
                WHEN r.id IS NULL THEN 'AVAILABLE'
                WHEN r.dueDateEpochDay < :todayEpochDay THEN 'OVERDUE'
                ELSE 'BORROWED'
            END AS status
        FROM books b
        LEFT JOIN borrow_records r
            ON r.bookId = b.id
            AND r.returnDateEpochDay IS NULL
        WHERE b.title LIKE '%' || :keyword || '%'
           OR b.barcode LIKE '%' || :keyword || '%'
           OR IFNULL(b.author, '') LIKE '%' || :keyword || '%'
           OR IFNULL(b.remark, '') LIKE '%' || :keyword || '%'
           OR IFNULL(r.borrowerName, '') LIKE '%' || :keyword || '%'
           OR IFNULL(r.school, '') LIKE '%' || :keyword || '%'
           OR IFNULL(r.className, '') LIKE '%' || :keyword || '%'
        ORDER BY
            CASE status
                WHEN 'OVERDUE' THEN 0
                WHEN 'BORROWED' THEN 1
                ELSE 2
            END,
            b.createdAtEpochMillis DESC
        """
    )
    fun searchLibrary(keyword: String, todayEpochDay: Long): Flow<List<SearchResultItem>>
}
