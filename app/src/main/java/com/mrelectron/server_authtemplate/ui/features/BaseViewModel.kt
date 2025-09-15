package com.mrelectron.server_authtemplate.ui.features

import android.telecom.Call
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.mrelectron.server_authtemplate.data.Api
import com.mrelectron.server_authtemplate.data.auth.GoogleAuthProvider
import com.mrelectron.server_authtemplate.data.model.OauthRequest
import com.mrelectron.server_authtemplate.data.remote.ApiResponse
import com.mrelectron.server_authtemplate.data.remote.safeApiCall
import kotlinx.coroutines.launch

abstract class BaseViewModel(open val api: Api) : ViewModel() {
    var error : String  = ""
    var errorDescription  = ""

    private val googleAuthProvider = GoogleAuthProvider()

    private lateinit var  callbackMessage: CallbackManager


    abstract fun loading()
    abstract fun onGoogleError(msg: String)
    abstract fun onFacebookError(msg: String)
    abstract fun onSocialLoginSuccess(token: String)


    fun onFacebookClicked(context: ComponentActivity) {
        initiateFacebookLogin(context)
    }

    fun onGoogleClicked(context: ComponentActivity) {
        initiateGoogleLogin(context)
    }

    protected fun initiateGoogleLogin(context: ComponentActivity) {
        viewModelScope.launch {
            loading()
            try {
                val googleAccount = googleAuthProvider.singIn(
                    context,
                    CredentialManager.create(context)
                )

                val idToken = googleAccount.token
                if (!idToken.isNullOrEmpty()) {
                    fetchApiToken(idToken, "google") {
                        onGoogleError(it)
                    }
                } else {
                    onGoogleError("Google login failed: Empty token")
                }

            } catch (e: Throwable) {
                onGoogleError("Google login error: ${e.message}")
            }
        }
    }


    protected fun initiateFacebookLogin(context: ComponentActivity) {
        loading()
        callbackMessage = CallbackManager.Factory.create()
        LoginManager.getInstance()
            .registerCallback(callbackMessage, object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
                    fetchApiToken(loginResult.accessToken.token, "facebook") {
                        onFacebookError(it)
                    }
                }

                override fun onCancel() {
                    onFacebookError("Cancelled")
                }

                override fun onError(exception: FacebookException) {
                    onFacebookError("Failed: ${exception.message}")
                }
            })

        LoginManager.getInstance().logInWithReadPermissions(
            context,
            callbackMessage,
            listOf("public_profile", "email"),
        )
    }

    private fun fetchApiToken(token: String , provider: String , onError : (String) -> Unit) {
        // Implementation for fetching API token

        viewModelScope.launch {
            val request = OauthRequest(
                token = token , provider = provider
            )

            val res = safeApiCall{api.oauth(request)}

            when(res){
                is ApiResponse.Success -> {
                    onSocialLoginSuccess(res.data.token)
                }

                else -> {
                    val error = (res as? ApiResponse.Error)?.code
                    when(error){
                        401 -> {
                            onError("Invalid Credentials")
                        }

                        500 -> {
                            onError("Server Unreachable")
                        }

                        404 -> {
                            onError("Not Found")
                        }

                        else -> {
                            onError("Login Failed")
                        }
                    }
                }

            }
        }
    }
}


