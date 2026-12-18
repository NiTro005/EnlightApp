package com.example.enlightapp.domain.session

import com.example.enlightapp.domain.model.User
import com.example.enlightapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class UserSessionState(
    val user: User? = null,
    val isInitializing: Boolean = false,
    val error: String? = null
)


class UserSession(
    private val userRepository: UserRepository
) {

    private val initializationMutex = Mutex()

    private val _state = MutableStateFlow(UserSessionState())
    val state: StateFlow<UserSessionState> = _state.asStateFlow()

    suspend fun initialize(): User {
        _state.value.user?.let { return it }

        return initializationMutex.withLock {
            _state.value.user?.let { return@withLock it }

            _state.value = _state.value.copy(
                isInitializing = true,
                error = null
            )

            try {
                val user = userRepository.getOrCreateDefaultUser()

                _state.value = UserSessionState(user = user)

                user
            } catch (exception: Exception) {
                _state.value = UserSessionState(
                    isInitializing = false,
                    error = exception.message
                        ?: "Не удалось инициализировать пользователя"
                )
                throw exception
            }
        }
    }

    suspend fun getCurrentUser(): User {
        return initialize()
    }
}
