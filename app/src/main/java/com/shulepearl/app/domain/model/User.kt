package com.shulepearl.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: String = "",
    val email: String = "",
    val username: String = "",
    val displayName: String = "",
    val profileImageUrl: String = "",
    val userType: UserType = UserType.LEARNER,
    val phoneNumber: String = "",
    val schoolId: String = "",
    val classId: String = "",
    val parentIds: List<String> = emptyList(), // For learners
    val childrenIds: List<String> = emptyList(), // For parents
    val teacherSubjects: List<String> = emptyList(), // For teachers
    val bio: String = "",
    val isVerified: Boolean = false,
    val isOnline: Boolean = false,
    val lastSeen: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val fcmToken: String = "",
    val settings: UserSettings = UserSettings()
) : Parcelable

@Parcelize
data class UserSettings(
    val notificationsEnabled: Boolean = true,
    val liveStreamNotifications: Boolean = true,
    val commentNotifications: Boolean = true,
    val marketplaceNotifications: Boolean = true,
    val smsBackupEnabled: Boolean = false,
    val lowBandwidthMode: Boolean = false,
    val autoTranslate: Boolean = false,
    val preferredLanguage: String = "en", // en, sw (Swahili)
    val privacyLevel: PrivacyLevel = PrivacyLevel.SCHOOL_ONLY
) : Parcelable

enum class UserType {
    LEARNER,
    PARENT,
    TEACHER,
    ADMIN
}

enum class PrivacyLevel {
    PUBLIC,
    SCHOOL_ONLY,
    CLASS_ONLY,
    PRIVATE
}
