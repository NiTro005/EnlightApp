package com.example.enlightapp.data.mapper

import com.example.enlightapp.data.local.entity.ModuleEntity
import com.example.enlightapp.data.remote.dto.ModuleDto
import com.example.enlightapp.domain.model.CourseModule

fun ModuleDto.toEntity(courseId: Int): ModuleEntity {
    return ModuleEntity(
        moduleId = id,
        courseId = courseId,
        title = title,
        description = description,
        serialNumber = serialNumber,
        workHours = workHours
    )
}

fun ModuleEntity.toDomain(): CourseModule {
    return CourseModule(
        id = moduleId,
        courseId = courseId,
        title = title,
        description = description,
        serialNumber = serialNumber,
        workHours = workHours
    )
}