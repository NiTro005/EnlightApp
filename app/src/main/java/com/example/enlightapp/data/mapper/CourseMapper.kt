package com.example.enlightapp.data.mapper

import com.example.enlightapp.data.local.entity.CourseEntity
import com.example.enlightapp.data.local.entity.CourseTypeEntity
import com.example.enlightapp.data.remote.dto.CourseDto
import com.example.enlightapp.domain.model.Course

fun CourseDto.toEntity(): CourseEntity {
    return CourseEntity(
        courseId = id,
        title = title,
        description = description,
        difficulty = difficulty,
        typeId = type.id
    )
}

fun CourseEntity.toDomain(
    courseType: CourseTypeEntity?
): Course {
    return Course(
        id = courseId,
        title = title,
        description = description,
        difficulty = difficulty,
        type = courseType?.toDomain()
    )
}