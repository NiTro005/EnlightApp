package com.example.enlightapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.enlightapp.data.local.entity.ModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {

    @Upsert
    suspend fun insert(module: ModuleEntity)

    @Upsert
    suspend fun insertAll(modules: List<ModuleEntity>)

    @Query(
        "SELECT * FROM module " +
                "WHERE courseId = :courseId " +
                "ORDER BY serialNumber"
    )
    fun getAllByCourse(courseId: Int): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM module WHERE moduleId = :moduleId LIMIT 1")
    fun getById(moduleId: Int): Flow<ModuleEntity?>
}