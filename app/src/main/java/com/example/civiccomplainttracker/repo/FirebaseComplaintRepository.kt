package com.example.civiccomplainttracker.repo

import android.net.Uri
import com.example.civiccomplainttracker.model.Complaint
import com.example.civiccomplainttracker.model.ComplaintStatus
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import android.util.Log

class FirebaseComplaintRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : ComplaintRepository {

    private val col = db.collection("complaints")

    override fun streamComplaints(): Flow<List<Complaint>> = callbackFlow {
        val reg = col.orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.e("FirebaseRepo", "Error listening to complaints: ${err.message}", err)
                    trySend(emptyList()).isSuccess
                    return@addSnapshotListener
                }
                val items = snap?.documents?.mapNotNull { d ->
                    try {
                        val data = d.data ?: return@mapNotNull null
                        Complaint(
                            id = d.id,
                            title = data["title"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            address = data["address"] as? String ?: "",
                            status = (data["status"] as? String)?.let { 
                                ComplaintStatus.valueOf(it) 
                            } ?: ComplaintStatus.PENDING,
                            latitude = data["latitude"] as? Double,
                            longitude = data["longitude"] as? Double,
                            photoUrl = data["photoUrl"] as? String,
                            createdAt = data["createdAt"] as? Timestamp ?: Timestamp.now()
                        )
                } catch (e: Exception) {
                    Log.e("FirebaseRepo", "Error parsing complaint ${d.id}: ${e.message}", e)
                    null
                }
            } ?: emptyList()
            Log.d("FirebaseRepo", "Streamed ${items.size} complaints")
            trySend(items).isSuccess
            }
        awaitClose { reg.remove() }
    }

    override fun getComplaint(id: String): Flow<Complaint?> = callbackFlow {
        val reg = col.document(id).addSnapshotListener { d, err ->
            if (err != null) {
                Log.e("FirebaseRepo", "Error getting complaint $id: ${err.message}", err)
                trySend(null).isSuccess
                return@addSnapshotListener
            }
            val item = d?.let { doc ->
                try {
                    val data = doc.data ?: return@let null
                    Complaint(
                        id = doc.id,
                        title = data["title"] as? String ?: "",
                        description = data["description"] as? String ?: "",
                        address = data["address"] as? String ?: "",
                        status = (data["status"] as? String)?.let { 
                            ComplaintStatus.valueOf(it) 
                        } ?: ComplaintStatus.PENDING,
                        latitude = data["latitude"] as? Double,
                        longitude = data["longitude"] as? Double,
                        photoUrl = data["photoUrl"] as? String,
                        createdAt = data["createdAt"] as? Timestamp ?: Timestamp.now()
                    )
                } catch (e: Exception) {
                    Log.e("FirebaseRepo", "Error parsing complaint $id: ${e.message}", e)
                    null
                }
            }
            trySend(item).isSuccess
        }
        awaitClose { reg.remove() }
    }

    override suspend fun submit(
        title: String,
        description: String,
        address: String,
        lat: Double?,
        lng: Double?,
        photo: Uri?
    ) {
        try {
            Log.d("FirebaseRepo", "Starting complaint submission...")
            Log.d("FirebaseRepo", "Title: $title, Description: $description, Address: $address")
            
            var photoUrl: String? = null
            if (photo != null) {
                try {
                    Log.d("FirebaseRepo", "Uploading photo...")
                    val filename = "complaint_photos/${UUID.randomUUID()}.jpg"
                    Log.d("FirebaseRepo", "Photo path: $filename")
                    val ref = storage.reference.child(filename)
                    Log.d("FirebaseRepo", "Starting file upload...")
                    ref.putFile(photo).addOnProgressListener { 
                        val progress = (100.0 * it.bytesTransferred) / it.totalByteCount
                        Log.d("FirebaseRepo", "Upload progress: ${String.format("%.1f", progress)}%")
                    }.await()
                    Log.d("FirebaseRepo", "File upload complete, getting download URL...")
                    photoUrl = ref.downloadUrl.await().toString()
                    Log.d("FirebaseRepo", "Photo uploaded successfully. URL: $photoUrl")
                } catch (e: Exception) {
                    Log.e("FirebaseRepo", "Error uploading photo: ${e.message}", e)
                    // Continue without photo if upload fails
                }
            } else {
                Log.d("FirebaseRepo", "No photo to upload")
            }
            
            val data = hashMapOf(
                "title" to title,
                "description" to description,
                "address" to address,
                "status" to ComplaintStatus.PENDING.name,
                "latitude" to lat,
                "longitude" to lng,
                "photoUrl" to photoUrl,
                "createdAt" to Timestamp.now()
            )
            
            Log.d("FirebaseRepo", "Saving complaint to Firestore...")
            Log.d("FirebaseRepo", "Data: $data")
            
            try {
                val result = col.add(data).addOnSuccessListener {
                    Log.d("FirebaseRepo", "Complaint saved with ID: ${it.id}")
                }.addOnFailureListener { e ->
                    Log.e("FirebaseRepo", "Error saving complaint: ${e.message}", e)
                }.await()
                
                Log.d("FirebaseRepo", "Complaint saved successfully with ID: ${result.id}")
            } catch (e: Exception) {
                Log.e("FirebaseRepo", "Error in Firestore operation: ${e.message}", e)
                throw e
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Unexpected error in submit: ${e.message}", e)
            throw e
        }
    }

    override suspend fun updateStatus(id: String, status: ComplaintStatus) {
        col.document(id).update("status", status.name).await()
    }
}

