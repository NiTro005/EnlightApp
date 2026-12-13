
package com.example.enlightapp.domain.model

data class UserCourse(
    val course: Course,
    val status: String,
    val progress: Int
)

data class UserCourseModule(
    val module: CourseModule,
    val status: String
)
