# StoryForge

AI-powered story generation Android app. Generate unique stories across 8 genres with OpenAI's GPT API, featuring streaming text generation and continuous story expansion.

## Features

- **8 Story Genres**: Fantasy, Sci-Fi, Mystery, Romance, Horror, Adventure, Fairy Tale, Thriller
- **AI Story Generation**: Powered by OpenAI GPT-4o-mini with streaming text output
- **Continue Stories**: Seamlessly extend any story with AI-generated continuations
- **Story Library**: Save, favorite, and manage your generated stories
- **Material 3 Design**: Warm, book-themed UI with dark mode support
- **Offline Storage**: Stories saved locally with Room database

## Tech Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **MVVM** architecture with Clean Architecture layers
- **Hilt** for dependency injection
- **Retrofit** + **OkHttp** for API networking with SSE streaming
- **Room** for local database storage
- **DataStore** for preferences
- **Navigation Compose** for screen routing
- **Coroutines** + **Flow** for reactive async operations

## Setup

1. Clone the repo
2. Open in Android Studio
3. Build and run on device/emulator
4. Go to **Settings** and enter your OpenAI API key
5. Start generating stories!

## Project Structure

```
app/src/main/java/com/storyforge/app/
├── data/                  # Data layer
│   ├── api/               # Retrofit API service + DTOs
│   ├── local/             # Room database + DAO
│   └── repository/        # Repository implementation
├── domain/                # Domain layer
│   ├── model/             # Story, Genre models
│   └── repository/        # Repository interface
├── di/                    # Hilt DI modules
└── ui/                    # Presentation layer
    ├── theme/             # Material 3 theme
    ├── components/        # Shared composables
    ├── navigation/        # NavGraph
    ├── home/              # Home screen
    ├── generate/          # Story generation screen
    ├── reader/            # Story reader with continue
    ├── history/           # Story library
    └── settings/          # API key configuration
```

## Requirements

- Android 8.0+ (API 26)
- OpenAI API key
