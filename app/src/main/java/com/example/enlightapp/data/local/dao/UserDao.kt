package com.example.enlightapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.enlightapp.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM user WHERE userId = :userId LIMIT 1")
    fun getUser(userId: Int): Flow<UserEntity?>

    @Query("SELECT * FROM user ORDER BY userId LIMIT 1")
    suspend fun getFirstUser(): UserEntity?
}
