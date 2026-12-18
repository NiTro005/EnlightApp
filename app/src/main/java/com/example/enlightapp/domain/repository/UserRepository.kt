package com.example.enlightapp.domain.repository

import com.example.enlightapp.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    fun observeUser(userId: Int): Flow<User?>

    suspend fun getOrCreateDefaultUser(): User
}
