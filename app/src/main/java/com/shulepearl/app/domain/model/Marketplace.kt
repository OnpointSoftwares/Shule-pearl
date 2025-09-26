package com.shulepearl.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MarketplaceListing(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrls: List<String> = emptyList(),
    val price: Double = 0.0,
    val currency: String = "KES",
    val category: MarketplaceCategory = MarketplaceCategory.TUTORING,
    val sellerId: String = "",
    val sellerUsername: String = "",
    val sellerDisplayName: String = "",
    val sellerProfileImageUrl: String = "",
    val sellerRating: Double = 0.0,
    val schoolId: String = "",
    val subjects: List<String> = emptyList(), // For tutoring
    val availability: List<String> = emptyList(), // Time slots
    val location: String = "",
    val isOnline: Boolean = true,
    val duration: String = "", // e.g., "1 hour", "2 weeks"
    val tags: List<String> = emptyList(),
    val status: ListingStatus = ListingStatus.ACTIVE,
    val views: Int = 0,
    val inquiries: Int = 0,
    val bookings: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = 0L
) : Parcelable

enum class MarketplaceCategory {
    TUTORING,
    COUNSELING,
    BOOKS,
    UNIFORMS,
    SUPPLIES,
    EVENTS,
    SERVICES,
    OTHER
}

enum class ListingStatus {
    ACTIVE,
    SOLD,
    EXPIRED,
    SUSPENDED
}

@Parcelize
data class MarketplaceInquiry(
    val id: String = "",
    val listingId: String = "",
    val buyerId: String = "",
    val buyerUsername: String = "",
    val buyerDisplayName: String = "",
    val sellerId: String = "",
    val message: String = "",
    val proposedPrice: Double = 0.0,
    val status: InquiryStatus = InquiryStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

enum class InquiryStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    COMPLETED,
    CANCELLED
}

@Parcelize
data class Transaction(
    val id: String = "",
    val listingId: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val amount: Double = 0.0,
    val currency: String = "KES",
    val paymentMethod: PaymentMethod = PaymentMethod.MPESA,
    val status: TransactionStatus = TransactionStatus.PENDING,
    val escrowReleased: Boolean = false,
    val platformFee: Double = 0.0,
    val mpesaTransactionId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0L
) : Parcelable

enum class PaymentMethod {
    MPESA,
    STRIPE,
    BANK_TRANSFER,
    CASH
}

enum class TransactionStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    REFUNDED,
    DISPUTED
}
