package com.example.enlightapp.data.local.datasource

import com.example.enlightapp.data.local.dao.UserModuleDao
import com.example.enlightapp.data.local.entity.UserModuleEntity
import kotlinx.coroutines.flow.Flow

interface UserModuleDataSource {
    suspend fun insert(userModule: UserModuleEntity)

    fun getAllByCourse(
        userId: Int,
        courseId: Int
    ): Flow<List<UserModuleEntity>>

    suspend fun updateStatus(userModule: UserModuleEntity)
}

class UserModuleDataSourceImpl(
    private val dao: UserModuleDao
) : UserModuleDataSource {

    override suspend fun insert(userModule: UserModuleEntity) {
        dao.insert(userModule)
    }

    override fun getAllByCourse(
        userId: Int,
        courseId: Int
    ): Flow<List<UserModuleEntity>> {
        return dao.getAllByCourse(userId, courseId)
    }

    override suspend fun updateStatus(userModule: UserModuleEntity) {
        dao.updateStatus(userModule)
    }
}