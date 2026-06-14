package com.example.localbookmanager.ui.addbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbookmanager.data.repository.BookRepository
import com.example.localbookmanager.ui.SCANNED_BARCODE_KEY
import com.example.localbookmanager.ui.common.ErrorText

@Composable
fun AddBookRoute(
    bookRepository: BookRepository,
    snackbarHostState: SnackbarHostState,
    savedStateHandle: SavedStateHandle,
    onOpenScanner: () -> Unit
) {
    val viewModel: AddBookViewModel = viewModel(factory = AddBookViewModel.factory(bookRepository))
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

    AddBookScreen(
        uiState = uiState,
        onBarcodeChange = viewModel::onBarcodeChange,
        onTitleChange = viewModel::onTitleChange,
        onAuthorChange = viewModel::onAuthorChange,
        onRemarkChange = viewModel::onRemarkChange,
        onSave = viewModel::save,
        onOpenScanner = onOpenScanner
    )
}

@Composable
fun AddBookScreen(
    uiState: AddBookUiState,
    onBarcodeChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onRemarkChange: (String) -> Unit,
    onSave: () -> Unit,
    onOpenScanner: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.barcode,
                onValueChange = onBarcodeChange,
                modifier = Modifier.weight(1f),
                label = { Text("条码") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
            )
            OutlinedButton(onClick = onOpenScanner) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = "扫码")
                Text("扫码")
            }
        }
        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("书名") },
            singleLine = true
        )
        OutlinedTextField(
            value = uiState.author,
            onValueChange = onAuthorChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("作者（选填）") },
            singleLine = true
        )
        OutlinedTextField(
            value = uiState.remark,
            onValueChange = onRemarkChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("备注（选填）") },
            minLines = 2
        )
        ErrorText(text = uiState.errorMessage)
        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.Save, contentDescription = null)
            Text(if (uiState.isSaving) "保存中" else "保存")
        }
    }
}
