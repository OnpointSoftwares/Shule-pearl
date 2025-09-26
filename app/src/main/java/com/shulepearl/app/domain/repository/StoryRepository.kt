package com.shulepearl.app.domain.repository

import com.shulepearl.app.domain.model.Story
import kotlinx.coroutines.flow.Flow

interface StoryRepository {
    suspend fun getStoriesForUser(userId: String): List<Story>
    suspend fun getStoryById(storyId: String): Story?
    suspend fun createStory(story: Story): Story
    suspend fun deleteStory(storyId: String): Boolean
    suspend fun markStoryAsViewed(storyId: String, viewerId: String): Boolean
    suspend fun getStoryViewers(storyId: String): List<String>
    suspend fun startLiveStream(story: Story): Story
    suspend fun endLiveStream(storyId: String): Boolean
    suspend fun updateLiveViewerCount(storyId: String, count: Int): Boolean
    fun observeLiveStories(): Flow<List<Story>>
    suspend fun getActiveStories(schoolId: String): List<Story>
    suspend fun getExpiredStories(userId: String): List<Story>
    suspend fun cleanupExpiredStories(): Boolean
}
