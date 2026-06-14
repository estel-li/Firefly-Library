package com.example.localbookmanager.ui

sealed class Route(val route: String, val title: String) {
    data object Dashboard : Route("dashboard", "首页")
    data object AddBook : Route("add_book", "入库")
    data object ManageBooks : Route("manage_books", "管理")
    data object Borrow : Route("borrow", "借书")
    data object ReturnBook : Route("return_book", "还书")
    data object Scanner : Route("scanner", "扫码")
}

val BottomRoutes = listOf(Route.Dashboard, Route.AddBook, Route.ManageBooks, Route.Borrow, Route.ReturnBook)

const val SCANNED_BARCODE_KEY = "scanned_barcode"
