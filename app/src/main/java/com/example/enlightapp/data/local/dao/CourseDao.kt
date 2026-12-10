package com.example.enlightapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.enlightapp.data.local.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Upsert
    suspend fun insert(course: CourseEntity)

    @Upsert
    suspend fun insertAll(courses: List<CourseEntity>)

    @Query("SELECT * FROM course ORDER BY likeCount DESC")
    fun getAll(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM course WHERE courseId = :courseId LIMIT 1")
    fun getById(courseId: Int): Flow<CourseEntity?>
}