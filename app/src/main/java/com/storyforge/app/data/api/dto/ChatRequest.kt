package com.storyforge.app.data.api.dto

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    @SerializedName("model")
    val model: String = "gpt-4o-mini",

    @SerializedName("messages")
    val messages: List<ChatMessage>,

    @SerializedName("max_tokens")
    val maxTokens: Int = 2048,

    @SerializedName("temperature")
    val temperature: Double = 0.9,

    @SerializedName("stream")
    val stream: Boolean = true
)

data class ChatMessage(
    @SerializedName("role")
    val role: String,

    @SerializedName("content")
    val content: String
)
