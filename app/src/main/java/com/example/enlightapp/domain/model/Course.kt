package com.example.enlightapp.domain.model

data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: String,
    val type: CourseType?
)

data class CourseType(
    val id: Int,
    val name: String,
    val description: String?,
    val color: String
)

data class CourseModule(
    val id: Int,
    val courseId: Int,
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int
)