package com.example.enlightapp.presentation.ui.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.domain.repository.UserCourseRepository
import com.example.enlightapp.domain.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyCoursesUiState(
    val courses: List<UserCourse> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class MyCoursesViewModel(
    private val userRepository: UserRepository,
    private val userCourseRepository: UserCourseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyCoursesUiState())

    val uiState: StateFlow<MyCoursesUiState> =
        _uiState.asStateFlow()

    init {
        observeLocalCourses()
    }

    private fun observeLocalCourses() {
        viewModelScope.launch {
            try {
                val user = userRepository.getOrCreateDefaultUser()

                userCourseRepository
                    .observeUserCourses(user.id)
                    .catch { exception ->
                        if (exception is CancellationException) {
                            throw exception
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = exception.message
                                    ?: "Не удалось получить список курсов"
                            )
                        }
                    }
                    .collect { courses ->
                        _uiState.update {
                            it.copy(
                                courses = courses,
                                isLoading = false,
                                error = null
                            )
                        }
                    }

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message
                            ?: "Не удалось загрузить твои курсы"
                    )
                }
            }
        }
    }
}