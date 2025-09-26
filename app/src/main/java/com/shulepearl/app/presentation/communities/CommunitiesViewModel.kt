package com.shulepearl.app.presentation.communities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.Community
import com.shulepearl.app.domain.model.CommunityCategory
import com.shulepearl.app.domain.repository.CommunityRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunitiesViewModel @Inject constructor(
    private val communityRepository: CommunityRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CommunitiesUiState())
    val uiState: StateFlow<CommunitiesUiState> = _uiState.asStateFlow()
    
    private var allCommunities: List<Community> = emptyList()
    
    fun loadCommunities() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val currentUser = userRepository.getCurrentUser()
                val communities = communityRepository.getCommunitiesForSchool(
                    schoolId = currentUser?.schoolId ?: ""
                )
                
                allCommunities = communities
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    communities = communities,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load communities"
                )
            }
        }
    }
    
    fun searchCommunities(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(communities = allCommunities)
            return
        }
        
        val filteredCommunities = allCommunities.filter { community ->
            community.name.contains(query, ignoreCase = true) ||
            community.description.contains(query, ignoreCase = true) ||
            community.tags.any { it.contains(query, ignoreCase = true) }
        }
        
        _uiState.value = _uiState.value.copy(communities = filteredCommunities)
    }
    
    fun filterByCategory(category: CommunityCategory?) {
        val filteredCommunities = if (category == null) {
            allCommunities
        } else {
            allCommunities.filter { it.category == category }
        }
        
        _uiState.value = _uiState.value.copy(communities = filteredCommunities)
    }
    
    fun joinCommunity(communityId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser() ?: return@launch
                val success = communityRepository.joinCommunity(communityId, currentUser.id)
                
                if (success) {
                    // Update the community in the list
                    val updatedCommunities = _uiState.value.communities.map { community ->
                        if (community.id == communityId) {
                            community.copy(
                                memberIds = community.memberIds + currentUser.id,
                                memberCount = community.memberCount + 1
                            )
                        } else community
                    }
                    
                    _uiState.value = _uiState.value.copy(communities = updatedCommunities)
                }
            } catch (e: Exception) {
                // Handle error - could show a snackbar
            }
        }
    }
    
    fun createCommunity(community: Community) {
        viewModelScope.launch {
            try {
                val createdCommunity = communityRepository.createCommunity(community)
                val updatedCommunities = listOf(createdCommunity) + _uiState.value.communities
                
                allCommunities = updatedCommunities
                _uiState.value = _uiState.value.copy(communities = updatedCommunities)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to create community"
                )
            }
        }
    }
}

data class CommunitiesUiState(
    val isLoading: Boolean = false,
    val communities: List<Community> = emptyList(),
    val error: String? = null
)
