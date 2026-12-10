package com.example.enlightapp.data.local.datasource

import com.example.enlightapp.data.local.dao.CourseTypeDao
import com.example.enlightapp.data.local.entity.CourseTypeEntity
import kotlinx.coroutines.flow.Flow

interface CourseTypeDataSource {
    suspend fun insert(courseType: CourseTypeEntity)
    suspend fun insertAll(courseTypes: List<CourseTypeEntity>)

    fun getAll(): Flow<List<CourseTypeEntity>>
    fun getType(typeId: Int): Flow<CourseTypeEntity?>
}

class CourseTypeDataSourceImpl(
    private val dao: CourseTypeDao
) : CourseTypeDataSource {

    override suspend fun insert(courseType: CourseTypeEntity) {
        dao.insert(courseType)
    }

    override suspend fun insertAll(courseTypes: List<CourseTypeEntity>) {
        dao.insertAll(courseTypes)
    }

    override fun getAll(): Flow<List<CourseTypeEntity>> {
        return dao.getAll()
    }

    override fun getType(typeId: Int): Flow<CourseTypeEntity?> {
        return dao.getType(typeId)
    }
}