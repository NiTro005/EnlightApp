
package com.example.enlightapp.data.mapper

import com.example.enlightapp.data.local.entity.ModuleEntity
import com.example.enlightapp.data.local.entity.UserCourseEntity
import com.example.enlightapp.data.local.entity.UserModuleEntity
import com.example.enlightapp.data.remote.dto.UserCourseModuleDto
import com.example.enlightapp.data.remote.dto.UserCourseWithProgressDto
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.domain.model.UserCourseModule

fun UserCourseWithProgressDto.toEntity(
    userId: Int
): UserCourseEntity {
    return UserCourseEntity(
        userId = userId,
        courseId = userCourse.course.id,
        progress = progress,
        status = userCourse.status,
        dirty = false
    )
}

fun UserCourseModuleDto.toCourseModuleEntity(
    courseId: Int
): ModuleEntity {
    return module.toEntity(courseId)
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

fun UserCourseEntity.toDomain(
    course: Course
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
        module = CourseModule(
            id = module.id,
            courseId = courseId,
            title = module.title,
            description = module.description,
            serialNumber = module.serialNumber,
            workHours = module.workHours
        ),
        status = status
    )
}

fun UserModuleEntity.toDomain(
    module: CourseModule
): UserCourseModule {
    return UserCourseModule(
        module = module,
        status = status
    )
}
