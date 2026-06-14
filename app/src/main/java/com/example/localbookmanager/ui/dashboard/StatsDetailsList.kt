package com.example.localbookmanager.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.model.BorrowedBookItem
import com.example.localbookmanager.data.model.OverdueBookItem
import com.example.localbookmanager.ui.common.EmptyState
import com.example.localbookmanager.util.DateUtils

@Composable
fun StatsDetailsList(
    selectedType: StatsListType?,
    availableBooks: List<BookEntity>,
    borrowedBooks: List<BorrowedBookItem>,
    overdueBooks: List<OverdueBookItem>,
    todayEpochDay: Long,
    modifier: Modifier = Modifier
) {
    if (selectedType == null) return

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = selectedType.title,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium
        )
        when (selectedType) {
            StatsListType.AVAILABLE -> {
                if (availableBooks.isEmpty()) {
                    EmptyState("暂无在库图书")
                } else {
                    availableBooks.forEach { book -> AvailableBookStatsItem(book) }
                }
            }
            StatsListType.BORROWED -> {
                if (borrowedBooks.isEmpty()) {
                    EmptyState("暂无已借出图书")
                } else {
                    borrowedBooks.forEach { item -> BorrowedStatsItem(item, todayEpochDay) }
                }
            }
            StatsListType.OVERDUE -> {
                if (overdueBooks.isEmpty()) {
                    EmptyState("暂无超期图书")
                } else {
                    overdueBooks.forEach { item -> OverdueStatsItem(item, todayEpochDay) }
                }
            }
        }
    }
}

@Composable
private fun AvailableBookStatsItem(book: BookEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(book.title, fontWeight = FontWeight.SemiBold)
            Text("条码：${book.barcode}")
            Text("作者：${book.author ?: "未填写"}")
            if (!book.remark.isNullOrBlank()) {
                Text("备注：${book.remark}")
            }
        }
    }
}

@Composable
private fun BorrowedStatsItem(item: BorrowedBookItem, todayEpochDay: Long) {
    val overdueDays = DateUtils.overdueDays(item.dueDateEpochDay, todayEpochDay)
    val isOverdue = overdueDays > 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isOverdue) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.title, fontWeight = FontWeight.SemiBold)
            Text("条码：${item.barcode}")
            Text("作者：${item.author ?: "未填写"}")
            if (!item.remark.isNullOrBlank()) {
                Text("备注：${item.remark}")
            }
            Text("借书人：${item.school} / ${item.borrowerName} / ${item.className}")
            Text("借书日期：${DateUtils.formatEpochDay(item.borrowDateEpochDay)}")
            Text("应还日期：${DateUtils.formatEpochDay(item.dueDateEpochDay)}")
            Text(
                text = if (isOverdue) "状态：超期 $overdueDays 天" else "状态：正常",
                color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun OverdueStatsItem(item: OverdueBookItem, todayEpochDay: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.title, fontWeight = FontWeight.SemiBold)
            Text("条码：${item.barcode}")
            Text("作者：${item.author ?: "未填写"}")
            if (!item.remark.isNullOrBlank()) {
                Text("备注：${item.remark}")
            }
            Text("借书人：${item.school} / ${item.borrowerName} / ${item.className}")
            Text("借书日期：${DateUtils.formatEpochDay(item.borrowDateEpochDay)}")
            Text("应还日期：${DateUtils.formatEpochDay(item.dueDateEpochDay)}")
            Text(
                text = "超期 ${DateUtils.overdueDays(item.dueDateEpochDay, todayEpochDay)} 天",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
