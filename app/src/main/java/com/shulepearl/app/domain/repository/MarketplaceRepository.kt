package com.shulepearl.app.domain.repository

import com.shulepearl.app.domain.model.MarketplaceInquiry
import com.shulepearl.app.domain.model.MarketplaceListing
import com.shulepearl.app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface MarketplaceRepository {
    suspend fun getListingsForSchool(schoolId: String): List<MarketplaceListing>
    suspend fun getListingById(listingId: String): MarketplaceListing?
    suspend fun getListingsBySeller(sellerId: String): List<MarketplaceListing>
    suspend fun createListing(listing: MarketplaceListing): MarketplaceListing
    suspend fun updateListing(listing: MarketplaceListing): MarketplaceListing
    suspend fun deleteListing(listingId: String): Boolean
    suspend fun searchListings(query: String, schoolId: String): List<MarketplaceListing>
    suspend fun createInquiry(listingId: String, buyerId: String, message: String): Boolean
    suspend fun getInquiriesForListing(listingId: String): List<MarketplaceInquiry>
    suspend fun getInquiriesForBuyer(buyerId: String): List<MarketplaceInquiry>
    suspend fun respondToInquiry(inquiryId: String, response: String, accepted: Boolean): Boolean
    suspend fun bookService(listingId: String, buyerId: String): Boolean
    suspend fun createTransaction(transaction: Transaction): Transaction
    suspend fun updateTransactionStatus(transactionId: String, status: String): Boolean
    suspend fun getTransactionsForUser(userId: String): List<Transaction>
    suspend fun reportListing(listingId: String, reason: String): Boolean
    suspend fun rateSeller(sellerId: String, rating: Double, review: String): Boolean
    fun observeListing(listingId: String): Flow<MarketplaceListing?>
    suspend fun getRecommendedListings(userId: String): List<MarketplaceListing>
}
