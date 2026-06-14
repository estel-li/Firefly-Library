package com.example.localbookmanager.ui.borrow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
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
import com.example.localbookmanager.data.repository.BookRepository
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.ui.common.ErrorText
import com.example.localbookmanager.ui.common.LibrarySearchBar

@Composable
fun BorrowRoute(
    bookRepository: BookRepository,
    borrowRepository: BorrowRepository,
    snackbarHostState: SnackbarHostState
) {
    val viewModel: BorrowViewModel = viewModel(
        factory = BorrowViewModel.factory(bookRepository, borrowRepository)
    )
    val uiState by viewModel.uiState.collectAsState()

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
        onBorrow = viewModel::borrow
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
    onBorrow: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LibrarySearchBar(
                value = uiState.form.query,
                onValueChange = onQueryChange,
                placeholder = "搜索可借图书"
            )
        }
        item {
            AvailableBookList(
                books = uiState.availableBooks,
                selectedBookId = uiState.form.selectedBook?.id,
                onBookSelected = onBookSelected
            )
        }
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
