package com.example.civiccomplainttracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.civiccomplainttracker.model.Complaint
import com.example.civiccomplainttracker.model.ComplaintStatus

@Composable
fun ComplaintListScreen(
    state: List<Complaint>,
    onRefresh: () -> Unit,
    onOpen: (String) -> Unit,
    onCreate: () -> Unit,
    showReport: Boolean = true
) {
    Scaffold(
        floatingActionButton = {
            if (showReport) {
                ExtendedFloatingActionButton(onClick = onCreate) { Text("Report") }
            }
        }
    ) { padding ->
        if (state.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No complaints yet")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(state, key = { it.id }) { c ->
                    ComplaintRow(c) { onOpen(c.id) }
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun ComplaintRow(c: Complaint, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(c.title, fontWeight = FontWeight.SemiBold) },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(c.description)
                if (c.address.isNotBlank()) {
                    Text(c.address, style = MaterialTheme.typography.labelMedium)
                }
            }
        },
        trailingContent = { StatusChip(c.status) },
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp)
    )
}

@Composable
private fun StatusChip(status: ComplaintStatus) {
    val label = when (status) {
        ComplaintStatus.PENDING -> "Pending"
        ComplaintStatus.IN_PROGRESS -> "In Progress"
        ComplaintStatus.RESOLVED -> "Resolved"
    }
    val color = when (status) {
        ComplaintStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
        ComplaintStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiaryContainer
        ComplaintStatus.RESOLVED -> MaterialTheme.colorScheme.primaryContainer
    }
    Surface(color = color, shape = MaterialTheme.shapes.small) {
        Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

