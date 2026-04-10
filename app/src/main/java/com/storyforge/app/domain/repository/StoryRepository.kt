package com.storyforge.app.domain.repository

import com.storyforge.app.domain.model.Story
import com.storyforge.app.domain.model.StoryGenerationRequest
import kotlinx.coroutines.flow.Flow

interface StoryRepository {

    fun generateStory(request: StoryGenerationRequest): Flow<String>

    fun getAllStories(): Flow<List<Story>>

    fun getFavoriteStories(): Flow<List<Story>>

    suspend fun getStoryById(id: Long): Story?

    suspend fun saveStory(story: Story): Long

    suspend fun updateStory(story: Story)

    suspend fun deleteStory(id: Long)

    suspend fun toggleFavorite(id: Long)
}
