package com.shulepearl.app.presentation.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.Story
import com.shulepearl.app.domain.repository.StoryRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateStoryViewModel @Inject constructor(
    private val storyRepository: StoryRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateStoryUiState())
    val uiState: StateFlow<CreateStoryUiState> = _uiState.asStateFlow()

    fun createStory(caption: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Please log in to create a story"
                    )
                    return@launch
                }

                val currentTime = System.currentTimeMillis()
                val story = Story(
                    id = "", // Will be set by repository
                    authorId = currentUser.id,
                    authorUsername = currentUser.username,
                    authorDisplayName = currentUser.displayName,
                    authorProfileImageUrl = currentUser.profileImageUrl,
                    mediaUrl = "", // For now, no media
                    caption = caption,
                    createdAt = currentTime,
                    expiresAt = currentTime + (24 * 60 * 60 * 1000), // 24 hours
                    viewers = emptyList(),
                    isLive = false,
                    liveViewerCount = 0
                )

                val createdStory = storyRepository.createStory(story)
                println("Story created successfully: ${createdStory.id}")

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isStoryCreated = true,
                    error = null
                )
            } catch (e: Exception) {
                println("Error creating story: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to create story"
                )
            }
        }
    }
}

data class CreateStoryUiState(
    val isLoading: Boolean = false,
    val isStoryCreated: Boolean = false,
    val error: String? = null
)
