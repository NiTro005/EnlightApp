package com.example.enlightapp.data.mapper

import com.example.enlightapp.data.local.entity.UserEntity
import com.example.enlightapp.data.remote.dto.UserDto
import com.example.enlightapp.domain.model.User

fun UserDto.toEntity(): UserEntity {
    return UserEntity(
        userId = id,
        name = name,
        email = email
    )
}

fun UserEntity.toDomain(): User {
    return User(
        id = userId,
        name = name,
        email = email
    )
}