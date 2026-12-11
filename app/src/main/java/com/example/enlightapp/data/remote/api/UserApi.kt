package com.example.enlightapp.data.remote.api

import com.example.enlightapp.data.remote.dto.UserDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class UserApi(
    private val client: HttpClient
) {

    suspend fun getDefaultUser(): UserDto {
        return client.get("users/default").body()
    }
}