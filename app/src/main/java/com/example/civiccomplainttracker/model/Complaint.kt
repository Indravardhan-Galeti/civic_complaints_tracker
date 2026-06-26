package com.example.civiccomplainttracker.model

import com.google.firebase.Timestamp

enum class ComplaintStatus { PENDING, IN_PROGRESS, RESOLVED }

data class Complaint(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val address: String = "",
    val status: ComplaintStatus = ComplaintStatus.PENDING,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now()
)
