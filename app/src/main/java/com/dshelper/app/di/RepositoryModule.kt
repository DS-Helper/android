package com.dshelper.app.di

import com.dshelper.app.data.repository.AuthRepositoryImpl
import com.dshelper.app.data.repository.CommunityRepositoryImpl
import com.dshelper.app.data.repository.InquiryRepositoryImpl
import com.dshelper.app.data.repository.NotificationRepositoryImpl
import com.dshelper.app.data.repository.PostRepositoryImpl
import com.dshelper.app.data.repository.ReservationRepositoryImpl
import com.dshelper.app.data.repository.UserRepositoryImpl
import com.dshelper.app.domain.repository.AuthRepository
import com.dshelper.app.domain.repository.CommunityRepository
import com.dshelper.app.domain.repository.InquiryRepository
import com.dshelper.app.domain.repository.NotificationRepository
import com.dshelper.app.domain.repository.PostRepository
import com.dshelper.app.domain.repository.ReservationRepository
import com.dshelper.app.domain.repository.UserRepository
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
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPostRepository(
        postRepositoryImpl: PostRepositoryImpl
    ): PostRepository

    @Binds
    @Singleton
    abstract fun bindReservationRepository(
        reservationRepositoryImpl: ReservationRepositoryImpl
    ): ReservationRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindCommunityRepository(
        communityRepositoryImpl: CommunityRepositoryImpl
    ): CommunityRepository

    @Binds
    @Singleton
    abstract fun bindInquiryRepository(
        inquiryRepositoryImpl: InquiryRepositoryImpl
    ): InquiryRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository
}
