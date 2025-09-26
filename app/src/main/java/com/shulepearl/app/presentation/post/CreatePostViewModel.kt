package com.shulepearl.app.presentation.post

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.Post
import com.shulepearl.app.domain.model.PrivacyLevel
import com.shulepearl.app.domain.repository.PostRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePostViewModel @Inject constructor(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreatePostUiState())
    val uiState: StateFlow<CreatePostUiState> = _uiState.asStateFlow()

    fun setSelectedMedia(mediaUris: List<Uri>) {
        _uiState.value = _uiState.value.copy(selectedMedia = mediaUris)
    }

    fun createPost(caption: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Please log in to create a post"
                    )
                    return@launch
                }

                val post = Post(
                    id = "", // Will be set by repository
                    authorId = currentUser.id,
                    authorUsername = currentUser.username,
                    authorDisplayName = currentUser.displayName,
                    authorProfileImageUrl = currentUser.profileImageUrl,
                    caption = caption,
                    mediaUrls = emptyList(), // For now, no media
                    privacyLevel = PrivacyLevel.PUBLIC,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                val createdPost = postRepository.createPost(post)
                println("Post created successfully: ${createdPost.id}")

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isPostCreated = true,
                    error = null
                )
            } catch (e: Exception) {
                println("Error creating post: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to create post"
                )
            }
        }
    }
}

data class CreatePostUiState(
    val isLoading: Boolean = false,
    val isPostCreated: Boolean = false,
    val selectedMedia: List<Uri> = emptyList(),
    val error: String? = null
)
