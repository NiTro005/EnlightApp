
package com.example.enlightapp.presentation.ui.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.repository.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CourseUiState(
    val courses: List<Course> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

class CourseViewModel(
    private val courseRepository: CourseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CourseUiState())
    val uiState: StateFlow<CourseUiState> = _uiState.asStateFlow()

    init {
        observeCourses()
        refreshCourses()
    }

    private fun observeCourses() {
        viewModelScope.launch {
            courseRepository.observeCourses().collect { courses ->
                _uiState.update {
                    it.copy(courses = courses)
                }
            }
        }
    }

    fun refreshCourses() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.courses.isEmpty(),
                    isRefreshing = true,
                    error = null
                )
            }

            try {
                courseRepository.refreshCourses()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = exception.message
                            ?: "Не удалось загрузить курсы"
                    )
                }
            }
        }
    }
}
