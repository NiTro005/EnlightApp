package com.example.enlightapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GoalAnalyzeRequestDto(
    val userId: Long,
    val goalText: String
)

@Serializable
data class UpdateCourseStatusRequestDto(
    val userId: Int,
    val courseId: Int,
    val status: String
)

@Serializable
data class UpdateModuleStatusRequestDto(
    val userId: Int,
    val moduleId: Int,
    val status: String
)