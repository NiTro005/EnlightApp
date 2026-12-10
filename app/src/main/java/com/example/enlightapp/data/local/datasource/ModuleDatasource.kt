package com.example.enlightapp.data.local.datasource

import com.example.enlightapp.data.local.dao.ModuleDao
import com.example.enlightapp.data.local.entity.ModuleEntity
import kotlinx.coroutines.flow.Flow

interface ModuleDataSource {
    suspend fun insert(module: ModuleEntity)
    suspend fun insertAll(modules: List<ModuleEntity>)

    fun getAllByCourse(courseId: Int): Flow<List<ModuleEntity>>
    fun getById(moduleId: Int): Flow<ModuleEntity?>
}

class ModuleDataSourceImpl(
    private val dao: ModuleDao
) : ModuleDataSource {

    override suspend fun insert(module: ModuleEntity) {
        dao.insert(module)
    }

    override suspend fun insertAll(modules: List<ModuleEntity>) {
        dao.insertAll(modules)
    }

    override fun getAllByCourse(courseId: Int): Flow<List<ModuleEntity>> {
        return dao.getAllByCourse(courseId)
    }

    override fun getById(moduleId: Int): Flow<ModuleEntity?> {
        return dao.getById(moduleId)
    }
}