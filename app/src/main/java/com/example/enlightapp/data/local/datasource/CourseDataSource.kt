package com.example.enlightapp.data.local.datasource

import com.example.enlightapp.data.local.dao.CourseDao
import com.example.enlightapp.data.local.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

interface CourseDataSource {
    suspend fun insert(course: CourseEntity)
    suspend fun insertAll(courses: List<CourseEntity>)

    fun getAll(): Flow<List<CourseEntity>>
    fun getById(courseId: Int): Flow<CourseEntity?>
}

class CourseDataSourceImpl(
    private val dao: CourseDao
) : CourseDataSource {

    override suspend fun insert(course: CourseEntity) {
        dao.insert(course)
    }

    override suspend fun insertAll(courses: List<CourseEntity>) {
        dao.insertAll(courses)
    }

    override fun getAll(): Flow<List<CourseEntity>> {
        return dao.getAll()
    }

    override fun getById(courseId: Int): Flow<CourseEntity?> {
        return dao.getById(courseId)
    }
}