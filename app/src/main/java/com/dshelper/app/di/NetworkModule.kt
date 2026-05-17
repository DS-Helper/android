package com.dshelper.app.di

import android.util.Log
import com.dshelper.app.BuildConfig
import com.dshelper.app.data.api.AuthApi
import com.dshelper.app.data.api.AuthCommunityApi
import com.dshelper.app.data.api.InquiryApi
import com.dshelper.app.data.api.NotificationApi
import com.dshelper.app.data.api.PostApi
import com.dshelper.app.data.api.PublicCommunityApi
import com.dshelper.app.data.api.ReservationApi
import com.dshelper.app.data.api.TokenAuthenticator
import com.dshelper.app.data.api.UserApi
import com.dshelper.app.data.local.TokenDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("public")
    fun providePublicOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("auth")
    fun provideAuthOkHttpClient(
        tokenDataStore: TokenDataStore,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = runBlocking { tokenDataStore.accessToken.first() }
                val request = chain.request().newBuilder()
                    .apply {
                        if (!token.isNullOrEmpty()) {
                            addHeader("Authorization", "Bearer $token")
                        }
                    }
                    .build()
                chain.proceed(request)
            }
            .authenticator(tokenAuthenticator)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("public")
    fun providePublicRetrofit(
        @Named("public") okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @Named("auth")
    fun provideAuthRetrofit(
        @Named("auth") okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(
        @Named("public") retrofit: Retrofit  // 토큰 없이 요청 ✅
    ): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun providePostApi(
        @Named("public") retrofit: Retrofit
    ): PostApi {
        return retrofit.create(PostApi::class.java)
    }

    @Provides
    @Singleton
    fun provideReservationApi(
        @Named("auth") retrofit: Retrofit  // ✅ 인증용
    ): ReservationApi {
        return retrofit.create(ReservationApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApi(
        @Named("auth") retrofit: Retrofit  // 인증 필요 ✅
    ): UserApi {
        return retrofit.create(UserApi::class.java)
    }

    @Provides
    @Singleton
    fun providePublicCommunityApi(
        @Named("public") retrofit: Retrofit
    ): PublicCommunityApi {
        return retrofit.create(PublicCommunityApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthCommunityApi(
        @Named("auth") retrofit: Retrofit
    ): AuthCommunityApi {
        return retrofit.create(AuthCommunityApi::class.java)
    }

    @Provides
    @Singleton
    fun provideInquiryApi(
        @Named("auth") retrofit: Retrofit
    ): InquiryApi {
        return retrofit.create(InquiryApi::class.java)
    }

    @Provides
    @Singleton
    fun provideNotificationApi(
        @Named("auth") retrofit: Retrofit
    ): NotificationApi {
        return retrofit.create(NotificationApi::class.java)
    }

}
