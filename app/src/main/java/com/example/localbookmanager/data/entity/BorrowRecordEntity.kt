package com.example.localbookmanager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "borrow_records",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["returnDateEpochDay"]),
        Index(value = ["dueDateEpochDay"])
    ]
)
data class BorrowRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: Long,
    val school: String,
    val borrowerName: String,
    val className: String,
    val borrowDateEpochDay: Long,
    val dueDateEpochDay: Long,
    val returnDateEpochDay: Long? = null,
    val createdAtEpochMillis: Long
)
