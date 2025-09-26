package com.shulepearl.app.di

import com.shulepearl.app.data.repository.FirebaseAuthRepository
import com.shulepearl.app.data.repository.FirebaseCommunityRepository
import com.shulepearl.app.data.repository.FirebaseMarketplaceRepository
import com.shulepearl.app.data.repository.FirebasePostRepository
import com.shulepearl.app.data.repository.FirebaseStoryRepository
import com.shulepearl.app.data.repository.FirebaseUserRepository
import com.shulepearl.app.domain.repository.AuthRepository
import com.shulepearl.app.domain.repository.CommunityRepository
import com.shulepearl.app.domain.repository.MarketplaceRepository
import com.shulepearl.app.domain.repository.PostRepository
import com.shulepearl.app.domain.repository.StoryRepository
import com.shulepearl.app.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        firebaseAuthRepository: FirebaseAuthRepository
    ): AuthRepository
    
    @Binds
    @Singleton
    abstract fun bindUserRepository(
        firebaseUserRepository: FirebaseUserRepository
    ): UserRepository
    
    @Binds
    @Singleton
    abstract fun bindPostRepository(
        firebasePostRepository: FirebasePostRepository
    ): PostRepository
    
    @Binds
    @Singleton
    abstract fun bindStoryRepository(
        firebaseStoryRepository: FirebaseStoryRepository
    ): StoryRepository

    @Binds
    @Singleton
    abstract fun bindCommunityRepository(
        firebaseCommunityRepository: FirebaseCommunityRepository
    ): CommunityRepository
    
    @Binds
    @Singleton
    abstract fun bindMarketplaceRepository(
        firebaseMarketplaceRepository: FirebaseMarketplaceRepository
    ): MarketplaceRepository
}
