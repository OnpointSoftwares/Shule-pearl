package com.shulepearl.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.shulepearl.app.domain.model.MarketplaceInquiry
import com.shulepearl.app.domain.model.MarketplaceListing
import com.shulepearl.app.domain.model.Transaction
import com.shulepearl.app.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseMarketplaceRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : MarketplaceRepository {
    
    private val listingsCollection = firestore.collection("marketplace_listings")
    private val transactionsCollection = firestore.collection("transactions")
    private val inquiriesCollection = firestore.collection("marketplace_inquiries")
    
    override suspend fun getListingsForSchool(schoolId: String): List<MarketplaceListing> {
        return try {
            val documents = listingsCollection
                .whereEqualTo("schoolId", schoolId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                try {
                    doc.toObject(MarketplaceListing::class.java)?.copy(id = doc.id)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            println("Error fetching marketplace listings: ${e.message}")
            emptyList()
        }
    }
    
    override suspend fun getListingById(listingId: String): MarketplaceListing? {
        return try {
            val document = listingsCollection.document(listingId).get().await()
            document.toObject(MarketplaceListing::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun getListingsBySeller(sellerId: String): List<MarketplaceListing> {
        return try {
            val documents = listingsCollection
                .whereEqualTo("sellerId", sellerId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                try {
                    doc.toObject(MarketplaceListing::class.java)?.copy(id = doc.id)
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun createListing(listing: MarketplaceListing): MarketplaceListing {
        return try {
            val newListing = listing.copy(
                id = listingsCollection.document().id,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            listingsCollection.document(newListing.id).set(newListing).await()
            newListing
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun updateListing(listing: MarketplaceListing): MarketplaceListing {
        return try {
            val updatedListing = listing.copy(updatedAt = System.currentTimeMillis())
            listingsCollection.document(listing.id).set(updatedListing).await()
            updatedListing
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun deleteListing(listingId: String): Boolean {
        return try {
            listingsCollection.document(listingId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun searchListings(query: String, schoolId: String): List<MarketplaceListing> {
        return try {
            val documents = listingsCollection
                .whereEqualTo("schoolId", schoolId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                try {
                    val listing = doc.toObject(MarketplaceListing::class.java)?.copy(id = doc.id)
                    if (listing != null && 
                        (listing.title.contains(query, ignoreCase = true) || 
                         listing.description.contains(query, ignoreCase = true))) {
                        listing
                    } else null
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun createInquiry(listingId: String, buyerId: String, message: String): Boolean {
        return try {
            val inquiry = mapOf(
                "id" to inquiriesCollection.document().id,
                "listingId" to listingId,
                "buyerId" to buyerId,
                "message" to message,
                "createdAt" to System.currentTimeMillis()
            )
            inquiriesCollection.add(inquiry).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun getInquiriesForListing(listingId: String): List<MarketplaceInquiry> {
        return try {
            val documents = inquiriesCollection
                .whereEqualTo("listingId", listingId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(MarketplaceInquiry::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getInquiriesForBuyer(buyerId: String): List<MarketplaceInquiry> {
        return try {
            val documents = inquiriesCollection
                .whereEqualTo("buyerId", buyerId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(MarketplaceInquiry::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun respondToInquiry(inquiryId: String, response: String, accepted: Boolean): Boolean {
        return try {
            inquiriesCollection.document(inquiryId)
                .update(mapOf("response" to response, "accepted" to accepted))
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun bookService(listingId: String, buyerId: String): Boolean {
        return try {
            // Implementation would handle service booking
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun createTransaction(transaction: Transaction): Transaction {
        return try {
            val newTransaction = transaction.copy(
                id = transactionsCollection.document().id,
                createdAt = System.currentTimeMillis()
            )
            transactionsCollection.document(newTransaction.id).set(newTransaction).await()
            newTransaction
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun updateTransactionStatus(transactionId: String, status: String): Boolean {
        return try {
            transactionsCollection.document(transactionId)
                .update("status", status)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun getTransactionsForUser(userId: String): List<Transaction> {
        return try {
            val documents = transactionsCollection
                .whereEqualTo("buyerId", userId)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Transaction::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun reportListing(listingId: String, reason: String): Boolean {
        return try {
            // Implementation would handle reporting
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun rateSeller(sellerId: String, rating: Double, review: String): Boolean {
        return try {
            // Implementation would handle seller rating
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override fun observeListing(listingId: String): Flow<MarketplaceListing?> = flow {
        emit(getListingById(listingId))
    }
    
    override suspend fun getRecommendedListings(userId: String): List<MarketplaceListing> {
        return try {
            // Simple implementation - return recent listings
            val documents = listingsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(MarketplaceListing::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
