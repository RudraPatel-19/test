package com.example.data.repository

import com.example.data.model.User
import com.example.data.model.Role
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

interface LeaderboardRepository {
    fun getLeaderboard(): Flow<List<User>>
}

class FirestoreLeaderboardRepository @Inject constructor() : LeaderboardRepository {
    override fun getLeaderboard(): Flow<List<User>> = callbackFlow {
        try {
            val db = FirebaseFirestore.getInstance()
            val listener = db.collection("users")
                .orderBy("impactScore", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val users = snapshot.documents.mapNotNull { doc ->
                            try {
                                User(
                                    id = doc.id,
                                    name = doc.getString("name") ?: "Citizen",
                                    impactScore = doc.getLong("impactScore")?.toInt() ?: 0,
                                    credits = doc.getLong("credits")?.toInt() ?: 0,
                                    role = Role.CITIZEN
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(users)
                    }
                }
            awaitClose { listener.remove() }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Firebase not initialized, fallback to mock data
            val mockUsers = listOf(
                User(id = "1", name = "Jane Doe", impactScore = 120, credits = 2400),
                User(id = "2", name = "Alice Smith", impactScore = 95, credits = 1900),
                User(id = "3", name = "You (Citizen)", impactScore = 76, credits = 1520),
                User(id = "4", name = "Bob Jones", impactScore = 50, credits = 1000),
                User(id = "5", name = "Charlie Brown", impactScore = 30, credits = 600)
            ).sortedByDescending { it.impactScore }
            trySend(mockUsers)
            awaitClose { }
        }
    }
}
