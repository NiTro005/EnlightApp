package com.example.enlightapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.enlightapp.data.local.converter.TheoryConverter
import com.example.enlightapp.data.local.dao.CourseDao
import com.example.enlightapp.data.local.dao.CourseTypeDao
import com.example.enlightapp.data.local.dao.ModuleDao
import com.example.enlightapp.data.local.dao.UserCourseDao
import com.example.enlightapp.data.local.dao.UserDao
import com.example.enlightapp.data.local.dao.UserModuleDao
import com.example.enlightapp.data.local.entity.CourseEntity
import com.example.enlightapp.data.local.entity.CourseTypeEntity
import com.example.enlightapp.data.local.entity.ModuleEntity
import com.example.enlightapp.data.local.entity.UserCourseEntity
import com.example.enlightapp.data.local.entity.UserEntity
import com.example.enlightapp.data.local.entity.UserModuleEntity

@Database(
    entities = [
        UserEntity::class,
        CourseEntity::class,
        CourseTypeEntity::class,
        ModuleEntity::class,
        UserCourseEntity::class,
        UserModuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(TheoryConverter::class)
abstract class EnlightDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun courseDao(): CourseDao

    abstract fun userCourseDao(): UserCourseDao

    abstract fun moduleDao(): ModuleDao

    abstract fun userModuleDao(): UserModuleDao

    abstract fun courseTypeDao(): CourseTypeDao

    companion object {

        @Volatile
        private var instance: EnlightDatabase? = null

        fun getDatabase(context: Context): EnlightDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EnlightDatabase::class.java,
                    "enlight_database.db"
                )
                    .build()
                    .also { instance = it }
            }
        }
    }
}