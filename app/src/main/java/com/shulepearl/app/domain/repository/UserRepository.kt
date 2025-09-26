package com.shulepearl.app.domain.repository

import com.shulepearl.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getCurrentUser(): User?
    suspend fun getUserById(userId: String): User?
    suspend fun getUsersByIds(userIds: List<String>): List<User>
    suspend fun updateUser(user: User): User
    suspend fun searchUsers(query: String, schoolId: String): List<User>
    suspend fun getParentsForLearner(learnerId: String): List<User>
    suspend fun getChildrenForParent(parentId: String): List<User>
    suspend fun getTeachersForClass(classId: String): List<User>
    suspend fun followUser(userId: String): Boolean
    suspend fun unfollowUser(userId: String): Boolean
    suspend fun getFollowers(userId: String): List<User>
    suspend fun getFollowing(userId: String): List<User>
    fun observeUser(userId: String): Flow<User?>
    suspend fun updateFcmToken(token: String)
    suspend fun updateOnlineStatus(isOnline: Boolean)
}
