package com.example.enlightapp.data.remote.api

import com.example.enlightapp.data.remote.dto.CourseDto
import com.example.enlightapp.data.remote.dto.ModuleDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put

class CourseApi(
    private val client: HttpClient
) {

    suspend fun getAllCourses(
        limit: Int = 20
    ): List<CourseDto> {
        return client.get("courses") {
            parameter("limit", limit)
        }.body()
    }

    suspend fun getCourse(
        courseId: Int
    ): CourseDto {
        return client.get("courses/$courseId").body()
    }

    suspend fun getCourseModules(
        courseId: Int
    ): List<ModuleDto> {
        return client.get("courses/$courseId/modules").body()
    }

    suspend fun getCoursesWithFilters(
        query: String? = null,
        typeId: Int? = null,
        difficulty: String? = null,
        limit: Int = 20
    ): List<CourseDto> {
        return client.get("courses/filter") {
            query?.let {
                parameter("query", it)
            }

            typeId?.let {
                parameter("typeId", it)
            }

            difficulty?.let {
                parameter("difficulty", it)
            }

            parameter("limit", limit)
        }.body()
    }

    suspend fun likeCourse(
        courseId: Int
    ) {
        client.put("courses/$courseId/like")
    }
}