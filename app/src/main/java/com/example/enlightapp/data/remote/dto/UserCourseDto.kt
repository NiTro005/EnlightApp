package com.example.enlightapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserCourseDto(
    val status: String,
    val course: CourseDto
)

@Serializable
data class UserCourseWithProgressDto(
    val userCourse: UserCourseDto,
    val progress: Int
)

@Serializable
data class UserCourseModuleDto(
    val status: String,
    val module: ModuleDto
)