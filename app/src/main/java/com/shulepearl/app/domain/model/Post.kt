package com.shulepearl.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorProfileImageUrl: String = "",
    val caption: String = "",
    val captionTranslated: String = "", // Auto-translated version
    val mediaUrls: List<String> = emptyList(),
    val mediaType: MediaType = MediaType.IMAGE,
    val thumbnailUrl: String = "",
    val location: String = "",
    val taggedUserIds: List<String> = emptyList(),
    val taggedLearnerIds: List<String> = emptyList(), // Specific to school posts
    val schoolId: String = "",
    val classId: String = "",
    val communityId: String = "",
    val likes: List<String> = emptyList(), // User IDs who liked
    val comments: List<Comment> = emptyList(),
    val shares: Int = 0,
    val views: Int = 0,
    val isApproved: Boolean = false, // For learner posts
    val approvedBy: String = "", // Teacher/Admin ID
    val isHighlight: Boolean = false, // Featured post
    val isViewOnce: Boolean = false, // Disappears after viewing
    val expiresAt: Long = 0L, // For temporary posts
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val privacyLevel: PrivacyLevel = PrivacyLevel.SCHOOL_ONLY,
    val watermarkEnabled: Boolean = true,
    val aiGeneratedHighlights: List<String> = emptyList(), // AI-generated video highlights
    val engagementScore: Double = 0.0 // AI-calculated engagement
) : Parcelable

@Parcelize
data class Comment(
    val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorProfileImageUrl: String = "",
    val content: String = "",
    val contentTranslated: String = "",
    val parentCommentId: String = "", // For replies
    val likes: List<String> = emptyList(),
    val replies: List<Comment> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

enum class MediaType {
    IMAGE,
    VIDEO,
    CAROUSEL, // Multiple images/videos
    LIVE_STREAM,
    STORY
}

@Parcelize
data class Story(
    val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorProfileImageUrl: String = "",
    val mediaUrl: String = "",
    val mediaType: MediaType = MediaType.IMAGE,
    val caption: String = "",
    val viewers: List<String> = emptyList(), // User IDs who viewed
    val isLive: Boolean = false,
    val liveViewerCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 24 * 60 * 60 * 1000, // 24 hours
    val schoolId: String = "",
    val classId: String = ""
) : Parcelable
