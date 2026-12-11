package com.example.enlightapp.data.remote

import com.example.enlightapp.data.remote.api.AiApi
import com.example.enlightapp.data.remote.api.CourseApi
import com.example.enlightapp.data.remote.api.UserApi
import com.example.enlightapp.data.remote.api.UserCourseApi

object ApiProvider {

    private val httpClient by lazy {
        HttpClientFactory.create()
    }

    val courseApi by lazy {
        CourseApi(httpClient)
    }

    val userApi by lazy {
        UserApi(httpClient)
    }

    val userCourseApi by lazy {
        UserCourseApi(httpClient)
    }

    val aiApi by lazy {
        AiApi(httpClient)
    }
}