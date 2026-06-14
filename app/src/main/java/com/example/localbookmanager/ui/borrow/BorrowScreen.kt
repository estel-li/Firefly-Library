package com.example.localbookmanager.ui.borrow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.SavedStateHandle
import com.example.localbookmanager.data.repository.BookRepository
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.ui.SCANNED_BARCODE_KEY
import com.example.localbookmanager.ui.common.ErrorText
import com.example.localbookmanager.ui.common.LibrarySearchBar

@Composable
fun BorrowRoute(
    bookRepository: BookRepository,
    borrowRepository: BorrowRepository,
    snackbarHostState: SnackbarHostState,
    savedStateHandle: SavedStateHandle,
    onOpenScanner: () -> Unit
) {
    val viewModel: BorrowViewModel = viewModel(
        factory = BorrowViewModel.factory(bookRepository, borrowRepository)
    )
    val uiState by viewModel.uiState.collectAsState()
    val scannedBarcode by savedStateHandle.getStateFlow(SCANNED_BARCODE_KEY, "").collectAsState()

    LaunchedEffect(scannedBarcode) {
        if (scannedBarcode.isNotBlank()) {
            viewModel.onScannedBarcode(scannedBarcode)
            savedStateHandle[SCANNED_BARCODE_KEY] = ""
        }
    }

    LaunchedEffect(uiState.form.errorMessage, uiState.form.successMessage) {
        val message = uiState.form.errorMessage ?: uiState.form.successMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    BorrowScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onBookSelected = viewModel::onBookSelected,
        onSchoolChange = viewModel::onSchoolChange,
        onBorrowerNameChange = viewModel::onBorrowerNameChange,
        onClassNameChange = viewModel::onClassNameChange,
        onLoanDaysChange = viewModel::onLoanDaysChange,
        onBorrow = viewModel::borrow,
        onOpenScanner = onOpenScanner,
        onPreviousPage = viewModel::previousPage,
        onNextPage = viewModel::nextPage,
        onPageSizeChange = viewModel::onPageSizeChange
    )
}

@Composable
fun BorrowScreen(
    uiState: BorrowUiState,
    onQueryChange: (String) -> Unit,
    onBookSelected: (com.example.localbookmanager.data.entity.BookEntity) -> Unit,
    onSchoolChange: (String) -> Unit,
    onBorrowerNameChange: (String) -> Unit,
    onClassNameChange: (String) -> Unit,
    onLoanDaysChange: (String) -> Unit,
    onBorrow: () -> Unit,
    onOpenScanner: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSizeChange: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LibrarySearchBar(
                    value = uiState.form.query,
                    onValueChange = onQueryChange,
                    placeholder = "搜索可借图书"
                )
                OutlinedButton(onClick = onOpenScanner, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Text("扫码选择图书")
                }
            }
        }
        item {
            AvailableBookList(
                books = uiState.visibleBooks,
                selectedBookId = uiState.form.selectedBook?.id,
                onBookSelected = onBookSelected
            )
        }
        item {
            BorrowPaginationControls(
                pageIndex = uiState.form.pageIndex,
                pageCount = uiState.pageCount,
                pageSize = uiState.form.pageSize,
                totalCount = uiState.filteredCount,
                onPreviousPage = onPreviousPage,
                onNextPage = onNextPage,
                onPageSizeChange = onPageSizeChange
            )
        }
        if (uiState.form.selectedBook != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "选中图书",
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(uiState.form.selectedBook?.title ?: "尚未选择")
                            Text("条码：${uiState.form.selectedBook.barcode}")
                            Text("作者：${uiState.form.selectedBook.author ?: "未填写"}")
                            if (!uiState.form.selectedBook.remark.isNullOrBlank()) {
                                Text("备注：${uiState.form.selectedBook.remark}")
                            }
                        }
                        OutlinedTextField(
                            value = uiState.form.school,
                            onValueChange = onSchoolChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("学校") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.form.borrowerName,
                            onValueChange = onBorrowerNameChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("姓名") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.form.className,
                            onValueChange = onClassNameChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("班级") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.form.loanDays,
                            onValueChange = onLoanDaysChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("借书期限（天）") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Text("应还日期：${uiState.dueDateText}")
                        ErrorText(text = uiState.form.errorMessage)
                        Button(
                            onClick = onBorrow,
                            enabled = !uiState.form.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null)
                            Text(if (uiState.form.isSaving) "登记中" else "确认借出")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BorrowPaginationControls(
    pageIndex: Int,
    pageCount: Int,
    pageSize: Int,
    totalCount: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSizeChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(10, 20, 50).forEach { size ->
                FilterChip(
                    selected = pageSize == size,
                    onClick = { onPageSizeChange(size) },
                    label = { Text("${size}本") }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onPreviousPage,
                enabled = pageIndex > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text("上一页")
            }
            Text(
                text = "第 ${pageIndex + 1} / $pageCount 页，共 $totalCount 本",
                modifier = Modifier.weight(1.4f)
            )
            OutlinedButton(
                onClick = onNextPage,
                enabled = pageIndex < pageCount - 1,
                modifier = Modifier.weight(1f)
            ) {
                Text("下一页")
            }
        }
    }
}
