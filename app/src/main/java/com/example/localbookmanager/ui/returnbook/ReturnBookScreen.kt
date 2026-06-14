package com.example.localbookmanager.ui.returnbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.ui.SCANNED_BARCODE_KEY
import com.example.localbookmanager.ui.common.ConfirmDialog
import com.example.localbookmanager.util.DateUtils

@Composable
fun ReturnBookRoute(
    borrowRepository: BorrowRepository,
    snackbarHostState: SnackbarHostState,
    savedStateHandle: SavedStateHandle,
    onOpenScanner: () -> Unit
) {
    val viewModel: ReturnBookViewModel = viewModel(factory = ReturnBookViewModel.factory(borrowRepository))
    val uiState by viewModel.uiState.collectAsState()
    val scannedBarcode by savedStateHandle.getStateFlow(SCANNED_BARCODE_KEY, "").collectAsState()

    LaunchedEffect(scannedBarcode) {
        if (scannedBarcode.isNotBlank()) {
            viewModel.onScannedBarcode(scannedBarcode)
            savedStateHandle[SCANNED_BARCODE_KEY] = ""
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    ReturnBookScreen(
        uiState = uiState,
        onReturnClick = viewModel::requestReturn,
        onDismissDialog = viewModel::dismissDialog,
        onConfirmReturn = viewModel::confirmReturn,
        onOpenScanner = onOpenScanner
    )
}

@Composable
fun ReturnBookScreen(
    uiState: ReturnBookUiState,
    onReturnClick: (com.example.localbookmanager.data.model.BorrowedBookItem) -> Unit,
    onDismissDialog: () -> Unit,
    onConfirmReturn: () -> Unit,
    onOpenScanner: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenScanner, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    androidx.compose.material3.Text("扫码匹配还书")
                }
            }
        }
        item {
            BorrowedBookList(
                items = uiState.borrowedBooks,
                todayEpochDay = DateUtils.todayEpochDay(),
                onReturnClick = onReturnClick
            )
        }
    }

    uiState.pendingReturn?.let { item ->
        ConfirmDialog(
            title = "确认还书",
            message = "确定将《${item.title}》登记为已归还吗？",
            onDismiss = onDismissDialog,
            onConfirm = onConfirmReturn
        )
    }
}
