
package com.example.enlightapp.data.repository

import com.example.enlightapp.data.local.datasource.CourseDataSource
import com.example.enlightapp.data.local.datasource.CourseTypeDataSource
import com.example.enlightapp.data.local.datasource.ModuleDataSource
import com.example.enlightapp.data.local.datasource.UserCourseDataSource
import com.example.enlightapp.data.local.datasource.UserModuleDataSource
import com.example.enlightapp.data.mapper.toDomain
import com.example.enlightapp.data.mapper.toEntity
import com.example.enlightapp.data.mapper.toModuleEntity
import com.example.enlightapp.data.mapper.toUserModuleEntity
import com.example.enlightapp.data.remote.api.CourseApi
import com.example.enlightapp.data.remote.api.UserCourseApi
import com.example.enlightapp.data.remote.dto.CourseDto
import com.example.enlightapp.data.remote.dto.UserCourseModuleDto
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.UserCourse
import com.example.enlightapp.domain.model.UserCourseModule
import com.example.enlightapp.domain.repository.UserCourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class UserCourseRepositoryImpl(
    private val userCourseApi: UserCourseApi,
    private val courseApi: CourseApi,
    private val courseDataSource: CourseDataSource,
    private val courseTypeDataSource: CourseTypeDataSource,
    private val moduleDataSource: ModuleDataSource,
    private val userCourseDataSource: UserCourseDataSource,
    private val userModuleDataSource: UserModuleDataSource
) : UserCourseRepository {

    override fun observeUserCourses(
        userId: Int
    ): Flow<List<UserCourse>> {
        return combine(
            userCourseDataSource.getAllByUser(userId),
            courseDataSource.getAll(),
            courseTypeDataSource.getAll()
        ) { userCourses, courses, types ->

            val typesById = types.associateBy { it.typeId }

            val coursesById = courses.associate { entity ->
                entity.courseId to entity.toDomain(
                    typesById[entity.typeId]
                )
            }

            userCourses.mapNotNull { userCourse ->
                val course = coursesById[userCourse.courseId]
                    ?: return@mapNotNull null

                userCourse.toDomain(course)
            }
        }
    }

    override fun observeUserCourseModules(
        userId: Int,
        courseId: Int
    ): Flow<List<UserCourseModule>> {
        return combine(
            moduleDataSource.getAllByCourse(courseId),
            userModuleDataSource.getAllByCourse(userId, courseId)
        ) { modules, userModules ->

            val userModulesById = userModules.associateBy {
                it.moduleId
            }

            modules.mapNotNull { module ->
                val userModule = userModulesById[module.moduleId]
                    ?: return@mapNotNull null

                userModule.toDomain(module.toDomain())
            }
        }
    }

    override suspend fun refreshUserCourses(userId: Int) {
        val userCourses = userCourseApi.getUserCourses(userId)

        saveCourses(
            userCourses.map { it.userCourse.course }
        )

        userCourses.forEach { userCourse ->
            userCourseDataSource.enroll(
                userCourse.toEntity(userId)
            )
        }
    }

    override suspend fun refreshUserCourseModules(
        userId: Int,
        courseId: Int
    ) {
        val modules = userCourseApi.getUserCourseModules(
            userId = userId,
            courseId = courseId
        )

        if (modules.isNotEmpty()) {
            moduleDataSource.insertAll(
                modules.map { it.toModuleEntity(courseId) }
            )

            modules.forEach { module ->
                userModuleDataSource.insert(
                    module.toUserModuleEntity(userId)
                )
            }
        }
    }

    override suspend fun getRecommendations(
        userId: Int
    ): List<Course> {
        val recommendations = userCourseApi.getRecommendations(userId)

        saveCourses(recommendations)

        val typesById = recommendations
            .map { it.type.toEntity() }
            .associateBy { it.typeId }

        return recommendations.map { course ->
            course.toEntity().toDomain(
                typesById[course.type.id]
            )
        }
    }

    override suspend fun enrollOnCourse(
        userId: Int,
        courseId: Int
    ) {
        userCourseApi.enrollOnCourse(userId, courseId)

        refreshUserCourses(userId)
        refreshUserCourseModules(userId, courseId)
    }

    override suspend fun unenrollFromCourse(
        userId: Int,
        courseId: Int
    ) {
        userCourseApi.unenrollFromCourse(userId, courseId)

        val userCourse = userCourseDataSource
            .getAllByUser(userId)
            .first()
            .firstOrNull { it.courseId == courseId }

        if (userCourse != null) {
            userCourseDataSource.unenroll(userCourse)
        }
    }

    override suspend fun updateCourseStatus(
        userId: Int,
        courseId: Int,
        status: String
    ) {
        val normalizedStatus = status.uppercase()

        userCourseApi.updateCourseStatus(
            userId = userId,
            courseId = courseId,
            status = normalizedStatus
        )

        val userCourse = userCourseDataSource
            .getAllByUser(userId)
            .first()
            .firstOrNull { it.courseId == courseId }

        if (userCourse != null) {
            userCourseDataSource.enroll(
                userCourse.copy(
                    status = normalizedStatus,
                    dirty = false
                )
            )
        } else {
            refreshUserCourses(userId)
        }
    }

    override suspend fun updateModuleStatus(
        userId: Int,
        courseId: Int,
        moduleId: Int,
        status: String
    ) {
        val normalizedStatus = status.uppercase()

        userCourseApi.updateModuleStatus(
            userId = userId,
            courseId = courseId,
            moduleId = moduleId,
            status = normalizedStatus
        )

        val userModule = userModuleDataSource
            .getAllByCourse(userId, courseId)
            .first()
            .firstOrNull { it.moduleId == moduleId }

        if (userModule != null) {
            userModuleDataSource.updateStatus(
                userModule.copy(
                    status = normalizedStatus,
                    dirty = false
                )
            )
        } else {
            userModuleDataSource.insert(
                com.example.enlightapp.data.local.entity.UserModuleEntity(
                    userId = userId,
                    moduleId = moduleId,
                    status = normalizedStatus,
                    dirty = false
                )
            )
        }
    }

    private suspend fun saveCourses(courses: List<CourseDto>) {
        if (courses.isEmpty()) return

        val types = courses
            .map { it.type }
            .distinctBy { it.id }
            .map { it.toEntity() }

        val courseEntities = courses.map { it.toEntity() }

        courseTypeDataSource.insertAll(types)
        courseDataSource.insertAll(courseEntities)
    }
}
