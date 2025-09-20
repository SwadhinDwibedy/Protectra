package com.example.yodharaksha.features

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.yodharaksha.R

@Composable
fun MainScreen(navController: NavController) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0D1B2A),
            Color(0xFF1B263B),
            Color(0xFF415A77)
        )
    )

    val neonTransition = rememberInfiniteTransition(label = "neon")
    val neonColor by neonTransition.animateColor(
        initialValue = Color(0xFF39FF14),
        targetValue = Color(0xFFFF00FF),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neonColor"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Yodharaksha Dashboard",
                fontSize = 32.sp,
                color = neonColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Three Lottie buttons in a row (||| layout)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LottieCard(navController, "Safety", R.raw.saftey, "home", neonColor)
                LottieCard(navController, "Environment", R.raw.healthspinner, "environment", neonColor)
                LottieCard(navController, "Location", R.raw.world_map, "location", neonColor)
            }
        }
    }
}

@Composable
fun LottieCard(
    navController: NavController,
    title: String,
    rawRes: Int,
    targetScreen: String,
    neonColor: Color
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    Card(
        modifier = Modifier
            .size(width = 220.dp, height = 280.dp)
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .clickable { navController.navigate(targetScreen) },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B263B))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B263B).copy(alpha = 0.95f),
                            Color(0xFF415A77).copy(alpha = 0.95f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = progress,
                    modifier = Modifier.size(180.dp) // BIGGER Lottie
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    fontSize = 22.sp,
                    color = neonColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
