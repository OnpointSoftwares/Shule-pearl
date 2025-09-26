package com.shulepearl.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.shulepearl.app.domain.model.Story
import com.shulepearl.app.domain.repository.StoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseStoryRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : StoryRepository {
    
    private val storiesCollection = firestore.collection("stories")
    
    override suspend fun getStoriesForUser(userId: String): List<Story> {
        return try {
            val documents = storiesCollection
                .limit(20)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                try {
                    doc.toObject(Story::class.java)?.copy(id = doc.id)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            println("Error fetching stories: ${e.message}")
            emptyList()
        }
    }
    
    override suspend fun getStoryById(storyId: String): Story? {
        return try {
            val document = storiesCollection.document(storyId).get().await()
            document.toObject(Story::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun createStory(story: Story): Story {
        return try {
            val newStory = story.copy(
                id = storiesCollection.document().id,
                createdAt = System.currentTimeMillis(),
                expiresAt = System.currentTimeMillis() + 24 * 60 * 60 * 1000 // 24 hours
            )
            storiesCollection.document(newStory.id).set(newStory).await()
            newStory
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun deleteStory(storyId: String): Boolean {
        return try {
            storiesCollection.document(storyId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun markStoryAsViewed(storyId: String, viewerId: String): Boolean {
        return try {
            // Implementation would update viewers list
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun getStoryViewers(storyId: String): List<String> {
        return try {
            val story = getStoryById(storyId)
            story?.viewers ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun startLiveStream(story: Story): Story {
        return try {
            val liveStory = story.copy(isLive = true)
            createStory(liveStory)
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun endLiveStream(storyId: String): Boolean {
        return try {
            val storyRef = storiesCollection.document(storyId)
            storyRef.update("isLive", false).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun updateLiveViewerCount(storyId: String, count: Int): Boolean {
        return try {
            val storyRef = storiesCollection.document(storyId)
            storyRef.update("liveViewerCount", count).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override fun observeLiveStories(): Flow<List<Story>> = flow {
        emit(emptyList()) // Simplified implementation
    }
    
    override suspend fun getActiveStories(schoolId: String): List<Story> {
        return try {
            val documents = storiesCollection
                .whereEqualTo("schoolId", schoolId)
                .limit(20)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Story::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getExpiredStories(userId: String): List<Story> {
        return try {
            val documents = storiesCollection
                .whereEqualTo("authorId", userId)
                .limit(20)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Story::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun cleanupExpiredStories(): Boolean {
        return try {
            // Implementation would delete expired stories
            true
        } catch (e: Exception) {
            false
        }
    }
}
