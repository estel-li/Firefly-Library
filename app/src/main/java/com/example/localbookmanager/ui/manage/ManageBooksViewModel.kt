package com.example.localbookmanager.ui.manage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.repository.AddBookResult
import com.example.localbookmanager.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookEditState(
    val id: Long = 0,
    val barcode: String = "",
    val title: String = "",
    val author: String = "",
    val remark: String = ""
)

data class ManageBooksUiState(
    val query: String = "",
    val books: List<BookEntity> = emptyList(),
    val editingBook: BookEditState? = null,
    val deletingBook: BookEntity? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ManageBooksViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {
    private val localState = MutableStateFlow(ManageBooksUiState())

    val uiState = combine(
        bookRepository.observeAllBooks(),
        localState
    ) { books, state ->
        val keyword = state.query.trim()
        val filtered = if (keyword.isBlank()) {
            books
        } else {
            books.filter {
                it.title.contains(keyword, ignoreCase = true) ||
                    it.barcode.contains(keyword, ignoreCase = true) ||
                    (it.author?.contains(keyword, ignoreCase = true) == true) ||
                    (it.remark?.contains(keyword, ignoreCase = true) == true)
            }
        }
        state.copy(books = filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageBooksUiState())

    fun onQueryChange(value: String) {
        localState.update { it.copy(query = value) }
    }

    fun startEdit(book: BookEntity) {
        localState.update {
            it.copy(
                editingBook = BookEditState(
                    id = book.id,
                    barcode = book.barcode,
                    title = book.title,
                    author = book.author.orEmpty(),
                    remark = book.remark.orEmpty()
                ),
                errorMessage = null
            )
        }
    }

    fun dismissEdit() {
        localState.update { it.copy(editingBook = null, isSaving = false) }
    }

    fun updateEditing(transform: (BookEditState) -> BookEditState) {
        localState.update { state ->
            state.copy(editingBook = state.editingBook?.let(transform), errorMessage = null)
        }
    }

    fun saveEdit() {
        val edit = uiState.value.editingBook ?: return
        viewModelScope.launch {
            localState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            when (
                val result = bookRepository.updateBook(
                    bookId = edit.id,
                    barcode = edit.barcode,
                    title = edit.title,
                    author = edit.author,
                    remark = edit.remark
                )
            ) {
                AddBookResult.Success -> {
                    localState.update {
                        it.copy(editingBook = null, isSaving = false, successMessage = "保存成功")
                    }
                }
                is AddBookResult.Error -> {
                    localState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun requestDelete(book: BookEntity) {
        localState.update { it.copy(deletingBook = book, errorMessage = null) }
    }

    fun dismissDelete() {
        localState.update { it.copy(deletingBook = null) }
    }

    fun confirmDelete() {
        val book = uiState.value.deletingBook ?: return
        viewModelScope.launch {
            when (val result = bookRepository.deleteBook(book.id)) {
                AddBookResult.Success -> {
                    localState.update { it.copy(deletingBook = null, successMessage = "删除成功") }
                }
                is AddBookResult.Error -> {
                    localState.update { it.copy(deletingBook = null, errorMessage = result.message) }
                }
            }
        }
    }

    fun clearMessages() {
        localState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(bookRepository: BookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ManageBooksViewModel(bookRepository) as T
            }
    }
}
