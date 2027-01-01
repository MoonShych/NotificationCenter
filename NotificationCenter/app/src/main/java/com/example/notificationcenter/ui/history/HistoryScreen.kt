package com.example.notificationcenter.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notificationcenter.MainViewModel
import com.example.notificationcenter.ui.formatDateTime

@Composable
fun HistoryScreen(vm: MainViewModel, modifier: Modifier) {
    val history by vm.history.collectAsStateWithLifecycle()
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Text("ประวัติ", style = MaterialTheme.typography.headlineMedium)
            if (history.isEmpty()) Text("ยังไม่มีประวัติ")
            else TextButton(onClick = { vm.clearHistory() }) { Text("ล้างประวัติทั้งหมด") }
        }
        items(history, key = { it.id }) { h ->
            ListItem(
                headlineContent = { Text(h.title) },
                supportingContent = {
                    Column {
                        if (h.message.isNotBlank()) Text(h.message)
                        Text("${formatDateTime(h.shownAt)} · ${h.status}", style = MaterialTheme.typography.bodySmall)
                    }
                },
            )
            HorizontalDivider()
        }
    }
}
