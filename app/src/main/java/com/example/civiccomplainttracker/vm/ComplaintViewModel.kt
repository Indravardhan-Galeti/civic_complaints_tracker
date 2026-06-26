package com.example.civiccomplainttracker.vm

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civiccomplainttracker.model.Complaint
import com.example.civiccomplainttracker.model.ComplaintStatus
import com.example.civiccomplainttracker.repo.ComplaintRepository
import com.example.civiccomplainttracker.repo.FirebaseComplaintRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.util.Log

class ComplaintViewModel(
    private val repo: ComplaintRepository = FirebaseComplaintRepository()
) : ViewModel() {

    val listState: StateFlow<List<Complaint>> = repo.streamComplaints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun observeComplaint(id: String) = repo.getComplaint(id)

    fun refresh() { /* Firestore stream updates automatically */ }

    fun submit(req: SubmitRequest, onResult: (Boolean, String?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                repo.submit(
                    title = req.title,
                    description = req.description,
                    address = req.address,
                    lat = req.lat,
                    lng = req.lng,
                    photo = req.photo
                )
                Log.d("ComplaintViewModel", "Complaint submitted successfully")
                onResult(true, null)
            } catch (e: Exception) {
                Log.e("ComplaintViewModel", "Error submitting complaint", e)
                onResult(false, e.message ?: "Failed to submit complaint")
            }
        }
    }

    fun updateStatus(id: String, status: ComplaintStatus) {
        viewModelScope.launch { repo.updateStatus(id, status) }
    }
}

data class SubmitRequest(
    val title: String,
    val description: String,
    val address: String,
    val lat: Double?,
    val lng: Double?,
    val photo: Uri?
)

