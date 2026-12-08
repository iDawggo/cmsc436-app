package com.example.campuseats

import com.google.firebase.firestore.FirebaseFirestore

class PostRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("campus_eats_posts")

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
        val postMap = hashMapOf(
            "name" to name,
            "latitude" to latitude,
            "longitude" to longitude,
            "rating" to rating.toDouble(),
            "personalNotes" to personalNotes,
            "dateInMillis" to dateInMillis
        )

        collection.add(postMap)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }
}
