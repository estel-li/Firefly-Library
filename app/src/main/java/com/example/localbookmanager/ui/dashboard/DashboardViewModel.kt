package com.example.localbookmanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.localbookmanager.data.model.DashboardStats
import com.example.localbookmanager.data.model.OverdueBookItem
import com.example.localbookmanager.data.model.SearchResultItem
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.data.repository.DashboardRepository
import com.example.localbookmanager.util.DateUtils
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val stats: DashboardStats = DashboardStats(),
    val overdueBooks: List<OverdueBookItem> = emptyList(),
    val searchKeyword: String = "",
    val searchResults: List<SearchResultItem> = emptyList()
)

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    dashboardRepository: DashboardRepository,
    borrowRepository: BorrowRepository
) : ViewModel() {
    private val today = DateUtils.todayEpochDay()
    private val searchKeyword = MutableStateFlow("")
    private val searchResults = searchKeyword
        .debounce(250)
        .flatMapLatest { dashboardRepository.search(it, today) }

    val uiState = combine(
        dashboardRepository.observeStats(today),
        borrowRepository.observeOverdueBooks(today),
        searchKeyword,
        searchResults
    ) { stats, overdueBooks, keyword, results ->
        DashboardUiState(
            stats = stats,
            overdueBooks = overdueBooks,
            searchKeyword = keyword,
            searchResults = results
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun onSearchKeywordChange(value: String) {
        searchKeyword.value = value
    }

    companion object {
        fun factory(
            dashboardRepository: DashboardRepository,
            borrowRepository: BorrowRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DashboardViewModel(dashboardRepository, borrowRepository) as T
        }
    }
}
