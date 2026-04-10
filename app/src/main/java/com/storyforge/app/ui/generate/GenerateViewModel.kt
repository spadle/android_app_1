package com.storyforge.app.ui.generate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storyforge.app.domain.model.Genre
import com.storyforge.app.domain.model.Story
import com.storyforge.app.domain.model.StoryGenerationRequest
import com.storyforge.app.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GenerateUiState(
    val prompt: String = "",
    val selectedGenre: Genre = Genre.FANTASY,
    val generatedContent: String = "",
    val isGenerating: Boolean = false,
    val error: String? = null,
    val savedStoryId: Long? = null
)

@HiltViewModel
class GenerateViewModel @Inject constructor(
    private val repository: StoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GenerateUiState())
    val uiState: StateFlow<GenerateUiState> = _uiState.asStateFlow()

    private var generationJob: Job? = null

    fun updatePrompt(prompt: String) {
        _uiState.update { it.copy(prompt = prompt, error = null) }
    }

    fun selectGenre(genre: Genre) {
        _uiState.update { it.copy(selectedGenre = genre) }
    }

    fun generateStory() {
        val state = _uiState.value
        if (state.prompt.isBlank()) {
            _uiState.update { it.copy(error = "Please enter a story prompt") }
            return
        }

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null, generatedContent = "") }

            try {
                val request = StoryGenerationRequest(
                    genre = state.selectedGenre,
                    prompt = state.prompt
                )

                repository.generateStory(request)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                isGenerating = false,
                                error = e.message ?: "Failed to generate story"
                            )
                        }
                    }
                    .collect { chunk ->
                        _uiState.update {
                            it.copy(generatedContent = it.generatedContent + chunk)
                        }
                    }

                _uiState.update { it.copy(isGenerating = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        error = e.message ?: "Failed to generate story"
                    )
                }
            }
        }
    }

    fun saveStory() {
        val state = _uiState.value
        if (state.generatedContent.isBlank()) return

        viewModelScope.launch {
            val title = extractTitle(state.generatedContent, state.prompt)
            val story = Story(
                title = title,
                content = state.generatedContent,
                genre = state.selectedGenre,
                prompt = state.prompt
            )
            val id = repository.saveStory(story)
            _uiState.update { it.copy(savedStoryId = id) }
        }
    }

    fun cancelGeneration() {
        generationJob?.cancel()
        _uiState.update { it.copy(isGenerating = false) }
    }

    private fun extractTitle(content: String, prompt: String): String {
        val firstLine = content.lines().firstOrNull { it.isNotBlank() } ?: prompt
        val cleaned = firstLine.replace(Regex("[#*\"]+"), "").trim()
        return if (cleaned.length > 50) cleaned.take(47) + "..." else cleaned
    }
}
