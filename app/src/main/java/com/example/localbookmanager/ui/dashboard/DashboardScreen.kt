package com.example.localbookmanager.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbookmanager.data.repository.BorrowRepository
import com.example.localbookmanager.data.repository.DashboardRepository
import com.example.localbookmanager.ui.common.LibrarySearchBar
import com.example.localbookmanager.util.DateUtils

@Composable
fun DashboardRoute(
    dashboardRepository: DashboardRepository,
    borrowRepository: BorrowRepository
) {
    val viewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.factory(dashboardRepository, borrowRepository)
    )
    val uiState by viewModel.uiState.collectAsState()

    DashboardScreen(
        uiState = uiState,
        onSearchKeywordChange = viewModel::onSearchKeywordChange,
        onStatsListSelected = viewModel::onStatsListSelected
    )
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSearchKeywordChange: (String) -> Unit,
    onStatsListSelected: (StatsListType) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("图书管理", fontWeight = FontWeight.Bold)
                Text("本地入库、借阅、归还与超期查看")
            }
        }
        item {
            StatsCards(
                stats = uiState.stats,
                selectedType = uiState.selectedStatsList,
                onTypeSelected = onStatsListSelected
            )
        }
        item {
            StatsDetailsList(
                selectedType = uiState.selectedStatsList,
                availableBooks = uiState.availableBooks,
                borrowedBooks = uiState.borrowedBooks,
                overdueBooks = uiState.overdueBooks,
                todayEpochDay = DateUtils.todayEpochDay()
            )
        }
        item {
            LibrarySearchBar(
                value = uiState.searchKeyword,
                onValueChange = onSearchKeywordChange,
                placeholder = "搜索书名、条码、借书人"
            )
        }
        item {
            SearchResultsList(
                keyword = uiState.searchKeyword,
                items = uiState.searchResults
            )
        }
        item {
            OverdueList(
                items = uiState.overdueBooks,
                todayEpochDay = DateUtils.todayEpochDay(),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}
