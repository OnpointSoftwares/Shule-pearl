package com.shulepearl.app.presentation.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.Comment
import com.shulepearl.app.domain.model.Post
import com.shulepearl.app.domain.repository.PostRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostDetailUiState())
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    fun loadPost(postId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val currentUser = userRepository.getCurrentUser()
                val post = postRepository.getPostById(postId)
                val comments = postRepository.getComments(postId)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    post = post,
                    comments = comments,
                    currentUserId = currentUser?.id ?: "",
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load post"
                )
            }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser != null) {
                    postRepository.toggleLike(postId, currentUser.id)
                    // Reload post to get updated like count
                    loadPost(postId)
                }
            } catch (e: Exception) {
                println("Error toggling like: ${e.message}")
            }
        }
    }

    fun sharePost(postId: String) {
        viewModelScope.launch {
            try {
                // TODO: Implement share functionality
                println("Sharing post: $postId")
            } catch (e: Exception) {
                println("Error sharing post: ${e.message}")
            }
        }
    }

    fun addComment(postId: String, content: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser != null) {
                    val comment = Comment(
                        id = "", // Will be set by repository
                        postId = postId,
                        authorId = currentUser.id,
                        authorUsername = currentUser.username,
                        authorDisplayName = currentUser.displayName,
                        authorProfileImageUrl = currentUser.profileImageUrl,
                        content = content,
                        createdAt = System.currentTimeMillis()
                    )
                    
                    postRepository.addComment(comment)
                    // Reload comments
                    loadPost(postId)
                }
            } catch (e: Exception) {
                println("Error adding comment: ${e.message}")
            }
        }
    }
}

data class PostDetailUiState(
    val isLoading: Boolean = false,
    val post: Post? = null,
    val comments: List<Comment> = emptyList(),
    val currentUserId: String = "",
    val error: String? = null
)
