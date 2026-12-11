package com.example.enlightapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CourseDto(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: String,
    val type: CourseTypeDto
)

@Serializable
data class CourseTypeDto(
    val id: Int,
    val name: String,
    val description: String?,
    val color: String
)