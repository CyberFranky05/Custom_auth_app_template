package com.mrelectron.server_authtemplate.data.model

data class SignUpRequest(
    val name: String,
    val email: String,
    val password: String
)