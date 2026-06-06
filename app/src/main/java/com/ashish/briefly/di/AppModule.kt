package com.ashish.briefly.di

import com.ashish.briefly.BuildConfig
import com.ashish.briefly.data.auth.AuthRepository
import com.ashish.briefly.data.auth.FirebaseAuthRepository
import com.ashish.briefly.data.auth.LocalAuthRepository
import com.ashish.briefly.data.preferences.UserPreferences
import com.ashish.briefly.data.remote.source.ArticleDataSource
import com.ashish.briefly.data.remote.source.CompositeArticleDataSource
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences =
        UserPreferences(context)
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideArticleDataSource(
        composite: CompositeArticleDataSource
    ): ArticleDataSource = composite

    @Provides
    @Singleton
    fun provideAuthRepository(
        local: LocalAuthRepository,
        firebase: FirebaseAuthRepository
    ): AuthRepository = if (BuildConfig.USE_FIREBASE) firebase else local
}
