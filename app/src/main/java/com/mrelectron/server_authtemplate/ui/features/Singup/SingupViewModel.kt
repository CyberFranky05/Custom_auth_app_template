package com.mrelectron.server_authtemplate.ui.features.Singup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mrelectron.server_authtemplate.data.Api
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
class SingupViewModel @Inject constructor(
    override val api: Api
): BaseViewModel(api){

    private val _uiState = MutableStateFlow<SingupEvent>(SingupEvent.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableStateFlow<SingupNavigationEvent?>(null)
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

    fun onNameChange(newName:String){
        _name.value = newName
    }

    fun onLoginClick(){
        viewModelScope.launch {
            _navigationEvent.value = SingupNavigationEvent.NavigateToLogin
        }
    }


    fun onSingupClicked(){

        viewModelScope.launch {
            _uiState.value = SingupEvent.Loading
            val response = safeApiCall {
                api.singup(
                    SignUpRequest(
                        name = name.value,
                        email = email.value,
                        password = password.value
                    )
                )
            }

            when(response){
                is ApiResponse.Success -> {
                    _uiState.value = SingupEvent.Success
                    _navigationEvent.value = SingupNavigationEvent.NavigateToHome
                }

                else -> {
                    _uiState.value = SingupEvent.Error
                    _navigationEvent.value = SingupNavigationEvent.ShowErrorDialog
                }
            }

            _uiState.value = SingupEvent.Success
            _navigationEvent.tryEmit(SingupNavigationEvent.NavigateToHome)
        }
    }

    override fun loading() {
        viewModelScope.launch {
            _uiState.value = SingupEvent.Loading
        }
    }

    override fun onGoogleError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Google sign in failed"
            _uiState.value = SingupEvent.Error
            _navigationEvent.value = SingupNavigationEvent.ShowErrorDialog
        }
    }

    override fun onFacebookError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Facebook sign in failed"
            _uiState.value = SingupEvent.Error
            _navigationEvent.value = SingupNavigationEvent.ShowErrorDialog
        }
    }

    override fun onSocialLoginSuccess(token: String) {
        viewModelScope.launch {
            _uiState.value = SingupEvent.Success
            _navigationEvent.value = SingupNavigationEvent.NavigateToHome
        }
    }


    sealed class SingupNavigationEvent{
        object NavigateToLogin: SingupNavigationEvent()
        object NavigateToHome: SingupNavigationEvent()
        object ShowErrorDialog: SingupNavigationEvent()
    }

    sealed class SingupEvent{
        object Nothing: SingupEvent()
        object Loading: SingupEvent()
        object Success: SingupEvent()
        object Error: SingupEvent()
    }

}