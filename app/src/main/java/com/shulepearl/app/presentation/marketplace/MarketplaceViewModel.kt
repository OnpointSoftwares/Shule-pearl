package com.shulepearl.app.presentation.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shulepearl.app.domain.model.MarketplaceCategory
import com.shulepearl.app.domain.model.MarketplaceListing
import com.shulepearl.app.domain.repository.MarketplaceRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MarketplaceViewModel @Inject constructor(
    private val marketplaceRepository: MarketplaceRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MarketplaceUiState())
    val uiState: StateFlow<MarketplaceUiState> = _uiState.asStateFlow()
    
    private var allListings: List<MarketplaceListing> = emptyList()
    
    fun loadListings() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val currentUser = userRepository.getCurrentUser()
                val listings = marketplaceRepository.getListingsForSchool(
                    schoolId = currentUser?.schoolId ?: ""
                )
                
                allListings = listings
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    listings = listings,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load listings"
                )
            }
        }
    }
    
    fun searchListings(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(listings = allListings)
            return
        }
        
        val filteredListings = allListings.filter { listing ->
            listing.title.contains(query, ignoreCase = true) ||
            listing.description.contains(query, ignoreCase = true) ||
            listing.subjects.any { it.contains(query, ignoreCase = true) } ||
            listing.tags.any { it.contains(query, ignoreCase = true) }
        }
        
        _uiState.value = _uiState.value.copy(listings = filteredListings)
    }
    
    fun filterByCategory(category: MarketplaceCategory?) {
        val filteredListings = if (category == null) {
            allListings
        } else {
            allListings.filter { it.category == category }
        }
        
        _uiState.value = _uiState.value.copy(listings = filteredListings)
    }
    
    fun filterByPriceRange(minPrice: Double, maxPrice: Double) {
        val filteredListings = allListings.filter { listing ->
            listing.price >= minPrice && listing.price <= maxPrice
        }
        
        _uiState.value = _uiState.value.copy(listings = filteredListings)
    }
    
    fun filterByLocation(location: String) {
        if (location.isBlank()) {
            _uiState.value = _uiState.value.copy(listings = allListings)
            return
        }
        
        val filteredListings = allListings.filter { listing ->
            listing.location.contains(location, ignoreCase = true)
        }
        
        _uiState.value = _uiState.value.copy(listings = filteredListings)
    }
    
    fun filterByOnlineOnly(onlineOnly: Boolean) {
        val filteredListings = if (onlineOnly) {
            allListings.filter { it.isOnline }
        } else {
            allListings
        }
        
        _uiState.value = _uiState.value.copy(listings = filteredListings)
    }
    
    fun contactSeller(listingId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser() ?: return@launch
                val success = marketplaceRepository.createInquiry(
                    listingId = listingId,
                    buyerId = currentUser.id,
                    message = "Hi, I'm interested in your listing."
                )
                
                if (success) {
                    // Update inquiry count in UI
                    val updatedListings = _uiState.value.listings.map { listing ->
                        if (listing.id == listingId) {
                            listing.copy(inquiries = listing.inquiries + 1)
                        } else listing
                    }
                    
                    _uiState.value = _uiState.value.copy(listings = updatedListings)
                }
            } catch (e: Exception) {
                // Handle error - could show a snackbar
            }
        }
    }
    
    fun createListing(listing: MarketplaceListing) {
        viewModelScope.launch {
            try {
                val createdListing = marketplaceRepository.createListing(listing)
                val updatedListings = listOf(createdListing) + _uiState.value.listings
                
                allListings = updatedListings
                _uiState.value = _uiState.value.copy(listings = updatedListings)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to create listing"
                )
            }
        }
    }
    
    fun bookService(listingId: String) {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser() ?: return@launch
                val success = marketplaceRepository.bookService(listingId, currentUser.id)
                
                if (success) {
                    // Update booking count in UI
                    val updatedListings = _uiState.value.listings.map { listing ->
                        if (listing.id == listingId) {
                            listing.copy(bookings = listing.bookings + 1)
                        } else listing
                    }
                    
                    _uiState.value = _uiState.value.copy(listings = updatedListings)
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

data class MarketplaceUiState(
    val isLoading: Boolean = false,
    val listings: List<MarketplaceListing> = emptyList(),
    val error: String? = null
)
