package com.storyforge.app.data.repository

import com.google.gson.Gson
import com.storyforge.app.data.api.OpenAiApi
import com.storyforge.app.data.api.dto.ChatMessage
import com.storyforge.app.data.api.dto.ChatRequest
import com.storyforge.app.data.api.dto.ChatResponse
import com.storyforge.app.data.local.StoryDao
import com.storyforge.app.data.local.StoryEntity
import com.storyforge.app.domain.model.Story
import com.storyforge.app.domain.model.StoryGenerationRequest
import com.storyforge.app.domain.repository.StoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoryRepositoryImpl @Inject constructor(
    private val api: OpenAiApi,
    private val storyDao: StoryDao,
    private val gson: Gson,
    private val apiKeyProvider: ApiKeyProvider
) : StoryRepository {

    override fun generateStory(request: StoryGenerationRequest): Flow<String> = flow {
        val apiKey = apiKeyProvider.getApiKey()
        if (apiKey.isBlank()) {
            throw IllegalStateException("API key not configured. Please set your OpenAI API key in Settings.")
        }

        val messages = buildMessages(request)
        val chatRequest = ChatRequest(
            messages = messages,
            stream = true
        )

        val responseBody = api.createChatCompletionStream(
            authorization = "Bearer $apiKey",
            request = chatRequest
        )

        val reader = BufferedReader(InputStreamReader(responseBody.byteStream()))
        var line: String?

        while (reader.readLine().also { line = it } != null) {
            val currentLine = line ?: continue
            if (!currentLine.startsWith("data: ")) continue
            val data = currentLine.removePrefix("data: ").trim()
            if (data == "[DONE]") break

            try {
                val response = gson.fromJson(data, ChatResponse::class.java)
                val content = response.choices.firstOrNull()?.delta?.content
                if (content != null) {
                    emit(content)
                }
            } catch (_: Exception) {
                // Skip malformed SSE chunks
            }
        }

        reader.close()
        responseBody.close()
    }.flowOn(Dispatchers.IO)

    private fun buildMessages(request: StoryGenerationRequest): List<ChatMessage> {
        val messages = mutableListOf<ChatMessage>()

        messages.add(
            ChatMessage(
                role = "system",
                content = buildString {
                    append(request.genre.systemPrompt)
                    append("\n\nWrite engaging, well-structured stories with vivid descriptions and compelling characters. ")
                    append("Use paragraphs to organize the narrative. ")
                    append("Do not include meta-commentary or instructions - just write the story directly.")
                }
            )
        )

        if (request.previousContent != null) {
            messages.add(
                ChatMessage(
                    role = "assistant",
                    content = request.previousContent
                )
            )
            messages.add(
                ChatMessage(
                    role = "user",
                    content = "Continue the story seamlessly from where you left off. Maintain the same tone, style, and narrative thread. Do not repeat any previous content."
                )
            )
        } else {
            messages.add(
                ChatMessage(
                    role = "user",
                    content = "Write a captivating story about: ${request.prompt}"
                )
            )
        }

        return messages
    }

    override fun getAllStories(): Flow<List<Story>> =
        storyDao.getAllStories().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getFavoriteStories(): Flow<List<Story>> =
        storyDao.getFavoriteStories().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getStoryById(id: Long): Story? =
        storyDao.getStoryById(id)?.toDomain()

    override suspend fun saveStory(story: Story): Long =
        storyDao.insertStory(StoryEntity.fromDomain(story))

    override suspend fun updateStory(story: Story) =
        storyDao.updateStory(StoryEntity.fromDomain(story))

    override suspend fun deleteStory(id: Long) =
        storyDao.deleteStory(id)

    override suspend fun toggleFavorite(id: Long) =
        storyDao.toggleFavorite(id)
}

interface ApiKeyProvider {
    suspend fun getApiKey(): String
    suspend fun setApiKey(key: String)
}
