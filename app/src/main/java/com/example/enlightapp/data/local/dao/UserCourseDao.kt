package com.example.enlightapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.enlightapp.data.local.entity.UserCourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserCourseDao {

    @Upsert
    suspend fun enroll(userCourse: UserCourseEntity)

    @Delete
    suspend fun unenroll(userCourse: UserCourseEntity)

    @Query(
        "SELECT * FROM user_course " +
                "WHERE userId = :userId"
    )
    fun getAllByUser(userId: Int): Flow<List<UserCourseEntity>>

    @Update
    suspend fun updateStatus(userCourse: UserCourseEntity)
}