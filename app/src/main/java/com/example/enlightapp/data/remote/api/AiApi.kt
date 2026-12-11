package com.example.enlightapp.data.remote.api

import com.example.enlightapp.data.remote.dto.CourseDto
import com.example.enlightapp.data.remote.dto.GoalAnalyzeRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class AiApi(
    private val client: HttpClient
) {
    suspend fun generateCourse(
        userId: Long,
        goalText: String
    ): CourseDto {
        val request = GoalAnalyzeRequestDto(
            userId = userId,
            goalText = goalText
        )

        return client.post("api/ai/analyze-goal") {
            setBody(request)
        }.body()
    }
}