package com.example.enlightapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.enlightapp.domain.model.ModuleTheory

@Entity(
    tableName = "module",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["courseId"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["courseId"])]
)
data class ModuleEntity(
    @PrimaryKey(autoGenerate = false)
    val moduleId: Int,
    val courseId: Int,
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int,
    val theory: ModuleTheory? = null
)