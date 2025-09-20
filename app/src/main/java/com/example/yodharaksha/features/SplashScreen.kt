package com.example.yodharaksha.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.yodharaksha.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    onLoginSuccess: () -> Unit
) {
    // Load Lottie animation
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.namaste_india)
    )

    // Animate Lottie
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1
    )

    // Navigate after delay
    LaunchedEffect(Unit) {
        delay(2500) // keep splash visible a bit longer
        navController.navigate("signup") {
            popUpTo("splash") { inclusive = true }
        }
    }

    // Dark gradient background with depth
    val gradientBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0D1B2A), // Navy Black
            Color(0xFF1B263B), // Deep Blue Gray
            Color(0xFF415A77), // Muted Steel Blue
            Color(0xFFE0E1DD)  // Soft Gray highlight at bottom
        )
    )

    // Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBackground),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val animationSize: Dp = this.maxWidth * 0.6f
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(animationSize)
            )
        }
    }
}
