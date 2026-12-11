package com.example.enlightapp.domain.repository

import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.model.CourseType
import kotlinx.coroutines.flow.Flow

interface CourseRepository {

    fun observeCourses(): Flow<List<Course>>

    fun observeCourse(courseId: Int): Flow<Course?>

    fun observeCourseTypes(): Flow<List<CourseType>>

    fun observeCourseModules(courseId: Int): Flow<List<CourseModule>>

    suspend fun refreshCourses(
        query: String? = null,
        typeId: Int? = null,
        difficulty: String? = null,
        limit: Int = 20
    )

    suspend fun refreshCourse(courseId: Int)

    suspend fun refreshCourseModules(courseId: Int)

    suspend fun likeCourse(courseId: Int)
}