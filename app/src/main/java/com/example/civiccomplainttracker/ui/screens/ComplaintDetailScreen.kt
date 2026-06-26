package com.example.civiccomplainttracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.civiccomplainttracker.model.Complaint
import com.example.civiccomplainttracker.model.ComplaintStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintDetailScreen(
    complaint: Complaint?,
    onBack: () -> Unit,
    onUpdateStatus: (ComplaintStatus) -> Unit,
    isAdmin: Boolean
) {
    Scaffold(topBar = { 
        TopAppBar(
            title = { Text("Complaint Details") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )
    }) { padding ->
        if (complaint == null) {
            Box(Modifier.fillMaxSize().padding(padding)) { Text("Loading...") }
            return@Scaffold
        }
        val options = ComplaintStatus.values().toList()

        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(complaint.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(complaint.description)
            if (complaint.address.isNotBlank()) {
                Text("Address: ${complaint.address}")
            }
            if (complaint.photoUrl != null) {
                AsyncImage(model = complaint.photoUrl, contentDescription = null, modifier = Modifier.fillMaxWidth().height(200.dp))
            }
            Text("Status:")
            if (isAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { s ->
                        FilterChip(
                            selected = s == complaint.status,
                            onClick = { onUpdateStatus(s) },
                            label = { Text(s.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            } else {
                AssistChip(
                    onClick = {},
                    label = { Text(complaint.status.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }) },
                    enabled = false
                )
            }
        }
    }
}

