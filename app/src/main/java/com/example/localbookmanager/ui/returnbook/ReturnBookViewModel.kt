package com.example.localbookmanager.ui.returnbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.localbookmanager.data.model.BorrowedBookItem
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.data.repository.ReturnBookResult
import com.example.localbookmanager.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReturnBookUiState(
    val borrowedBooks: List<BorrowedBookItem> = emptyList(),
    val pendingReturn: BorrowedBookItem? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ReturnBookViewModel(
    private val borrowRepository: BorrowRepository
) : ViewModel() {
    private val today = DateUtils.todayEpochDay()
    private val localState = MutableStateFlow(ReturnBookUiState())

    val uiState = combine(
        borrowRepository.observeBorrowedBooks(today),
        localState
    ) { books, state ->
        state.copy(borrowedBooks = books)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReturnBookUiState())

    fun requestReturn(item: BorrowedBookItem) {
        localState.update { it.copy(pendingReturn = item, errorMessage = null) }
    }

    fun onScannedBarcode(value: String) {
        val barcode = value.trim()
        val item = uiState.value.borrowedBooks.firstOrNull { it.barcode == barcode }
        localState.update {
            if (item != null) {
                it.copy(pendingReturn = item, errorMessage = null)
            } else {
                it.copy(errorMessage = "未找到未归还图书：$barcode")
            }
        }
    }

    fun dismissDialog() {
        localState.update { it.copy(pendingReturn = null) }
    }

    fun confirmReturn() {
        val item = uiState.value.pendingReturn ?: return
        viewModelScope.launch {
            when (val result = borrowRepository.returnBook(item.recordId)) {
                ReturnBookResult.Success -> {
                    localState.update {
                        it.copy(pendingReturn = null, successMessage = "还书成功")
                    }
                }
                is ReturnBookResult.Error -> {
                    localState.update {
                        it.copy(pendingReturn = null, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearMessages() {
        localState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(borrowRepository: BorrowRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ReturnBookViewModel(borrowRepository) as T
            }
    }
}
