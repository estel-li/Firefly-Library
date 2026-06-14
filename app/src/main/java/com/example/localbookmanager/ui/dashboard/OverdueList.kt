package com.example.localbookmanager.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localbookmanager.data.model.OverdueBookItem
import com.example.localbookmanager.ui.common.EmptyState
import com.example.localbookmanager.util.DateUtils

@Composable
fun OverdueList(
    items: List<OverdueBookItem>,
    todayEpochDay: Long,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "超期未还",
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium
        )
        if (items.isEmpty()) {
            EmptyState("暂无超期图书")
        } else {
            items.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title, fontWeight = FontWeight.SemiBold)
                        Text("条码：${item.barcode}")
                        if (!item.remark.isNullOrBlank()) {
                            Text("备注：${item.remark}")
                        }
                        Text("借书人：${item.school} / ${item.borrowerName} / ${item.className}")
                        Text("应还日期：${DateUtils.formatEpochDay(item.dueDateEpochDay)}")
                        Text(
                            "超期 ${DateUtils.overdueDays(item.dueDateEpochDay, todayEpochDay)} 天",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
