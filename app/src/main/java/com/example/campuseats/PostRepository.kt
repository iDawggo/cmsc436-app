package com.example.campuseats

import com.google.firebase.database.FirebaseDatabase
import java.util.UUID

class PostRepository {
    private val databaseRef = FirebaseDatabase.getInstance().reference.child("campus_eats_posts")

    fun savePost(
        name: String,
        latitude: Double,
        longitude: Double,
        rating: Float,
        personalNotes: String,
        dateInMillis: Long,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val postId = databaseRef.push().key ?: UUID.randomUUID().toString()
        val postMap = mapOf(
            "id" to postId,
            "name" to name,
            "latitude" to latitude,
            "longitude" to longitude,
            "rating" to rating.toDouble(),
            "personalNotes" to personalNotes,
            "dateInMillis" to dateInMillis
        )

        databaseRef.child(postId).setValue(postMap)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }
}
