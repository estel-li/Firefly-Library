package com.example.localbookmanager.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.localbookmanager.data.dao.BookDao
import com.example.localbookmanager.data.dao.BorrowRecordDao
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.entity.BorrowRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaoInstrumentedTest {
    private lateinit var db: AppDatabase
    private lateinit var bookDao: BookDao
    private lateinit var borrowRecordDao: BorrowRecordDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        bookDao = db.bookDao()
        borrowRecordDao = db.borrowRecordDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test(expected = android.database.sqlite.SQLiteConstraintException::class)
    fun duplicateBarcodeIsRejected() = runTest {
        insertBook("9780000000001", "第一本书")
        insertBook("9780000000001", "重复图书")
    }

    @Test
    fun availableBooksExcludeBorrowedBookAndIncludeReturnedBook() = runTest {
        val bookId = insertBook("9780000000002", "可借变化")
        assertEquals(1, bookDao.observeAvailableBooks().first().size)

        val recordId = borrowRecordDao.insert(
            BorrowRecordEntity(
                bookId = bookId,
                school = "一小",
                borrowerName = "小明",
                className = "三年级一班",
                borrowDateEpochDay = 10,
                dueDateEpochDay = 20,
                createdAtEpochMillis = 2
            )
        )
        assertTrue(bookDao.observeAvailableBooks().first().isEmpty())

        borrowRecordDao.markReturned(recordId, 12)
        assertEquals(1, bookDao.observeAvailableBooks().first().size)
    }

    @Test
    fun overdueQueryFindsOnlyUnreturnedRecordsBeforeToday() = runTest {
        val overdueBookId = insertBook("9780000000003", "超期")
        val futureBookId = insertBook("9780000000004", "未超期")
        val returnedBookId = insertBook("9780000000005", "已归还超期")

        borrowRecordDao.insert(
            BorrowRecordEntity(
                bookId = overdueBookId,
                school = "一小",
                borrowerName = "小红",
                className = "一班",
                borrowDateEpochDay = 1,
                dueDateEpochDay = 8,
                createdAtEpochMillis = 1
            )
        )
        borrowRecordDao.insert(
            BorrowRecordEntity(
                bookId = futureBookId,
                school = "一小",
                borrowerName = "小李",
                className = "二班",
                borrowDateEpochDay = 1,
                dueDateEpochDay = 12,
                createdAtEpochMillis = 2
            )
        )
        borrowRecordDao.insert(
            BorrowRecordEntity(
                bookId = returnedBookId,
                school = "一小",
                borrowerName = "小王",
                className = "三班",
                borrowDateEpochDay = 1,
                dueDateEpochDay = 7,
                returnDateEpochDay = 9,
                createdAtEpochMillis = 3
            )
        )

        val overdue = borrowRecordDao.observeOverdueBooks(todayEpochDay = 10).first()

        assertEquals(1, overdue.size)
        assertEquals("超期", overdue.first().title)
    }

    private suspend fun insertBook(barcode: String, title: String): Long =
        bookDao.insert(
            BookEntity(
                barcode = barcode,
                title = title,
                author = null,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
}
