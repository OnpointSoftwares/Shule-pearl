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
class StoryViewerViewModel @Inject constructor(
    private val storyRepository: StoryRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoryViewerUiState())
    val uiState: StateFlow<StoryViewerUiState> = _uiState.asStateFlow()

    fun loadStory(storyId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val story = storyRepository.getStoryById(storyId)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    story = story,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load story"
                )
            }
        }
    }

    fun markAsViewed(storyId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                if (currentUser != null) {
                    storyRepository.markStoryAsViewed(storyId, currentUser.id)
                }
            } catch (e: Exception) {
                println("Error marking story as viewed: ${e.message}")
            }
        }
    }
}

data class StoryViewerUiState(
    val isLoading: Boolean = false,
    val story: Story? = null,
    val error: String? = null
)
