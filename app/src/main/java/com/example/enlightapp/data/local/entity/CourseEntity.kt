package com.example.enlightapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "course",
    foreignKeys = [
        ForeignKey(
            entity = CourseTypeEntity::class,
            parentColumns = ["typeId"],
            childColumns = ["typeId"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["typeId"])]
)
data class CourseEntity(
    @PrimaryKey(autoGenerate = false)
    val courseId: Int,
    val title: String,
    val description: String,
    val difficulty: String,
    val typeId: Int?,
    val likeCount: Int = 0
)