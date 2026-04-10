package com.storyforge.app.domain.model

data class Story(
    val id: Long = 0,
    val title: String,
    val content: String,
    val genre: Genre,
    val prompt: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

enum class Genre(val displayName: String, val emoji: String, val systemPrompt: String) {
    FANTASY(
        displayName = "Fantasy",
        emoji = "\uD83E\uDDDD",
        systemPrompt = "You are a master fantasy storyteller. Write vivid tales with magic, mythical creatures, and epic quests. Use rich world-building and immersive descriptions."
    ),
    SCI_FI(
        displayName = "Sci-Fi",
        emoji = "\uD83D\uDE80",
        systemPrompt = "You are a science fiction author. Write compelling stories set in futuristic worlds with advanced technology, space exploration, and thought-provoking scientific concepts."
    ),
    MYSTERY(
        displayName = "Mystery",
        emoji = "\uD83D\uDD0D",
        systemPrompt = "You are a mystery writer. Craft suspenseful stories with clever clues, unexpected twists, and satisfying revelations. Keep the reader guessing until the end."
    ),
    ROMANCE(
        displayName = "Romance",
        emoji = "\u2764\uFE0F",
        systemPrompt = "You are a romance novelist. Write heartfelt stories about love, connection, and emotional journeys. Create compelling chemistry between characters."
    ),
    HORROR(
        displayName = "Horror",
        emoji = "\uD83D\uDC7B",
        systemPrompt = "You are a horror fiction writer. Create atmospheric, spine-chilling stories that build tension and dread. Use psychological horror and vivid imagery."
    ),
    ADVENTURE(
        displayName = "Adventure",
        emoji = "\u2694\uFE0F",
        systemPrompt = "You are an adventure storyteller. Write thrilling tales of exploration, danger, and discovery. Create dynamic action sequences and brave protagonists."
    ),
    FAIRY_TALE(
        displayName = "Fairy Tale",
        emoji = "\uD83E\uDDF8",
        systemPrompt = "You are a fairy tale author. Write enchanting stories with moral lessons, magical elements, and timeless themes suitable for all ages."
    ),
    THRILLER(
        displayName = "Thriller",
        emoji = "\uD83D\uDCA5",
        systemPrompt = "You are a thriller writer. Create fast-paced, high-stakes stories with constant tension, plot twists, and edge-of-your-seat suspense."
    )
}

data class StoryGenerationRequest(
    val genre: Genre,
    val prompt: String,
    val previousContent: String? = null
)
