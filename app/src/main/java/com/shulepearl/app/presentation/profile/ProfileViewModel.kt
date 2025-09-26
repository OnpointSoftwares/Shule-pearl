package com.shulepearl.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.Post
import com.shulepearl.app.domain.model.User
import com.shulepearl.app.domain.repository.PostRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    fun loadProfile(userId: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val user = if (userId != null) {
                    userRepository.getUserById(userId)
                } else {
                    userRepository.getCurrentUser()
                }
                
                if (user != null) {
                    println("Loading posts for user: ${user.displayName} (ID: ${user.id})")
                    // Load user's posts
                    val posts = try {
                        val userPosts = postRepository.getPostsByUser(user.id)
                        if (userPosts.isEmpty()) {
                            println("No posts found for user ${user.id}, this might be expected if no posts have been created yet")
                        }
                        userPosts
                    } catch (e: Exception) {
                        println("Error loading posts: ${e.message}")
                        e.printStackTrace()
                        emptyList()
                    }
                    println("Loaded ${posts.size} posts for user ${user.displayName}")
                    
                    // Load followers/following counts
                    val followers = try {
                        userRepository.getFollowers(user.id)
                    } catch (e: Exception) {
                        println("Error loading followers: ${e.message}")
                        emptyList()
                    }
                    val following = try {
                        userRepository.getFollowing(user.id)
                    } catch (e: Exception) {
                        println("Error loading following: ${e.message}")
                        emptyList()
                    }
                    
                    // Load achievements (mock data for now)
                    val achievements = generateAchievements(user, posts)
                    
                    // Load analytics (for parents)
                    val analytics = if (user.userType == com.shulepearl.app.domain.model.UserType.PARENT) {
                        generateAnalytics(user)
                    } else {
                        emptyMap()
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        user = user,
                        posts = posts,
                        followersCount = followers.size,
                        followingCount = following.size,
                        achievements = achievements,
                        analytics = analytics,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "User not found"
                    )
                }
            } catch (e: Exception) {
                println("Error in loadProfile: ${e.message}")
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load profile"
                )
            }
        }
    }
    
    fun toggleFollow() {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.user ?: return@launch
                val isFollowing = _uiState.value.isFollowing
                
                val success = if (isFollowing) {
                    userRepository.unfollowUser(currentUser.id)
                } else {
                    userRepository.followUser(currentUser.id)
                }
                
                if (success) {
                    _uiState.value = _uiState.value.copy(
                        isFollowing = !isFollowing,
                        followersCount = if (isFollowing) {
                            _uiState.value.followersCount - 1
                        } else {
                            _uiState.value.followersCount + 1
                        }
                    )
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun updateProfile(user: User) {
        viewModelScope.launch {
            try {
                val updatedUser = userRepository.updateUser(user)
                _uiState.value = _uiState.value.copy(user = updatedUser)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to update profile"
                )
            }
        }
    }
    
    fun refreshProfile() {
        val userId = _uiState.value.user?.id
        loadProfile(userId)
    }
    
    private fun generateAchievements(user: User, posts: List<Post>): List<String> {
        val achievements = mutableListOf<String>()
        
        // Post-based achievements
        when {
            posts.size >= 50 -> achievements.add("🌟 Content Creator - 50+ posts shared")
            posts.size >= 20 -> achievements.add("📸 Active Sharer - 20+ posts shared")
            posts.size >= 5 -> achievements.add("🎯 Getting Started - 5+ posts shared")
        }
        
        // Engagement achievements
        val totalLikes = posts.sumOf { it.likes.size }
        when {
            totalLikes >= 500 -> achievements.add("❤️ Community Favorite - 500+ likes received")
            totalLikes >= 100 -> achievements.add("👍 Well Liked - 100+ likes received")
            totalLikes >= 25 -> achievements.add("💫 Rising Star - 25+ likes received")
        }
        
        // User type specific achievements
        when (user.userType) {
            com.shulepearl.app.domain.model.UserType.LEARNER -> {
                achievements.add("🎓 Student Explorer")
                if (posts.any { it.isApproved }) {
                    achievements.add("✅ Approved Content Creator")
                }
            }
            com.shulepearl.app.domain.model.UserType.PARENT -> {
                achievements.add("👨‍👩‍👧‍👦 Caring Parent")
                if (user.childrenIds.isNotEmpty()) {
                    achievements.add("🔗 Connected Family - ${user.childrenIds.size} children linked")
                }
            }
            com.shulepearl.app.domain.model.UserType.TEACHER -> {
                achievements.add("👩‍🏫 Educator")
                if (posts.any { it.isHighlight }) {
                    achievements.add("⭐ Featured Educator")
                }
            }
            com.shulepearl.app.domain.model.UserType.ADMIN -> {
                achievements.add("🛡️ School Administrator")
            }
        }
        
        // Time-based achievements
        val accountAge = System.currentTimeMillis() - user.createdAt
        val daysOld = accountAge / (24 * 60 * 60 * 1000)
        when {
            daysOld >= 365 -> achievements.add("🎂 Veteran Member - 1+ year")
            daysOld >= 90 -> achievements.add("🌱 Growing Member - 3+ months")
            daysOld >= 30 -> achievements.add("🌿 New Member - 1+ month")
        }
        
        return achievements
    }
    
    private suspend fun generateAnalytics(user: User): Map<String, Any> {
        val analytics = mutableMapOf<String, Any>()
        
        try {
            // Get children's activity data
            val children = userRepository.getUsersByIds(user.childrenIds)
            
            if (children.isNotEmpty()) {
                // Calculate engagement metrics
                var totalPosts = 0
                var totalLikes = 0
                var totalComments = 0
                
                for (child in children) {
                    val childPosts = postRepository.getPostsByUser(child.id)
                    totalPosts += childPosts.size
                    totalLikes += childPosts.sumOf { it.likes.size }
                    totalComments += childPosts.sumOf { it.comments.size }
                }
                
                analytics["Total Posts"] = totalPosts
                analytics["Total Likes Received"] = totalLikes
                analytics["Total Comments"] = totalComments
                analytics["Average Engagement"] = if (totalPosts > 0) {
                    String.format("%.1f", (totalLikes + totalComments).toDouble() / totalPosts)
                } else "0"
                
                // Activity percentage (mock calculation)
                analytics["Class Activity %"] = "${(75..95).random()}%"
                analytics["Weekly Posts"] = "${(2..8).random()}"
                analytics["Response Rate"] = "${(80..98).random()}%"
            }
        } catch (e: Exception) {
            // Handle error silently for analytics
        }
        
        return analytics
    }
}

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val posts: List<Post> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowing: Boolean = false,
    val achievements: List<String> = emptyList(),
    val analytics: Map<String, Any> = emptyMap(),
    val error: String? = null
)
