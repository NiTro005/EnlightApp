package com.example.enlightapp.data.local.datasource

import com.example.enlightapp.data.local.dao.UserCourseDao
import com.example.enlightapp.data.local.entity.UserCourseEntity
import kotlinx.coroutines.flow.Flow

interface UserCourseDataSource {
    suspend fun enroll(userCourse: UserCourseEntity)
    suspend fun unenroll(userCourse: UserCourseEntity)

    fun getAllByUser(userId: Int): Flow<List<UserCourseEntity>>

    suspend fun isEnrolled(userId: Int, courseId: Int): Boolean

    suspend fun updateStatus(userCourse: UserCourseEntity)
}

class UserCourseDataSourceImpl(
    private val dao: UserCourseDao
) : UserCourseDataSource {

    override suspend fun enroll(userCourse: UserCourseEntity) {
        dao.enroll(userCourse)
    }

    override suspend fun unenroll(userCourse: UserCourseEntity) {
        dao.unenroll(userCourse)
    }

    override fun getAllByUser(userId: Int): Flow<List<UserCourseEntity>> {
        return dao.getAllByUser(userId)
    }

    override suspend fun isEnrolled(
        userId: Int,
        courseId: Int
    ): Boolean {
        return dao.isEnrolled(userId, courseId)
    }

    override suspend fun updateStatus(userCourse: UserCourseEntity) {
        dao.updateStatus(userCourse)
    }
}