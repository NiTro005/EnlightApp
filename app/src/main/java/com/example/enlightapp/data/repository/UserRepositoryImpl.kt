package com.example.enlightapp.data.repository

import com.example.enlightapp.data.local.datasource.UserDataSource
import com.example.enlightapp.data.mapper.toDomain
import com.example.enlightapp.data.mapper.toEntity
import com.example.enlightapp.data.remote.api.UserApi
import com.example.enlightapp.domain.model.User
import com.example.enlightapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class UserRepositoryImpl(
    private val userApi: UserApi,
    private val userDataSource: UserDataSource
) : UserRepository {

    private val creationMutex = Mutex()

    override fun observeUser(userId: Int): Flow<User?> {
        return userDataSource.getUser(userId).map { user ->
            user?.toDomain()
        }
    }

    override suspend fun getOrCreateDefaultUser(): User {
        return creationMutex.withLock {
            val localUser = userDataSource.getFirstUser()

            if (localUser != null) {
                return@withLock localUser.toDomain()
            }

            // При первом запуске получаем гостевого пользователя с сервера.
            val userDto = userApi.getDefaultUser()
            val userEntity = userDto.toEntity()

            userDataSource.insert(userEntity)

            userEntity.toDomain()
        }
    }
}
