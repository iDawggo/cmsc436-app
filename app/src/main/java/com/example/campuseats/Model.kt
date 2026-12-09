package com.example.campuseats

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.AuthResult
import com.google.firebase.database.FirebaseDatabase
import com.google.android.gms.tasks.OnCompleteListener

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

        fun logout() {
            auth.signOut()
        }
    }
}