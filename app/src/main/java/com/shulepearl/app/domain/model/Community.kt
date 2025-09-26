package com.shulepearl.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Community(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val coverImageUrl: String = "",
    val schoolId: String = "",
    val classIds: List<String> = emptyList(), // Multiple classes can join
    val moderatorIds: List<String> = emptyList(), // Teacher IDs
    val memberIds: List<String> = emptyList(), // All members (parents, learners, teachers)
    val memberCount: Int = 0,
    val isPrivate: Boolean = true,
    val isPaid: Boolean = false,
    val subscriptionPrice: Double = 0.0, // In KES
    val category: CommunityCategory = CommunityCategory.GENERAL,
    val pinnedPosts: List<String> = emptyList(), // Post IDs
    val rules: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
) : Parcelable

enum class CommunityCategory {
    GENERAL,
    ACADEMIC,
    SPORTS,
    ARTS,
    EXAM_PREP,
    PARENT_TEACHER,
    ANNOUNCEMENTS,
    EVENTS,
    MARKETPLACE
}

@Parcelize
data class CommunityPost(
    val id: String = "",
    val communityId: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorProfileImageUrl: String = "",
    val title: String = "",
    val content: String = "",
    val mediaUrls: List<String> = emptyList(),
    val mediaType: MediaType = MediaType.IMAGE,
    val isPinned: Boolean = false,
    val isAnnouncement: Boolean = false,
    val likes: List<String> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val views: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable
