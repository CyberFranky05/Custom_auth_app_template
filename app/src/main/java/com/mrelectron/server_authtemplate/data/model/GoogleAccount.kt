package com.mrelectron.server_authtemplate.data.model

import com.facebook.AccessToken

data class GoogleAccount (
    val token: String,
    val displayName: String ,
    val profileUri: String?
)