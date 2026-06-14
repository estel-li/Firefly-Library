package com.example.localbookmanager.ui.returnbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localbookmanager.data.model.BorrowedBookItem
import com.example.localbookmanager.ui.common.EmptyState
import com.example.localbookmanager.util.DateUtils

@Composable
fun BorrowedBookList(
    items: List<BorrowedBookItem>,
    todayEpochDay: Long,
    onReturnClick: (BorrowedBookItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (items.isEmpty()) {
            EmptyState("暂无已借出图书")
        } else {
            items.forEach { item ->
                val overdueDays = DateUtils.overdueDays(item.dueDateEpochDay, todayEpochDay)
                val isOverdue = overdueDays > 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOverdue) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(onClick = { onReturnClick(item) }) {
                                Text("确认还书")
                            }
                        }
                    }
                }
            }
        }
    }
}
