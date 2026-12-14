
package com.example.enlightapp.di

import android.content.Context
import com.example.enlightapp.data.local.database.EnlightDatabase
import com.example.enlightapp.data.local.datasource.CourseDataSourceImpl
import com.example.enlightapp.data.local.datasource.CourseTypeDataSourceImpl
import com.example.enlightapp.data.local.datasource.ModuleDataSourceImpl
import com.example.enlightapp.data.local.datasource.UserCourseDataSourceImpl
import com.example.enlightapp.data.local.datasource.UserDataSourceImpl
import com.example.enlightapp.data.local.datasource.UserModuleDataSourceImpl
import com.example.enlightapp.data.remote.HttpClientFactory
import com.example.enlightapp.data.remote.api.AiApi
import com.example.enlightapp.data.remote.api.CourseApi
import com.example.enlightapp.data.remote.api.UserApi
import com.example.enlightapp.data.remote.api.UserCourseApi
import com.example.enlightapp.data.repository.AiRepositoryImpl
import com.example.enlightapp.data.repository.CourseRepositoryImpl
import com.example.enlightapp.data.repository.UserCourseRepositoryImpl
import com.example.enlightapp.data.repository.UserRepositoryImpl
import com.example.enlightapp.domain.repository.AiRepository
import com.example.enlightapp.domain.repository.CourseRepository
import com.example.enlightapp.domain.repository.UserCourseRepository
import com.example.enlightapp.domain.repository.UserRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    // -------------------------
    // Local database
    // -------------------------

    private val database: EnlightDatabase by lazy {
        EnlightDatabase.getDatabase(appContext)
    }

    // -------------------------
    // Local data sources
    // -------------------------

    private val courseDataSource by lazy {
        CourseDataSourceImpl(database.courseDao())
    }

    private val courseTypeDataSource by lazy {
        CourseTypeDataSourceImpl(database.courseTypeDao())
    }

    private val moduleDataSource by lazy {
        ModuleDataSourceImpl(database.moduleDao())
    }

    private val userDataSource by lazy {
        UserDataSourceImpl(database.userDao())
    }

    private val userCourseDataSource by lazy {
        UserCourseDataSourceImpl(database.userCourseDao())
    }

    private val userModuleDataSource by lazy {
        UserModuleDataSourceImpl(database.userModuleDao())
    }

    // -------------------------
    // Network client
    // -------------------------

    private val httpClient by lazy {
        HttpClientFactory.create()
    }

    // -------------------------
    // Remote APIs
    // -------------------------

    private val courseApi by lazy {
        CourseApi(httpClient)
    }

    private val userApi by lazy {
        UserApi(httpClient)
    }

    private val userCourseApi by lazy {
        UserCourseApi(httpClient)
    }

    private val aiApi by lazy {
        AiApi(httpClient)
    }

    // -------------------------
    // Repositories
    // -------------------------

    val courseRepository: CourseRepository by lazy {
        CourseRepositoryImpl(
            courseApi = courseApi,
            courseDataSource = courseDataSource,
            courseTypeDataSource = courseTypeDataSource,
            moduleDataSource = moduleDataSource
        )
    }

    val userRepository: UserRepository by lazy {
        UserRepositoryImpl(
            userApi = userApi,
            userDataSource = userDataSource
        )
    }

    val userCourseRepository: UserCourseRepository by lazy {
        UserCourseRepositoryImpl(
            userCourseApi = userCourseApi,
            courseDataSource = courseDataSource,
            courseTypeDataSource = courseTypeDataSource,
            moduleDataSource = moduleDataSource,
            userCourseDataSource = userCourseDataSource,
            userModuleDataSource = userModuleDataSource
        )
    }

    val aiRepository: AiRepository by lazy {
        AiRepositoryImpl(
            aiApi = aiApi,
            courseDataSource = courseDataSource,
            courseTypeDataSource = courseTypeDataSource
        )
    }
}
