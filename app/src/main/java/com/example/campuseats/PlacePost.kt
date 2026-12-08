package com.example.campuseats

import org.json.JSONObject

data class PlacePost(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Float,
    val personalNotes: String,
    val dateInMillis: Long
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("name", name)
            put("latitude", latitude)
            put("longitude", longitude)
            put("rating", rating.toDouble())
            put("personalNotes", personalNotes)
            put("dateInMillis", dateInMillis)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): PlacePost {
            return PlacePost(
                id = json.optString("id", ""),
                name = json.optString("name", "Unknown Place"),
                latitude = json.optDouble("latitude", 0.0),
                longitude = json.optDouble("longitude", 0.0),
                rating = json.optDouble("rating", 0.0).toFloat(),
                personalNotes = json.optString("personalNotes", ""),
                dateInMillis = json.optLong("dateInMillis", System.currentTimeMillis())
            )
        }
    }
}
