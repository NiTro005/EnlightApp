package com.example.enlightapp.data.repository

import com.example.enlightapp.data.local.datasource.CourseDataSource
import com.example.enlightapp.data.local.datasource.CourseTypeDataSource
import com.example.enlightapp.data.local.datasource.ModuleDataSource
import com.example.enlightapp.data.mapper.toDomain
import com.example.enlightapp.data.mapper.toEntity
import com.example.enlightapp.data.remote.api.CourseApi
import com.example.enlightapp.data.remote.dto.CourseDto
import com.example.enlightapp.domain.model.Course
import com.example.enlightapp.domain.model.CourseModule
import com.example.enlightapp.domain.model.CourseType
import com.example.enlightapp.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CourseRepositoryImpl(
    private val courseApi: CourseApi,
    private val courseDataSource: CourseDataSource,
    private val courseTypeDataSource: CourseTypeDataSource,
    private val moduleDataSource: ModuleDataSource
) : CourseRepository {

    override fun observeCourses(): Flow<List<Course>> {
        return combine(
            courseDataSource.getAll(),
            courseTypeDataSource.getAll()
        ) { courses, types ->
            val typesById = types.associateBy { it.typeId }

            courses.map { course ->
                course.toDomain(typesById[course.typeId])
            }
        }
    }

    override fun observeCourse(courseId: Int): Flow<Course?> {
        return combine(
            courseDataSource.getById(courseId),
            courseTypeDataSource.getAll()
        ) { course, types ->
            val courseType = course?.typeId?.let { typeId ->
                types.firstOrNull { it.typeId == typeId }
            }

            course?.toDomain(courseType)
        }
    }

    override fun observeCourseTypes(): Flow<List<CourseType>> {
        return courseTypeDataSource.getAll().map { types ->
            types.map { it.toDomain() }
        }
    }

    override fun observeCourseModules(
        courseId: Int
    ): Flow<List<CourseModule>> {
        return moduleDataSource.getAllByCourse(courseId).map { modules ->
            modules.map { it.toDomain() }
        }
    }

    override suspend fun refreshCourses(
        query: String?,
        typeId: Int?,
        difficulty: String?,
        limit: Int
    ) {
        val courses = if (
            query != null || typeId != null || difficulty != null
        ) {
            courseApi.getCoursesWithFilters(
                query = query,
                typeId = typeId,
                difficulty = difficulty,
                limit = limit
            )
        } else {
            courseApi.getAllCourses(limit)
        }

        saveCourses(courses)
    }

    override suspend fun refreshCourse(courseId: Int) {
        val course = courseApi.getCourse(courseId)
        saveCourses(listOf(course))
    }

    override suspend fun refreshCourseModules(courseId: Int) {
        val localCourse = courseDataSource.getById(courseId).first()

        if (localCourse == null) {
            refreshCourse(courseId)
        }

        val modules = courseApi.getCourseModules(courseId)

        moduleDataSource.insertAll(
            modules.map { it.toEntity(courseId) }
        )
    }

    override suspend fun likeCourse(courseId: Int) {
        courseApi.likeCourse(courseId)
        refreshCourse(courseId)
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