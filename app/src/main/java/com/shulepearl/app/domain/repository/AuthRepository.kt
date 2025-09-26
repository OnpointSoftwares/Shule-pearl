package com.shulepearl.app.domain.repository

interface AuthRepository {
    fun isUserAuthenticated(): Boolean
    fun getCurrentUserId(): String?
    suspend fun signInWithEmail(email: String, password: String): Result<String>
    suspend fun signUpWithEmail(email: String, password: String): Result<String>
    suspend fun signInWithPhone(phoneNumber: String): Result<String>
    suspend fun verifyPhoneCode(code: String): Result<String>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
    suspend fun updatePassword(currentPassword: String, newPassword: String): Result<Unit>
    suspend fun linkEmailToAccount(email: String, password: String): Result<Unit>
    suspend fun linkPhoneToAccount(phoneNumber: String): Result<Unit>
}
