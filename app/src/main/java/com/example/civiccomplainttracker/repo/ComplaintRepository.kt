package com.example.civiccomplainttracker.repo

import android.net.Uri
import com.example.civiccomplainttracker.model.Complaint
import com.example.civiccomplainttracker.model.ComplaintStatus
import kotlinx.coroutines.flow.Flow

interface ComplaintRepository {
    fun streamComplaints(): Flow<List<Complaint>>
    fun getComplaint(id: String): Flow<Complaint?>
    suspend fun submit(
        title: String,
        description: String,
        address: String,
        lat: Double?,
        lng: Double?,
        photo: Uri?
    )
    suspend fun updateStatus(id: String, status: ComplaintStatus)
}
