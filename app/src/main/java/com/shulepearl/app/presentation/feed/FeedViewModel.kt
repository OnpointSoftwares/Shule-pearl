package com.shulepearl.app.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.Post
import com.shulepearl.app.domain.model.Story
import com.shulepearl.app.domain.model.User
import com.shulepearl.app.domain.repository.PostRepository
import com.shulepearl.app.domain.repository.StoryRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val postRepository: PostRepository,
    private val storyRepository: StoryRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()
    
    fun loadFeed() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Load current user
                val currentUser = userRepository.getCurrentUser()
                
                // Load stories (pass empty string to get all stories, not just user's stories)
                val stories = storyRepository.getStoriesForUser("")
                println("Loaded ${stories.size} stories")
                
                // Load posts for feed
                val posts = postRepository.getFeedPosts(currentUser?.id ?: "")
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    currentUser = currentUser,
                    stories = stories,
                    posts = posts,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }
    
    fun refreshFeed() {
        loadFeed()
    }
    
    fun toggleLike(postId: String) {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                val updatedPost = postRepository.toggleLike(postId, currentUser.id)
                
                // Update the post in the current state
                val updatedPosts = _uiState.value.posts.map { post ->
                    if (post.id == postId) updatedPost else post
                }
                
                _uiState.value = _uiState.value.copy(posts = updatedPosts)
            } catch (e: Exception) {
                // Handle error - could show a snackbar
            }
        }
    }
    
    fun sharePost(postId: String) {
        viewModelScope.launch {
            try {
                postRepository.sharePost(postId)
                
                // Update share count in UI
                val updatedPosts = _uiState.value.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(shares = post.shares + 1)
                    } else post
                }
                
                _uiState.value = _uiState.value.copy(posts = updatedPosts)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun loadMorePosts() {
        if (_uiState.value.isLoadingMore) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                val lastPost = _uiState.value.posts.lastOrNull()
                
                val morePosts = postRepository.getFeedPosts(
                    userId = currentUser.id,
                    lastPostId = lastPost?.id
                )
                
                _uiState.value = _uiState.value.copy(
                    posts = _uiState.value.posts + morePosts,
                    isLoadingMore = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoadingMore = false)
            }
        }
    }
}

data class FeedUiState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentUser: User? = null,
    val posts: List<Post> = emptyList(),
    val stories: List<Story> = emptyList(),
    val error: String? = null
)
