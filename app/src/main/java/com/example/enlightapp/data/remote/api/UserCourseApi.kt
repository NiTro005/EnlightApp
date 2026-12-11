package com.example.enlightapp.data.remote.api

import com.example.enlightapp.data.remote.dto.CourseDto
import com.example.enlightapp.data.remote.dto.UserCourseWithProgressDto
import com.example.enlightapp.data.remote.dto.UserCourseModuleDto
import com.example.enlightapp.data.remote.dto.UpdateCourseStatusRequestDto
import com.example.enlightapp.data.remote.dto.UpdateModuleStatusRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class UserCourseApi(
    private val client: HttpClient
) {

    /**
     * Получить рекомендованные курсы пользователя.
     */
    suspend fun getRecommendations(
        userId: Int
    ): List<CourseDto> {
        return client.get("users/$userId/recommendation").body()
    }

    /**
     * Получить курсы, на которые записан пользователь.
     */
    suspend fun getUserCourses(
        userId: Int
    ): List<UserCourseWithProgressDto> {
        return client.get("users/$userId/courses").body()
    }

    /**
     * Записать пользователя на курс.
     */
    suspend fun enrollOnCourse(
        userId: Int,
        courseId: Int
    ) {
        client.post("users/$userId/courses/$courseId/enroll")
    }

    /**
     * Удалить запись пользователя на курс.
     */
    suspend fun unenrollFromCourse(
        userId: Int,
        courseId: Int
    ) {
        client.delete("users/$userId/courses/$courseId/enroll")
    }

    /**
     * Изменить статус прохождения курса.
     */
    suspend fun updateCourseStatus(
        userId: Int,
        courseId: Int,
        status: String
    ) {
        val request = UpdateCourseStatusRequestDto(
            userId = userId,
            courseId = courseId,
            status = status
        )

        client.patch("users/$userId/courses/$courseId/status") {
            setBody(request)
        }
    }

    /**
     * Получить модули курса с учётом прогресса пользователя.
     */
    suspend fun getUserCourseModules(
        userId: Int,
        courseId: Int
    ): List<UserCourseModuleDto> {
        return client.get(
            "users/$userId/courses/$courseId/modules"
        ).body()
    }

    /**
     * Изменить статус прохождения модуля.
     */
    suspend fun updateModuleStatus(
        userId: Int,
        courseId: Int,
        moduleId: Int,
        status: String
    ) {
        val request = UpdateModuleStatusRequestDto(
            userId = userId,
            moduleId = moduleId,
            status = status
        )

        client.patch(
            "users/$userId/courses/$courseId/modules/$moduleId/status"
        ) {
            setBody(request)
        }
    }
}