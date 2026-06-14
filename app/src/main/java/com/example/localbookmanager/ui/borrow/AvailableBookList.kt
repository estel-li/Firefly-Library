package com.example.localbookmanager.ui.borrow

import androidx.compose.foundation.clickable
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
import com.example.localbookmanager.ui.common.EmptyState

@Composable
fun AvailableBookList(
    books: List<BookEntity>,
    selectedBookId: Long?,
    onBookSelected: (BookEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (books.isEmpty()) {
            EmptyState("暂无可借图书")
        } else {
            books.forEach { book ->
                val selected = book.id == selectedBookId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onBookSelected(book) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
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
        }
    }
}
