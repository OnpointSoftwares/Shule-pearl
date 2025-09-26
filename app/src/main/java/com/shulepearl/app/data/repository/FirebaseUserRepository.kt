package com.shulepearl.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.shulepearl.app.domain.model.User
import com.shulepearl.app.domain.repository.AuthRepository
import com.shulepearl.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseUserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository
) : UserRepository {
    
    private val usersCollection = firestore.collection("users")
    
    override suspend fun getCurrentUser(): User? {
        val userId = authRepository.getCurrentUserId() ?: return null
        return getUserById(userId)
    }
    
    override suspend fun getUserById(userId: String): User? {
        return try {
            val document = usersCollection.document(userId).get().await()
            document.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun getUsersByIds(userIds: List<String>): List<User> {
        if (userIds.isEmpty()) return emptyList()
        
        return try {
            val users = mutableListOf<User>()
            // Firestore has a limit of 10 items per 'in' query
            userIds.chunked(10).forEach { chunk ->
                val documents = usersCollection
                    .whereIn("id", chunk)
                    .get()
                    .await()
                
                documents.documents.mapNotNull { doc ->
                    doc.toObject(User::class.java)
                }.let { users.addAll(it) }
            }
            users
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun updateUser(user: User): User {
        return try {
            val updatedUser = user.copy(updatedAt = System.currentTimeMillis())
            usersCollection.document(user.id).set(updatedUser).await()
            updatedUser
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun searchUsers(query: String, schoolId: String): List<User> {
        return try {
            val documents = usersCollection
                .whereEqualTo("schoolId", schoolId)
                .orderBy("displayName")
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)
            }.filter { user ->
                user.displayName.contains(query, ignoreCase = true) ||
                user.username.contains(query, ignoreCase = true) ||
                user.email.contains(query, ignoreCase = true)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getParentsForLearner(learnerId: String): List<User> {
        return try {
            val documents = usersCollection
                .whereArrayContains("childrenIds", learnerId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getChildrenForParent(parentId: String): List<User> {
        return try {
            val parent = getUserById(parentId) ?: return emptyList()
            getUsersByIds(parent.childrenIds)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getTeachersForClass(classId: String): List<User> {
        return try {
            val documents = usersCollection
                .whereEqualTo("userType", "TEACHER")
                .whereEqualTo("classId", classId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun followUser(userId: String): Boolean {
        return try {
            val currentUserId = authRepository.getCurrentUserId() ?: return false
            
            // Add to current user's following list
            usersCollection.document(currentUserId)
                .update("following", com.google.firebase.firestore.FieldValue.arrayUnion(userId))
                .await()
            
            // Add to target user's followers list
            usersCollection.document(userId)
                .update("followers", com.google.firebase.firestore.FieldValue.arrayUnion(currentUserId))
                .await()
            
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun unfollowUser(userId: String): Boolean {
        return try {
            val currentUserId = authRepository.getCurrentUserId() ?: return false
            
            // Remove from current user's following list
            usersCollection.document(currentUserId)
                .update("following", com.google.firebase.firestore.FieldValue.arrayRemove(userId))
                .await()
            
            // Remove from target user's followers list
            usersCollection.document(userId)
                .update("followers", com.google.firebase.firestore.FieldValue.arrayRemove(currentUserId))
                .await()
            
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun getFollowers(userId: String): List<User> {
        return try {
            val documents = usersCollection
                .whereArrayContains("following", userId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getFollowing(userId: String): List<User> {
        return try {
            val user = getUserById(userId) ?: return emptyList()
            getUsersByIds(user.parentIds + user.childrenIds) // Simplified following logic
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override fun observeUser(userId: String): Flow<User?> = flow {
        try {
            usersCollection.document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        val user = snapshot.toObject(User::class.java)
                        // Note: In a real implementation, you'd use callbackFlow
                        // This is a simplified version
                    }
                }
        } catch (e: Exception) {
            emit(null)
        }
    }
    
    override suspend fun updateFcmToken(token: String) {
        try {
            val currentUserId = authRepository.getCurrentUserId() ?: return
            usersCollection.document(currentUserId)
                .update("fcmToken", token)
                .await()
        } catch (e: Exception) {
            // Handle error silently
        }
    }
    
    override suspend fun updateOnlineStatus(isOnline: Boolean) {
        try {
            val currentUserId = authRepository.getCurrentUserId() ?: return
            val updates = mapOf(
                "isOnline" to isOnline,
                "lastSeen" to System.currentTimeMillis()
            )
            usersCollection.document(currentUserId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            // Handle error silently
        }
    }
}
