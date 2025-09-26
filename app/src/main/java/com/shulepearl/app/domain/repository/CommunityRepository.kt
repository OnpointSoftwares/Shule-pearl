package com.shulepearl.app.domain.repository

import com.shulepearl.app.domain.model.Community
import com.shulepearl.app.domain.model.CommunityCategory
import com.shulepearl.app.domain.model.CommunityPost
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {
    suspend fun getCommunitiesForSchool(schoolId: String): List<Community>
    suspend fun getCommunityById(communityId: String): Community?
    suspend fun getCommunitiesForUser(userId: String): List<Community>
    suspend fun createCommunity(community: Community): Community
    suspend fun updateCommunity(community: Community): Community
    suspend fun deleteCommunity(communityId: String): Boolean
    suspend fun joinCommunity(communityId: String, userId: String): Boolean
    suspend fun leaveCommunity(communityId: String, userId: String): Boolean
    suspend fun getCommunityMembers(communityId: String): List<String>
    suspend fun searchCommunities(query: String, schoolId: String): List<Community>
    suspend fun getCommunitiesByCategory(category: CommunityCategory, schoolId: String): List<Community>
    suspend fun addModerator(communityId: String, userId: String): Boolean
    suspend fun removeModerator(communityId: String, userId: String): Boolean
    suspend fun banUser(communityId: String, userId: String): Boolean
    suspend fun unbanUser(communityId: String, userId: String): Boolean
    suspend fun getCommunityPosts(communityId: String, lastPostId: String? = null): List<CommunityPost>
    suspend fun createCommunityPost(post: CommunityPost): CommunityPost
    suspend fun pinPost(communityId: String, postId: String): Boolean
    suspend fun unpinPost(communityId: String, postId: String): Boolean
    fun observeCommunity(communityId: String): Flow<Community?>
    suspend fun subscribeToPaidCommunity(communityId: String, userId: String, paymentId: String): Boolean
}
