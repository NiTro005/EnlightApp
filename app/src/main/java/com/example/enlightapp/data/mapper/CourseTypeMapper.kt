package com.example.enlightapp.data.mapper

import com.example.enlightapp.data.local.entity.CourseTypeEntity
import com.example.enlightapp.data.remote.dto.CourseTypeDto
import com.example.enlightapp.domain.model.CourseType

fun CourseTypeDto.toEntity(): CourseTypeEntity {
    return CourseTypeEntity(
        typeId = id,
        name = name,
        description = description,
        color = color
    )
}

fun CourseTypeEntity.toDomain(): CourseType {
    return CourseType(
        id = typeId,
        name = name,
        description = description,
        color = color
    )
}