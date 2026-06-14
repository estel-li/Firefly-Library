package com.example.localbookmanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.localbookmanager.data.entity.BookEntity
import com.example.localbookmanager.data.model.BorrowedBookItem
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
    val selectedStatsList: StatsListType? = null,
    val availableBooks: List<BookEntity> = emptyList(),
    val borrowedBooks: List<BorrowedBookItem> = emptyList(),
    val overdueBooks: List<OverdueBookItem> = emptyList(),
    val searchKeyword: String = "",
    val searchResults: List<SearchResultItem> = emptyList()
)

enum class StatsListType(val title: String) {
    AVAILABLE("在库图书"),
    BORROWED("已借出图书"),
    OVERDUE("超期图书")
}

private data class DashboardLists(
    val availableBooks: List<BookEntity>,
    val borrowedBooks: List<BorrowedBookItem>,
    val overdueBooks: List<OverdueBookItem>
)

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    dashboardRepository: DashboardRepository,
    @Suppress("UNUSED_PARAMETER") borrowRepository: BorrowRepository
) : ViewModel() {
    private val today = DateUtils.todayEpochDay()
    private val searchKeyword = MutableStateFlow("")
    private val selectedStatsList = MutableStateFlow<StatsListType?>(null)
    private val searchResults = searchKeyword
        .debounce(250)
        .flatMapLatest { dashboardRepository.search(it, today) }
    private val dashboardLists = combine(
        dashboardRepository.observeAvailableBooks(),
        dashboardRepository.observeBorrowedBooks(),
        dashboardRepository.observeOverdueBooks(today)
    ) { availableBooks, borrowedBooks, overdueBooks ->
        DashboardLists(
            availableBooks = availableBooks,
            borrowedBooks = borrowedBooks,
            overdueBooks = overdueBooks
        )
    }

    val uiState = combine(
        dashboardRepository.observeStats(today),
        dashboardLists,
        selectedStatsList,
        searchKeyword,
        searchResults
    ) { stats, lists, selected, keyword, results ->
        DashboardUiState(
            stats = stats,
            selectedStatsList = selected,
            availableBooks = lists.availableBooks,
            borrowedBooks = lists.borrowedBooks,
            overdueBooks = lists.overdueBooks,
            searchKeyword = keyword,
            searchResults = results
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun onSearchKeywordChange(value: String) {
        searchKeyword.value = value
    }

    fun onStatsListSelected(type: StatsListType) {
        selectedStatsList.value = if (selectedStatsList.value == type) null else type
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
