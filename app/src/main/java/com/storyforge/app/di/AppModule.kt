package com.storyforge.app.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.storyforge.app.data.api.OpenAiApi
import com.storyforge.app.data.local.StoryDao
import com.storyforge.app.data.local.StoryDatabase
import com.storyforge.app.data.repository.ApiKeyProvider
import com.storyforge.app.data.repository.DataStoreApiKeyProvider
import com.storyforge.app.data.repository.StoryRepositoryImpl
import com.storyforge.app.domain.repository.StoryRepository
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
    fun provideStoryDatabase(@ApplicationContext context: Context): StoryDatabase =
        Room.databaseBuilder(
            context,
            StoryDatabase::class.java,
            "storyforge_db"
        ).build()

    @Provides
    @Singleton
    fun provideStoryDao(database: StoryDatabase): StoryDao =
        database.storyDao()

    @Provides
    @Singleton
    fun provideApiKeyProvider(@ApplicationContext context: Context): ApiKeyProvider =
        DataStoreApiKeyProvider(context)

    @Provides
    @Singleton
    fun provideStoryRepository(
        api: OpenAiApi,
        storyDao: StoryDao,
        gson: Gson,
        apiKeyProvider: ApiKeyProvider
    ): StoryRepository =
        StoryRepositoryImpl(api, storyDao, gson, apiKeyProvider)
}
