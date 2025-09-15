package com.mrelectron.server_authtemplate.ui.features.Login

import androidx.lifecycle.viewModelScope
import com.mrelectron.server_authtemplate.data.Api
import com.mrelectron.server_authtemplate.data.model.LoginRequest
import com.mrelectron.server_authtemplate.data.model.SignUpRequest
import com.mrelectron.server_authtemplate.data.remote.ApiResponse
import com.mrelectron.server_authtemplate.data.remote.safeApiCall
import com.mrelectron.server_authtemplate.ui.features.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    override val api: Api
): BaseViewModel(api){

    private val _uiState = MutableStateFlow<LoginEvent>(LoginEvent.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableStateFlow<LoginNavigationEvent?>(null)
    val navigationEvent = _navigationEvent.asStateFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    fun onEmailChange(newEmail: String){
        _email.value = newEmail
    }

    fun onPasswordChange(newPassword: String){
        _password.value = newPassword
    }



    fun onSingupClicked(){
        viewModelScope.launch {
            _navigationEvent.value = LoginNavigationEvent.NavigateToSingup
        }
    }


    fun onLoginClicked(){

        viewModelScope.launch {
            _uiState.value = LoginEvent.Loading
            val response = safeApiCall {
                api.login(
                    LoginRequest(
                        email = email.value,
                        password = password.value
                    )
                )
            }

            when(response){
                is ApiResponse.Success -> {
                    _uiState.value = LoginEvent.Success
                    _navigationEvent.value = LoginNavigationEvent.NavigateToHome
                }

                else -> {
                    _uiState.value = LoginEvent.Error
                    _navigationEvent.value = LoginNavigationEvent.ShowErrorDialog
                }
            }

            _uiState.value = LoginEvent.Success
            _navigationEvent.tryEmit(LoginNavigationEvent.NavigateToHome)
        }
    }

    override fun loading() {
        viewModelScope.launch {
            _uiState.value = LoginEvent.Loading
        }
    }

    override fun onGoogleError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Google Login failed"
            _uiState.value = LoginEvent.Error
            _navigationEvent.value = LoginNavigationEvent.ShowErrorDialog
        }
    }

    override fun onFacebookError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Facebook Login failed"
            _uiState.value = LoginEvent.Error
            _navigationEvent.value = LoginNavigationEvent.ShowErrorDialog
        }
    }

    override fun onSocialLoginSuccess(token: String) {
        viewModelScope.launch {
            _uiState.value = LoginEvent.Success
            _navigationEvent.value = LoginNavigationEvent.NavigateToHome
        }
    }


    sealed class LoginNavigationEvent{
        object NavigateToSingup: LoginNavigationEvent()
        object NavigateToHome: LoginNavigationEvent()
        object ShowErrorDialog: LoginNavigationEvent()
    }

    sealed class LoginEvent{
        object Nothing: LoginEvent()
        object Loading: LoginEvent()
        object Success: LoginEvent()
        object Error: LoginEvent()
    }

}