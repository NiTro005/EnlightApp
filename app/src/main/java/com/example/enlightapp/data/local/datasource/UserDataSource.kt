package com.example.enlightapp.data.local.datasource

import com.example.enlightapp.data.local.dao.UserDao
import com.example.enlightapp.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

interface UserDataSource {
    suspend fun insert(user: UserEntity)

    fun getUser(userId: Int): Flow<UserEntity?>

    suspend fun getFirstUser(): UserEntity?
}

class UserDataSourceImpl(
    private val dao: UserDao
) : UserDataSource {

    override suspend fun insert(user: UserEntity) {
        dao.insert(user)
    }

    override fun getUser(userId: Int): Flow<UserEntity?> {
        return dao.getUser(userId)
    }

    override suspend fun getFirstUser(): UserEntity? {
        return dao.getFirstUser()
    }
}