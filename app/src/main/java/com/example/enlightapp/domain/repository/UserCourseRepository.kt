package com.example.enlightapp.domain.repository

import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.domain.model.UserCourseModule
import kotlinx.coroutines.flow.Flow

interface UserCourseRepository {

    fun observeUserCourses(userId: Int): Flow<List<UserCourse>>

    fun observeUserCourseModules(
        userId: Int,
        courseId: Int
    ): Flow<List<UserCourseModule>>

    suspend fun isEnrolled(userId: Int, courseId: Int): Boolean

    suspend fun refreshUserCourses(userId: Int)

    suspend fun refreshUserCourseModules(
        userId: Int,
        courseId: Int
    )

    suspend fun getRecommendations(userId: Int): List<Course>

    suspend fun enrollOnCourse(userId: Int, courseId: Int)

    suspend fun unenrollFromCourse(userId: Int, courseId: Int)

    suspend fun updateCourseStatus(
        userId: Int,
        courseId: Int,
        status: String
    )

    suspend fun updateModuleStatus(
        userId: Int,
        courseId: Int,
        moduleId: Int,
        status: String
    )
}