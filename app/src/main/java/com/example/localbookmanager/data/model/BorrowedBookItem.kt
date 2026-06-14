package com.example.localbookmanager.data.model

data class BorrowedBookItem(
    val recordId: Long,
    val bookId: Long,
    val barcode: String,
    val title: String,
    val author: String?,
    val remark: String?,
    val school: String,
    val borrowerName: String,
    val className: String,
    val borrowDateEpochDay: Long,
    val dueDateEpochDay: Long,
    val returnDateEpochDay: Long?
)
