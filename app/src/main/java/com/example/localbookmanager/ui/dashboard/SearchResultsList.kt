package com.example.localbookmanager.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localbookmanager.data.model.BookStatus
import com.example.localbookmanager.data.model.SearchResultItem
import com.example.localbookmanager.ui.common.EmptyState
import com.example.localbookmanager.util.DateUtils

@Composable
fun SearchResultsList(
    keyword: String,
    items: List<SearchResultItem>,
    modifier: Modifier = Modifier
) {
    if (keyword.isBlank()) return

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "搜索结果",
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium
        )
        if (items.isEmpty()) {
            EmptyState("没有找到相关图书")
        } else {
            items.forEach { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            AssistChip(
                                onClick = {},
                                label = { Text(item.status.label) }
                            )
                        }
                        Text("条码：${item.barcode}")
                        Text("作者：${item.author ?: "未填写"}")
                        if (!item.remark.isNullOrBlank()) {
                            Text("备注：${item.remark}")
                        }
                        if (item.status != BookStatus.AVAILABLE && item.dueDateEpochDay != null) {
                            Text("借书人：${item.school} / ${item.borrowerName} / ${item.className}")
                            Text("应还日期：${DateUtils.formatEpochDay(item.dueDateEpochDay)}")
                        }
                    }
                }
            }
        }
    }
}
