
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
    val isRefreshing: Boolean = false,
    val error: String? = null
)

class MyCoursesViewModel(
    private val userRepository: UserRepository,
    private val userCourseRepository: UserCourseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyCoursesUiState())

    val uiState: StateFlow<MyCoursesUiState> =
        _uiState.asStateFlow()

    private var currentUserId: Int? = null

    private var isRefreshRunning = false

    init {
        initializeUserSession()
    }

    private fun initializeUserSession() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    isRefreshing = true,
                    error = null
                )
            }

            try {

                // Получаем текущего пользователя.

                val user = userRepository.getOrCreateDefaultUser()

                currentUserId = user.id

                // Загружаем актуальные курсы с сервера.
                // Локальные данные при этом продолжают отображаться.

                refreshCourses()

                // Наблюдаем за локальной базой Room.

                userCourseRepository
                    .observeUserCourses(user.id)
                    .catch { exception ->

                        if (exception is CancellationException) {
                            throw exception
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = exception.message
                                    ?: "Не удалось получить список курсов"
                            )
                        }
                    }
                    .collect { courses ->

                        _uiState.update {
                            it.copy(
                                courses = courses,
                                isLoading = false
                            )
                        }
                    }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = exception.message
                            ?: "Не удалось загрузить твои курсы"
                    )
                }
            }
        }
    }

    fun refreshCourses() {

        val userId = currentUserId ?: return

        if (isRefreshRunning) return

        viewModelScope.launch {

            isRefreshRunning = true

            _uiState.update {
                it.copy(
                    isLoading = it.courses.isEmpty(),
                    isRefreshing = true,
                    error = null
                )
            }

            try {

                userCourseRepository.refreshUserCourses(userId)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = exception.message
                            ?: "Не удалось обновить список курсов"
                    )
                }

            } finally {

                isRefreshRunning = false
            }
        }
    }
}
