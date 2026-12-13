
package com.example.enlightapp.data.mapper

import com.example.enlightapp.data.local.entity.UserCourseEntity
import com.example.enlightapp.data.local.entity.UserModuleEntity
import com.example.enlightapp.data.remote.dto.UserCourseModuleDto
import com.example.enlightapp.data.remote.dto.UserCourseWithProgressDto
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.domain.model.UserCourseModule

fun UserCourseWithProgressDto.toEntity(userId: Int): UserCourseEntity {
    return UserCourseEntity(
        userId = userId,
        courseId = userCourse.course.id,
        progress = progress,
        status = userCourse.status,
        dirty = false
    )
}

fun UserCourseModuleDto.toUserModuleEntity(
    userId: Int
): UserModuleEntity {
    return UserModuleEntity(
        userId = userId,
        moduleId = module.id,
        status = status,
        dirty = false
    )
}

fun UserCourseModuleDto.toModuleEntity(
    courseId: Int
): com.example.enlightapp.data.local.entity.ModuleEntity {
    return module.toEntity(courseId)
}

fun UserCourseEntity.toDomain(
    course: com.example.enlightapp.domain.model.Course
): UserCourse {
    return UserCourse(
        course = course,
        status = status,
        progress = progress
    )
}

fun UserCourseModuleDto.toDomain(
    courseId: Int
): UserCourseModule {
    return UserCourseModule(
        module = module.let {
            com.example.enlightapp.domain.model.CourseModule(
                id = it.id,
                courseId = courseId,
                title = it.title,
                description = it.description,
                serialNumber = it.serialNumber,
                workHours = it.workHours
            )
        },
        status = status
    )
}

fun UserModuleEntity.toDomain(
    module: com.example.enlightapp.domain.model.CourseModule
): UserCourseModule {
    return UserCourseModule(
        module = module,
        status = status
    )
}
