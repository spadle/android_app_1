package com.storyforge.app.data.api.dto

import com.google.gson.annotations.SerializedName

data class ChatResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("choices")
    val choices: List<Choice>
)

data class Choice(
    @SerializedName("delta")
    val delta: Delta? = null,

    @SerializedName("message")
    val message: Delta? = null,

    @SerializedName("finish_reason")
    val finishReason: String? = null
)

data class Delta(
    @SerializedName("content")
    val content: String? = null,

    @SerializedName("role")
    val role: String? = null
)
