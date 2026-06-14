package com.example.localbookmanager.ui.addbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.localbookmanager.data.repository.AddBookResult
import com.example.localbookmanager.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddBookUiState(
    val barcode: String = "",
    val title: String = "",
    val author: String = "",
    val remark: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AddBookViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddBookUiState())
    val uiState: StateFlow<AddBookUiState> = _uiState.asStateFlow()

    fun onBarcodeChange(value: String) {
        _uiState.update { it.copy(barcode = value, errorMessage = null) }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun onAuthorChange(value: String) {
        _uiState.update { it.copy(author = value, errorMessage = null) }
    }

    fun onRemarkChange(value: String) {
        _uiState.update { it.copy(remark = value, errorMessage = null) }
    }

    fun onScannedBarcode(value: String) {
        if (value.isNotBlank()) {
            _uiState.update { it.copy(barcode = value.trim(), errorMessage = null) }
        }
    }

    fun save() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            when (val result = bookRepository.addBook(state.barcode, state.title, state.author, state.remark)) {
                AddBookResult.Success -> {
                    _uiState.value = AddBookUiState(successMessage = "入库成功")
                }
                is AddBookResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(bookRepository: BookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AddBookViewModel(bookRepository) as T
            }
    }
}
