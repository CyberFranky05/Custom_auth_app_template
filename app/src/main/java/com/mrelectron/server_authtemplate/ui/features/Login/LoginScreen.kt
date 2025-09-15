package com.mrelectron.server_authtemplate.ui.features.Login

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mrelectron.server_authtemplate.ui.BasicDialog
import com.mrelectron.server_authtemplate.ui.features.Navigation.Home
import com.mrelectron.server_authtemplate.ui.features.Navigation.Login
import com.mrelectron.server_authtemplate.ui.features.Navigation.Signup
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
        navController: NavController,
        viewModel: LoginViewModel = hiltViewModel()
) {
    val email = viewModel.email.collectAsStateWithLifecycle()
    val password = viewModel.password.collectAsStateWithLifecycle()

    val errorMessage = remember { mutableStateOf<String?>(null) }
    val loading = remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showDialog: Boolean by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {


        val uistate = viewModel.uiState.collectAsStateWithLifecycle()
        when (uistate.value) {
            is LoginViewModel.LoginEvent.Loading -> {
                loading.value = true
                errorMessage.value = null
            }

            is LoginViewModel.LoginEvent.Error -> {
                loading.value = false
                errorMessage.value = "Failed"
            }

            else -> {
                loading.value = false
                errorMessage.value = null
            }
        }

        LaunchedEffect(true) {
            viewModel.navigationEvent.collectLatest { event ->
                when (event) {
                    is LoginViewModel.LoginNavigationEvent.NavigateToHome -> {
                        navController.navigate(Home) {
                            popUpTo(Login) {
                                inclusive = true
                            }
                        }
                    }

                    LoginViewModel.LoginNavigationEvent.NavigateToSingup -> {
                        navController.navigate(Signup)
                    }

                    LoginViewModel.LoginNavigationEvent.ShowErrorDialog ->  {
                        showDialog = true
                    }

                    else -> {

                    }
                }
            }
        }

        OutlinedTextField(
            value = email.value,
            onValueChange = {viewModel.onEmailChange(it)},
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password.value,
            onValueChange = { viewModel.onPasswordChange(it) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick =  viewModel::onLoginClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Login with")

        Spacer(modifier = Modifier.height(8.dp))


        val context = LocalContext.current as ComponentActivity

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {viewModel.onFacebookClicked(context)}) {
                Text("Facebook")
            }
            Button(onClick = {viewModel.onGoogleClicked(context)}) {
                Text("Google")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Don't have an account?")
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(onClick = {viewModel.onSingupClicked()}) {
                Text("Sign Up")
            }
        }
    }

    if (showDialog) {

        ModalBottomSheet(
            onDismissRequest = { showDialog = false },
            sheetState = sheetState
        ) {


            BasicDialog(
                title = viewModel.error,
                discription = viewModel.errorDescription,
                onClick = {
                    scope.launch {
                        sheetState.hide()
                        showDialog = false
                    }
                }
            )
        }
    }

}
