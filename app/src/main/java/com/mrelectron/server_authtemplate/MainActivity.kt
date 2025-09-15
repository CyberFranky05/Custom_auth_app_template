package com.mrelectron.server_authtemplate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mrelectron.server_authtemplate.ui.features.Home.HomeScreen
import com.mrelectron.server_authtemplate.ui.features.Login.LoginScreen
import com.mrelectron.server_authtemplate.ui.features.Navigation.Home
import com.mrelectron.server_authtemplate.ui.features.Navigation.Login
import com.mrelectron.server_authtemplate.ui.features.Navigation.Signup
import com.mrelectron.server_authtemplate.ui.features.Singup.SignupScreen
import com.mrelectron.server_authtemplate.ui.theme.Server_AuthTemplateTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Server_AuthTemplateTheme {
                val navController = rememberNavController()
                NavHost(
                    startDestination = Signup,
                    navController = navController
                ) {

                    composable<Login> {
                        LoginScreen(
                            navController
                        )
                    }

                    composable<Signup> {
                        SignupScreen(
                           navController
                        )

                    }

                    composable<Home> {
                        HomeScreen("")
                    }
                }
            }
        }
    }
}


