package com.mrelectron.server_authtemplate.data

import com.mrelectron.server_authtemplate.data.model.AuthResponse
import com.mrelectron.server_authtemplate.data.model.LoginRequest
import com.mrelectron.server_authtemplate.data.model.OauthRequest
import com.mrelectron.server_authtemplate.data.model.SignUpRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface Api {
    // Simple test endpoint
    @GET("food")
    suspend fun getFood(): List<String>


    @POST("/auth/singup")
    suspend fun singup(@Body request: SignUpRequest): Response<AuthResponse>

    @POST("/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("/auth/oauth")
    suspend fun oauth(@Body request: OauthRequest): Response<AuthResponse>

}