package com.example.campuseats

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.AuthResult
import com.google.firebase.database.FirebaseDatabase
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import androidx.core.content.edit

class Model {

    companion object {
        private var auth: FirebaseAuth = FirebaseAuth.getInstance()
        private var firebase: FirebaseDatabase = FirebaseDatabase.getInstance()

        fun login(email: String, password: String, listener: OnCompleteListener<AuthResult>) {
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener)
        }

        fun register(email: String, password: String, listener: OnCompleteListener<AuthResult>) {
            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener)
        }

        fun getUserID(): String {
            return auth.currentUser?.uid ?: ""
        }

        fun getUserEmail(): String {
            return auth.currentUser?.email ?: ""
        }

        fun logout() {
            auth.signOut()
        }

        /* Local Persistent Data -- Settings */
        private const val PREFS_NAME = "campuseats_settings"
        private const val SETTING_DARK = "dark_mode"
        private const val SETTING_SOUND = "sound_on"
        private lateinit var prefs: SharedPreferences

        fun init(context: Context) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }

        fun isDarkMode(): Boolean = prefs.getBoolean(SETTING_DARK, false)
        fun setDarkMode(enabled: Boolean) {
            prefs.edit { putBoolean(SETTING_DARK, enabled) }
            applyDarkSetting()
        }

        fun applyDarkSetting() {
            AppCompatDelegate.setDefaultNightMode(
                if (isDarkMode()) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        fun isSoundOn(): Boolean = prefs.getBoolean(SETTING_SOUND, true)
        fun setSoundOn(enabled: Boolean) {
            prefs.edit { putBoolean(SETTING_SOUND, enabled) }
        }

        /* Remote Persistent Data -- Posts */
        private val postsReference = firebase.reference.child("campus_eats_posts")
        private var postQuery: Query? = null
        private var postListener: ValueEventListener? = null

        fun listenToPosts(onChange: (List<PlacePost>) -> Unit, onError: (String) -> Unit) {
            stopListeningToPosts()
            val query = postsReference.orderByChild("userId").equalTo(getUserID())
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val posts = snapshot.children
                        .mapNotNull { toPost(it) }
                        .sortedWith(
                            compareByDescending<PlacePost> { it.rating }
                                .thenByDescending { it.dateInMillis }
                        )
                    onChange(posts)
                }
                override fun onCancelled(error: DatabaseError) {
                    onError(error.message)
                }
            }
            query.addValueEventListener(listener)
            postQuery = query
            postListener = listener
        }

        fun stopListeningToPosts() {
            val query = postQuery
            val listener = postListener
            if (query != null && listener != null) query.removeEventListener(listener)
            postQuery = null
            postListener = null
        }

        fun savePost(name: String, latitude: Double, longitude: Double, rating: Float,
                    personalNotes: String, dateInMillis: Long, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
            val postId = postsReference.push().key ?: return
            val post = mapOf(
                "id" to postId,
                "name" to name,
                "latitude" to latitude,
                "longitude" to longitude,
                "rating" to rating.toDouble(),
                "personalNotes" to personalNotes,
                "dateInMillis" to dateInMillis,
                "userId" to getUserID(),
                "username" to getUserEmail()
            )
            postsReference.child(postId).setValue(post)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { e -> onFailure(e) }
        }

        private fun toPost(snapshot: DataSnapshot): PlacePost? {
            val name = snapshot.child("name").getValue(String::class.java) ?: return null
            return PlacePost(
                id = snapshot.key ?: "",
                name = name,
                latitude = snapshot.child("latitude").getValue(Double::class.java) ?: 0.0,
                longitude = snapshot.child("longitude").getValue(Double::class.java) ?: 0.0,
                rating = (snapshot.child("rating").getValue(Double::class.java) ?: 0.0).toFloat(),
                personalNotes = snapshot.child("personalNotes").getValue(String::class.java) ?: "",
                dateInMillis = snapshot.child("dateInMillis").getValue(Long::class.java) ?: 0L
            )
        }
    }
}