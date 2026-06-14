package com.example.localbookmanager.ui.common

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.localbookmanager.util.DateUtils

@Composable
fun DateText(
    label: String,
    epochDay: Long,
    modifier: Modifier = Modifier
) {
    Text(
        text = "$label：${DateUtils.formatEpochDay(epochDay)}",
        modifier = modifier
    )
}
