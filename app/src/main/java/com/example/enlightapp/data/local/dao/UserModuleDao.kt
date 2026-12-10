package com.example.enlightapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.enlightapp.data.local.entity.UserModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserModuleDao {

    @Upsert
    suspend fun insert(userModule: UserModuleEntity)

    @Query(
        """
        SELECT user_module.*
        FROM user_module
        INNER JOIN module
            ON user_module.moduleId = module.moduleId
        WHERE user_module.userId = :userId
            AND module.courseId = :courseId
        ORDER BY module.serialNumber
        """
    )
    fun getAllByCourse(
        userId: Int,
        courseId: Int
    ): Flow<List<UserModuleEntity>>

    @Update
    suspend fun updateStatus(userModule: UserModuleEntity)
}