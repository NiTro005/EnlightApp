
package com.example.enlightapp.presentation.ui.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.model.UserCourseModule
import com.example.enlightapp.domain.repository.CourseRepository
import com.example.enlightapp.domain.repository.UserCourseRepository
import com.example.enlightapp.domain.repository.UserRepository
import kotlinx.coroutines.Job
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
    val userModules: List<UserCourseModule> = emptyList(),
    val isEnrolled: Boolean = false,
    val isEnrollmentChecked: Boolean = false,
    val isLoading: Boolean = true,
    val isEnrolling: Boolean = false,
    val isCompletingModule: Boolean = false,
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
    private var loadJob: Job? = null

    init {
        loadCourse()
    }

    private fun loadCourse() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val user = userRepository.getOrCreateDefaultUser()
                currentUserId = user.id

                // Проверяем запись локально, не ожидая ответа сервера.
                val enrolled = userCourseRepository.isEnrolled(
                    userId = user.id,
                    courseId = courseId
                )

                _uiState.update {
                    it.copy(
                        isEnrolled = enrolled,
                        isEnrollmentChecked = true
                    )
                }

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
                        .catch { exception ->
                            _uiState.update {
                                it.copy(
                                    error = exception.message
                                        ?: "Не удалось загрузить модули курса"
                                )
                            }
                        }
                        .collect { modules ->
                            _uiState.update {
                                it.copy(
                                    modules = modules.sortedBy(
                                        CourseModule::serialNumber
                                    )
                                )
                            }
                        }
                }

                courseRepository.refreshCourse(courseId)
                courseRepository.refreshCourseModules(courseId)

                if (enrolled) {
                    launch {
                        userCourseRepository
                            .observeUserCourseModules(user.id, courseId)
                            .catch { exception ->
                                _uiState.update {
                                    it.copy(
                                        error = exception.message
                                            ?: "Не удалось загрузить статусы модулей"
                                    )
                                }
                            }
                            .collect { modules ->
                                _uiState.update {
                                    it.copy(
                                        userModules = modules.sortedBy {
                                            it.module.serialNumber
                                        }
                                    )
                                }
                            }
                    }

                    userCourseRepository.refreshUserCourseModules(
                        userId = user.id,
                        courseId = courseId
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null
                    )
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
            !_uiState.value.isEnrollmentChecked ||
            _uiState.value.isEnrolled ||
            _uiState.value.isEnrolling
        ) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isEnrolling = true,
                    error = null,
                    enrollmentMessage = null
                )
            }

            try {
                userCourseRepository.enrollOnCourse(
                    userId = userId,
                    courseId = courseId
                )

                userCourseRepository.refreshUserCourses(userId)
                userCourseRepository.refreshUserCourseModules(
                    userId = userId,
                    courseId = courseId
                )

                _uiState.update {
                    it.copy(
                        isEnrolling = false,
                        isEnrolled = true,
                        isEnrollmentChecked = true,
                        enrollmentMessage = "Ты успешно записан на курс!"
                    )
                }

                loadCourse()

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

    fun markModuleAsInProgress(moduleId: Int) {
        val userId = currentUserId ?: return

        val module = _uiState.value.userModules
            .firstOrNull { it.module.id == moduleId }
            ?: return

        if (module.status != "AVAILABLE") return

        viewModelScope.launch {
            try {
                userCourseRepository.updateModuleStatus(
                    userId = userId,
                    courseId = courseId,
                    moduleId = moduleId,
                    status = "IN_PROGRESS"
                )

                userCourseRepository.refreshUserCourseModules(
                    userId = userId,
                    courseId = courseId
                )

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        error = exception.message
                            ?: "Не удалось обновить статус модуля"
                    )
                }
            }
        }
    }

    fun completeModule(
        moduleId: Int,
        onComplete: (Int?) -> Unit
    ) {
        val userId = currentUserId ?: return

        val currentModules = _uiState.value.userModules
            .sortedBy { it.module.serialNumber }

        val currentModule = currentModules
            .firstOrNull { it.module.id == moduleId }
            ?: return

        if (_uiState.value.isCompletingModule) return

        val nextModule = currentModules.firstOrNull {
            it.module.serialNumber > currentModule.module.serialNumber
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCompletingModule = true,
                    error = null
                )
            }

            try {
                // Завершаем текущий модуль.
                userCourseRepository.updateModuleStatus(
                    userId = userId,
                    courseId = courseId,
                    moduleId = moduleId,
                    status = "COMPLETED"
                )

                // Открываем следующий модуль, если он существует.
                if (nextModule != null) {
                    userCourseRepository.updateModuleStatus(
                        userId = userId,
                        courseId = courseId,
                        moduleId = nextModule.module.id,
                        status = "AVAILABLE"
                    )
                }

                // Получаем обновлённые статусы из репозитория.
                userCourseRepository.refreshUserCourseModules(
                    userId = userId,
                    courseId = courseId
                )

                _uiState.update {
                    it.copy(isCompletingModule = false)
                }

                onComplete(nextModule?.module?.id)

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isCompletingModule = false,
                        error = exception.message
                            ?: "Не удалось завершить модуль"
                    )
                }
            }
        }
    }

    fun retry() {
        loadCourse()
    }
}
