package com.storyforge.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.storyforge.app.domain.model.Genre
import com.storyforge.app.domain.model.Story

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val genre: String,
    val prompt: String,
    val createdAt: Long,
    val isFavorite: Boolean
) {
    fun toDomain(): Story = Story(
        id = id,
        title = title,
        content = content,
        genre = Genre.valueOf(genre),
        prompt = prompt,
        createdAt = createdAt,
        isFavorite = isFavorite
    )

    companion object {
        fun fromDomain(story: Story): StoryEntity = StoryEntity(
            id = story.id,
            title = story.title,
            content = story.content,
            genre = story.genre.name,
            prompt = story.prompt,
            createdAt = story.createdAt,
            isFavorite = story.isFavorite
        )
    }
}
