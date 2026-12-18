
package com.example.enlightapp.presentation.ui.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.repository.AiRepository
import com.example.enlightapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateCourseUiState(
    val isGenerating: Boolean = false,
    val generatedCourse: Course? = null,
    val error: String? = null
)

class CreateCourseViewModel(
    private val aiRepository: AiRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateCourseUiState())
    val uiState: StateFlow<CreateCourseUiState> = _uiState.asStateFlow()

    fun generateCourse(goalText: String) {
        if (goalText.isBlank() || _uiState.value.isGenerating) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    generatedCourse = null,
                    error = null
                )
            }

            try {
                // Получаем пользователя и его ID.
                val user = userRepository.createDefaultUser()

                // Генерируем курс по запросу пользователя.
                val course = aiRepository.generateCourse(
                    userId = user.id,
                    goalText = goalText.trim()
                )

                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        generatedCourse = course,
                        error = null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        generatedCourse = null,
                        error = exception.message
                            ?: "Не удалось создать курс. Попробуйте ещё раз."
                    )
                }
            }
        }
    }

    fun reset() {
        _uiState.value = CreateCourseUiState()
    }
}
