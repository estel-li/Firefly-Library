package com.example.localbookmanager.data.model

enum class BookStatus(val label: String) {
    AVAILABLE("可借"),
    BORROWED("已借出"),
    OVERDUE("已超期")
}
