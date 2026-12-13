
package com.example.enlightapp.domain.repository

import com.example.enlightapp.domain.model.Course

interface AiRepository {

    suspend fun generateCourse(
        userId: Int,
        goalText: String
    ): Course
}
