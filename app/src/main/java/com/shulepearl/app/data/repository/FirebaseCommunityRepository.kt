package com.shulepearl.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.shulepearl.app.domain.model.Community
import com.shulepearl.app.domain.model.CommunityCategory
import com.shulepearl.app.domain.model.CommunityPost
import com.shulepearl.app.domain.repository.CommunityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseCommunityRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : CommunityRepository {
    
    private val communitiesCollection = firestore.collection("communities")
    private val communityPostsCollection = firestore.collection("community_posts")
    
    override suspend fun getCommunitiesForSchool(schoolId: String): List<Community> {
        return try {
            val documents = communitiesCollection
                .whereEqualTo("schoolId", schoolId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Community::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getCommunityById(communityId: String): Community? {
        return try {
            val document = communitiesCollection.document(communityId).get().await()
            document.toObject(Community::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun createCommunity(community: Community): Community {
        return try {
            val newCommunity = community.copy(id = communitiesCollection.document().id)
            communitiesCollection.document(newCommunity.id).set(newCommunity).await()
            newCommunity
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun updateCommunity(community: Community): Community {
        return try {
            communitiesCollection.document(community.id).set(community).await()
            community
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun deleteCommunity(communityId: String): Boolean {
        return try {
            communitiesCollection.document(communityId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun joinCommunity(communityId: String, userId: String): Boolean {
        return try {
            // Implementation would update member list
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun leaveCommunity(communityId: String, userId: String): Boolean {
        return try {
            // Implementation would update member list
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun getCommunityMembers(communityId: String): List<String> {
        return try {
            val community = getCommunityById(communityId)
            community?.memberIds ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getCommunitiesForUser(userId: String): List<Community> {
        return try {
            val documents = communitiesCollection
                .whereArrayContains("memberIds", userId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Community::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getCommunitiesByCategory(category: CommunityCategory, schoolId: String): List<Community> {
        return try {
            val documents = communitiesCollection
                .whereEqualTo("schoolId", schoolId)
                .whereEqualTo("category", category.name)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Community::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun addModerator(communityId: String, userId: String): Boolean {
        return try {
            val communityRef = communitiesCollection.document(communityId)
            firestore.runTransaction { transaction ->
                val community = transaction.get(communityRef).toObject(Community::class.java)
                if (community != null && !community.moderatorIds.contains(userId)) {
                    val updatedModerators = community.moderatorIds + userId
                    transaction.update(communityRef, "moderatorIds", updatedModerators)
                }
            }.await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun removeModerator(communityId: String, userId: String): Boolean {
        return try {
            val communityRef = communitiesCollection.document(communityId)
            firestore.runTransaction { transaction ->
                val community = transaction.get(communityRef).toObject(Community::class.java)
                if (community != null && community.moderatorIds.contains(userId)) {
                    val updatedModerators = community.moderatorIds - userId
                    transaction.update(communityRef, "moderatorIds", updatedModerators)
                }
            }.await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun banUser(communityId: String, userId: String): Boolean {
        return try {
            val communityRef = communitiesCollection.document(communityId)
            firestore.runTransaction { transaction ->
                val community = transaction.get(communityRef).toObject(Community::class.java)
                if (community != null) {
                    // Remove user from members (banning removes membership)
                    val updatedMembers = community.memberIds - userId
                    transaction.update(communityRef, "memberIds", updatedMembers)
                }
            }.await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun unbanUser(communityId: String, userId: String): Boolean {
        return try {
            // For now, unbanning just allows the user to rejoin
            // In a full implementation, you'd maintain a separate banned users collection
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun getCommunityPosts(communityId: String, lastPostId: String?): List<CommunityPost> {
        return try {
            val documents = communityPostsCollection
                .whereEqualTo("communityId", communityId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(CommunityPost::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun createCommunityPost(post: CommunityPost): CommunityPost {
        return try {
            val newPost = post.copy(
                id = communityPostsCollection.document().id,
                createdAt = System.currentTimeMillis()
            )
            communityPostsCollection.document(newPost.id).set(newPost).await()
            newPost
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun pinPost(communityId: String, postId: String): Boolean {
        return try {
            communityPostsCollection.document(postId)
                .update("isPinned", true)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun unpinPost(communityId: String, postId: String): Boolean {
        return try {
            communityPostsCollection.document(postId)
                .update("isPinned", false)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun subscribeToPaidCommunity(communityId: String, userId: String, paymentId: String): Boolean {
        return try {
            // Implementation would handle payment verification and subscription
            joinCommunity(communityId, userId)
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun searchCommunities(query: String, schoolId: String): List<Community> {
        return try {
            val documents = communitiesCollection
                .whereEqualTo("schoolId", schoolId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                val community = doc.toObject(Community::class.java)?.copy(id = doc.id)
                if (community != null && 
                    (community.name.contains(query, ignoreCase = true) || 
                     community.description.contains(query, ignoreCase = true))) {
                    community
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override fun observeCommunity(communityId: String): Flow<Community?> = flow {
        emit(getCommunityById(communityId))
    }
}
