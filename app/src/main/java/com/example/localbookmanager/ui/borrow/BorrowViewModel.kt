package com.example.localbookmanager.ui.borrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.repository.BookRepository
import com.example.localbookmanager.data.repository.BorrowBookResult
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BorrowFormState(
    val query: String = "",
    val selectedBook: BookEntity? = null,
    val school: String = "",
    val borrowerName: String = "",
    val className: String = "",
    val loanDays: String = "30",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class BorrowUiState(
    val availableBooks: List<BookEntity> = emptyList(),
    val form: BorrowFormState = BorrowFormState()
) {
    val dueDateText: String
        get() {
            val days = form.loanDays.toIntOrNull() ?: 30
            val due = DateUtils.addDays(DateUtils.todayEpochDay(), days.coerceAtLeast(1))
            return DateUtils.formatEpochDay(due)
        }
}

class BorrowViewModel(
    bookRepository: BookRepository,
    private val borrowRepository: BorrowRepository
) : ViewModel() {
    private val formState = MutableStateFlow(BorrowFormState())
    val form: StateFlow<BorrowFormState> = formState.asStateFlow()

    val uiState = combine(
        bookRepository.observeAvailableBooks(),
        formState
    ) { books, form ->
        val keyword = form.query.trim()
        val filtered = if (keyword.isBlank()) {
            books
        } else {
            books.filter {
                it.title.contains(keyword, ignoreCase = true) ||
                    it.barcode.contains(keyword, ignoreCase = true) ||
                    (it.author?.contains(keyword, ignoreCase = true) == true)
            }
        }
        BorrowUiState(availableBooks = filtered, form = form)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BorrowUiState())

    fun onQueryChange(value: String) = formState.update { it.copy(query = value) }

    fun onBookSelected(book: BookEntity) = formState.update {
        it.copy(selectedBook = book, errorMessage = null)
    }

    fun onSchoolChange(value: String) = formState.update { it.copy(school = value, errorMessage = null) }

    fun onBorrowerNameChange(value: String) = formState.update { it.copy(borrowerName = value, errorMessage = null) }

    fun onClassNameChange(value: String) = formState.update { it.copy(className = value, errorMessage = null) }

    fun onLoanDaysChange(value: String) {
        if (value.all { it.isDigit() }) {
            formState.update { it.copy(loanDays = value, errorMessage = null) }
        }
    }

    fun borrow() {
        val form = formState.value
        val book = form.selectedBook
        if (book == null) {
            formState.update { it.copy(errorMessage = "请选择图书") }
            return
        }
        val days = form.loanDays.toIntOrNull()
        if (days == null || days !in 1..3650) {
            formState.update { it.copy(errorMessage = "借书期限需为 1 到 3650 天") }
            return
        }

        viewModelScope.launch {
            formState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            when (
                val result = borrowRepository.borrowBook(
                    bookId = book.id,
                    school = form.school,
                    borrowerName = form.borrowerName,
                    className = form.className,
                    loanDays = days
                )
            ) {
                BorrowBookResult.Success -> {
                    formState.value = BorrowFormState(successMessage = "借书登记成功")
                }
                is BorrowBookResult.Error -> {
                    formState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearMessages() {
        formState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(
            bookRepository: BookRepository,
            borrowRepository: BorrowRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                BorrowViewModel(bookRepository, borrowRepository) as T
        }
    }
}
