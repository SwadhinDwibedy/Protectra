package com.example.yodharaksha.navigation

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.yodharaksha.features.*

fun isUserLoggedIn(context: Context): Boolean {
    val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getBoolean("isLoggedIn", false)
}

fun setUserLoggedIn(context: Context, value: Boolean) {
    val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit().putBoolean("isLoggedIn", value).apply()
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier
    ) {

        // Splash Screen
        composable("splash") {
            SplashScreen(navController = navController) {
                if (isUserLoggedIn(context)) {
                    navController.navigate("main") {
                        popUpTo("splash") { inclusive = true }
                    }
                } else {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        }

        // Sign Up Screen
        composable("signup") {
            SignUpScreen(navController = navController) {
                setUserLoggedIn(context, true)
                navController.navigate("main") {
                    popUpTo("signup") { inclusive = true }
                }
            }
        }

        // Login Screen
        composable("login") {
            LoginScreen(navController = navController) {
                setUserLoggedIn(context, true)
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            }
        }

        // Main Screen (with 3 buttons: Safety, Environment, Location)
        composable("main") {
            MainScreen(navController = navController)
        }

        // Safety / Home Screen
        composable("home") {
            HomeScreen(navController = navController)
        }

        // Environment Screen
        composable("environment") {
            EnvironmentScreen(navController = navController)
        }

        // Location Screen
        composable("location") {
            LocationScreen(navController = navController)
        }
    }
}
