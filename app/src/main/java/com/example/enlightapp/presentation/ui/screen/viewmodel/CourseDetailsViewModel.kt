
package com.example.enlightapp.presentation.ui.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.repository.CourseRepository
import com.example.enlightapp.domain.repository.UserCourseRepository
import com.example.enlightapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CourseDetailsUiState(
    val course: Course? = null,
    val modules: List<CourseModule> = emptyList(),
    val isEnrolled: Boolean = false,
    val isLoading: Boolean = true,
    val isEnrolling: Boolean = false,
    val error: String? = null,
    val enrollmentMessage: String? = null
)

class CourseDetailsViewModel(
    private val courseId: Int,
    private val courseRepository: CourseRepository,
    private val userRepository: UserRepository,
    private val userCourseRepository: UserCourseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CourseDetailsUiState())
    val uiState: StateFlow<CourseDetailsUiState> = _uiState.asStateFlow()

    private var currentUserId: Int? = null

    init {
        loadCourse()
    }

    private fun loadCourse() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val user = userRepository.getOrCreateDefaultUser()
                currentUserId = user.id

                launch {
                    courseRepository.observeCourse(courseId)
                        .catch { exception ->
                            _uiState.update {
                                it.copy(
                                    error = exception.message
                                        ?: "Не удалось получить информацию о курсе"
                                )
                            }
                        }
                        .collect { course ->
                            _uiState.update {
                                it.copy(course = course)
                            }
                        }
                }

                launch {
                    courseRepository.observeCourseModules(courseId)
                        .collect { modules ->
                            _uiState.update {
                                it.copy(
                                    modules = modules.sortedBy(CourseModule::serialNumber)
                                )
                            }
                        }
                }

                launch {
                    userCourseRepository.observeUserCourses(user.id)
                        .collect { userCourses ->
                            val enrolled = userCourses.any {
                                it.course.id == courseId
                            }

                            _uiState.update {
                                it.copy(isEnrolled = enrolled)
                            }
                        }
                }

                courseRepository.refreshCourse(courseId)
                courseRepository.refreshCourseModules(courseId)
                userCourseRepository.refreshUserCourses(user.id)

                _uiState.update {
                    it.copy(isLoading = false, error = null)
                }

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message
                            ?: "Не удалось загрузить информацию о курсе"
                    )
                }
            }
        }
    }

    fun enrollOnCourse() {
        val userId = currentUserId

        if (
            userId == null ||
            _uiState.value.isEnrolled ||
            _uiState.value.isEnrolling
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isEnrolling = true,
                    error = null,
                    enrollmentMessage = null
                )
            }

            try {
                userCourseRepository.enrollOnCourse(userId, courseId)

                // Обновляем локальное состояние и список курсов пользователя.
                userCourseRepository.refreshUserCourses(userId)

                _uiState.update {
                    it.copy(
                        isEnrolling = false,
                        isEnrolled = true,
                        enrollmentMessage = "Ты успешно записан на курс!"
                    )
                }

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isEnrolling = false,
                        error = exception.message
                            ?: "Не удалось записаться на курс"
                    )
                }
            }
        }
    }

    fun retry() {
        loadCourse()
    }
}
