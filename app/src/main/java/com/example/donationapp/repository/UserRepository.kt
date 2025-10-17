package com.example.donationapp.repository

import com.example.donationapp.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val db = FirebaseFirestore.getInstance()

    // Читање на еден корисник по uid
    suspend fun getUser(uid: String): User? {
        return try {
            val snapshot = db.collection("users").document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // Додавање или ажурирање на корисник
    suspend fun saveUser(user: User) {
        try {
            db.collection("users").document(user.uid).set(user).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
