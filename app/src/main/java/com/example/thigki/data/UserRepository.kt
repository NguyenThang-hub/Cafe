package com.example.thigki.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    private val col get() = firestore.collection("users")

    fun observeProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val reg = col.document(uid).addSnapshotListener { snapshot, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }
            trySend(snapshot?.toUserProfile())
        }
        awaitClose { reg.remove() }
    }

    suspend fun updateProfile(profile: UserProfile) {
        col.document(profile.uid).set(profile.toFirestoreMap()).await()
    }

    suspend fun addPoints(uid: String, points: Int) {
        val ref = col.document(uid)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(ref)
            val currentPoints = snapshot.getLong("points") ?: 0L
            transaction.update(ref, "points", currentPoints + points)
        }.await()
    }

    suspend fun deductPoints(uid: String, points: Int): Boolean {
        val ref = col.document(uid)
        return firestore.runTransaction { transaction ->
            val snapshot = transaction.get(ref)
            val currentPoints = snapshot.getLong("points") ?: 0L
            if (currentPoints >= points) {
                transaction.update(ref, "points", currentPoints - points)
                true
            } else {
                false
            }
        }.await()
    }
}
