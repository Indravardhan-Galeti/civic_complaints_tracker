package com.example.civiccomplainttracker.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.CameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.example.civiccomplainttracker.vm.SubmitRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportComplaintScreen(
    onSubmit: (SubmitRequest, (Boolean, String?) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var photo: Uri? by remember { mutableStateOf(null) }
    var marker by remember { mutableStateOf<LatLng?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        photo = it
    }

    val cameraPositionState: CameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(28.6139, 77.2090), 10f)
    }

    Scaffold(topBar = { 
        TopAppBar(
            title = { Text("Report Complaint") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )
    }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(if (photo == null) "Attach Photo" else "Change Photo") }
                if (photo != null) Text("Selected")
            }
            Spacer(Modifier.height(12.dp))
            Text("Tap on map to set location", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                GoogleMap(
                    cameraPositionState = cameraPositionState,
                    onMapClick = { marker = it }
                ) {
                    marker?.let { Marker(state = MarkerState(position = it)) }
                }
            }
            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (isSubmitting) return@Button
                    isSubmitting = true
                    errorMessage = null
                    onSubmit(
                        SubmitRequest(
                            title = title,
                            description = desc,
                            address = address,
                            lat = marker?.latitude,
                            lng = marker?.longitude,
                            photo = photo
                        )
                    ) { success, error ->
                        isSubmitting = false
                        if (success) {
                            onBack()
                        } else {
                            errorMessage = error ?: "Failed to submit complaint"
                        }
                    }
                },
                enabled = title.isNotBlank() && desc.isNotBlank() && !isSubmitting
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (isSubmitting) "Submitting..." else "Submit")
                }
            }
        }
    }
}

