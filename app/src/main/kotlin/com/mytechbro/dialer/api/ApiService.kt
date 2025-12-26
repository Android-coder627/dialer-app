package com.mytechbro.dialer.api

import com.mytechbro.dialer.model.LoginRequest
import com.mytechbro.dialer.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("api/auth/signin")
    suspend fun signin(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}
