
package com.example.enlightapp.data.repository

import com.example.enlightapp.data.local.datasource.CourseDataSource
import com.example.enlightapp.data.local.datasource.CourseTypeDataSource
import com.example.enlightapp.data.mapper.toDomain
import com.example.enlightapp.data.mapper.toEntity
import com.example.enlightapp.data.remote.api.AiApi
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.repository.AiRepository

class AiRepositoryImpl(
    private val aiApi: AiApi,
    private val courseDataSource: CourseDataSource,
    private val courseTypeDataSource: CourseTypeDataSource
) : AiRepository {

    override suspend fun generateCourse(
        userId: Int,
        goalText: String
    ): Course {
        require(goalText.isNotBlank()) {
            "Цель обучения не может быть пустой"
        }

        val courseDto = aiApi.generateCourse(
            userId = userId.toLong(),
            goalText = goalText.trim()
        )

        val courseTypeEntity = courseDto.type.toEntity()
        val courseEntity = courseDto.toEntity()

        courseTypeDataSource.insert(courseTypeEntity)
        courseDataSource.insert(courseEntity)

        return courseEntity.toDomain(courseTypeEntity)
    }
}
