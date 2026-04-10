package com.storyforge.app.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storyforge.app.domain.model.Story
import com.storyforge.app.domain.model.StoryGenerationRequest
import com.storyforge.app.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderUiState(
    val story: Story? = null,
    val isContinuing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: StoryRepository
) : ViewModel() {

    private val storyId: Long = savedStateHandle.get<Long>("storyId") ?: -1

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private var continueJob: Job? = null

    init {
        loadStory()
    }

    private fun loadStory() {
        viewModelScope.launch {
            val story = repository.getStoryById(storyId)
            _uiState.update { it.copy(story = story) }
        }
    }

    fun continueStory() {
        val story = _uiState.value.story ?: return

        continueJob?.cancel()
        continueJob = viewModelScope.launch {
            _uiState.update { it.copy(isContinuing = true, error = null) }

            try {
                val request = StoryGenerationRequest(
                    genre = story.genre,
                    prompt = story.prompt,
                    previousContent = story.content
                )

                val newContentBuilder = StringBuilder()
                repository.generateStory(request)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                isContinuing = false,
                                error = e.message ?: "Failed to continue story"
                            )
                        }
                    }
                    .collect { chunk ->
                        newContentBuilder.append(chunk)
                        val updatedStory = story.copy(
                            content = story.content + newContentBuilder.toString()
                        )
                        _uiState.update { it.copy(story = updatedStory) }
                    }

                // Save the updated story
                val finalStory = _uiState.value.story
                if (finalStory != null) {
                    repository.updateStory(finalStory)
                }

                _uiState.update { it.copy(isContinuing = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isContinuing = false,
                        error = e.message ?: "Failed to continue story"
                    )
                }
            }
        }
    }

    fun toggleFavorite() {
        val story = _uiState.value.story ?: return
        viewModelScope.launch {
            repository.toggleFavorite(story.id)
            _uiState.update {
                it.copy(story = story.copy(isFavorite = !story.isFavorite))
            }
        }
    }

    fun cancelContinuation() {
        continueJob?.cancel()
        _uiState.update { it.copy(isContinuing = false) }
    }
}
