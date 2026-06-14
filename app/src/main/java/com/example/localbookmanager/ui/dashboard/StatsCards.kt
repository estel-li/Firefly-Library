package com.example.localbookmanager.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localbookmanager.data.model.DashboardStats

@Composable
fun StatsCards(
    stats: DashboardStats,
    selectedType: StatsListType?,
    onTypeSelected: (StatsListType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "在库",
            value = stats.availableCount,
            selected = selectedType == StatsListType.AVAILABLE,
            onClick = { onTypeSelected(StatsListType.AVAILABLE) },
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "已借出",
            value = stats.borrowedCount,
            selected = selectedType == StatsListType.BORROWED,
            onClick = { onTypeSelected(StatsListType.BORROWED) },
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "超期",
            value = stats.overdueCount,
            selected = selectedType == StatsListType.OVERDUE,
            onClick = { onTypeSelected(StatsListType.OVERDUE) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp),
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value.toString(),
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}
