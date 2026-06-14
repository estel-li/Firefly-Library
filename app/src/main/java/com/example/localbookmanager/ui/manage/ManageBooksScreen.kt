package com.example.localbookmanager.ui.manage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.repository.BookRepository
import com.example.localbookmanager.ui.common.ConfirmDialog
import com.example.localbookmanager.ui.common.EmptyState
import com.example.localbookmanager.ui.common.LibrarySearchBar

@Composable
fun ManageBooksRoute(
    bookRepository: BookRepository,
    snackbarHostState: SnackbarHostState
) {
    val viewModel: ManageBooksViewModel = viewModel(factory = ManageBooksViewModel.factory(bookRepository))
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    ManageBooksScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onEdit = viewModel::startEdit,
        onDelete = viewModel::requestDelete,
        onDismissEdit = viewModel::dismissEdit,
        onEditChange = viewModel::updateEditing,
        onSaveEdit = viewModel::saveEdit,
        onDismissDelete = viewModel::dismissDelete,
        onConfirmDelete = viewModel::confirmDelete
    )
}

@Composable
fun ManageBooksScreen(
    uiState: ManageBooksUiState,
    onQueryChange: (String) -> Unit,
    onEdit: (BookEntity) -> Unit,
    onDelete: (BookEntity) -> Unit,
    onDismissEdit: () -> Unit,
    onEditChange: ((BookEditState) -> BookEditState) -> Unit,
    onSaveEdit: () -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LibrarySearchBar(
                value = uiState.query,
                onValueChange = onQueryChange,
                placeholder = "搜索书名、条码、作者、备注"
            )
        }
        if (uiState.books.isEmpty()) {
            item { EmptyState("暂无图书") }
        } else {
            items(uiState.books, key = { it.id }) { book ->
                ManageBookItem(book = book, onEdit = onEdit, onDelete = onDelete)
            }
        }
    }

    uiState.editingBook?.let { edit ->
        EditBookDialog(
            edit = edit,
            isSaving = uiState.isSaving,
            onChange = onEditChange,
            onDismiss = onDismissEdit,
            onSave = onSaveEdit
        )
    }

    uiState.deletingBook?.let { book ->
        ConfirmDialog(
            title = "删除图书",
            message = "确定删除《${book.title}》吗？相关历史借阅记录也会删除。",
            onDismiss = onDismissDelete,
            onConfirm = onConfirmDelete
        )
    }
}

@Composable
private fun ManageBookItem(
    book: BookEntity,
    onEdit: (BookEntity) -> Unit,
    onDelete: (BookEntity) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(book.title, fontWeight = FontWeight.SemiBold)
                Text("条码：${book.barcode}")
                Text("作者：${book.author ?: "未填写"}")
                if (!book.remark.isNullOrBlank()) {
                    Text("备注：${book.remark}")
                }
            }
            IconButton(onClick = { onEdit(book) }) {
                Icon(Icons.Outlined.Edit, contentDescription = "修改")
            }
            IconButton(onClick = { onDelete(book) }) {
                Icon(Icons.Outlined.Delete, contentDescription = "删除")
            }
        }
    }
}

@Composable
private fun EditBookDialog(
    edit: BookEditState,
    isSaving: Boolean,
    onChange: ((BookEditState) -> BookEditState) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("修改图书") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = edit.barcode,
                    onValueChange = { value -> onChange { it.copy(barcode = value) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("条码") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = edit.title,
                    onValueChange = { value -> onChange { it.copy(title = value) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("书名") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = edit.author,
                    onValueChange = { value -> onChange { it.copy(author = value) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("作者（选填）") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = edit.remark,
                    onValueChange = { value -> onChange { it.copy(remark = value) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("备注（选填）") },
                    minLines = 2
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !isSaving) {
                Text(if (isSaving) "保存中" else "保存")
            }
        }
    )
}
