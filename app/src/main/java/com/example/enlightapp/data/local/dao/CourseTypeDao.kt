package com.example.enlightapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.enlightapp.data.local.entity.CourseTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseTypeDao {

    @Upsert
    suspend fun insert(courseType: CourseTypeEntity)

    @Upsert
    suspend fun insertAll(courseTypes: List<CourseTypeEntity>)

    @Query("SELECT * FROM course_type ORDER BY name")
    fun getAll(): Flow<List<CourseTypeEntity>>

    @Query("SELECT * FROM course_type WHERE typeId = :typeId LIMIT 1")
    fun getType(typeId: Int): Flow<CourseTypeEntity?>
}