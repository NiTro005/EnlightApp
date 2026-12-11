package com.example.enlightapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ModuleDto(
    val id: Int,
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int
)