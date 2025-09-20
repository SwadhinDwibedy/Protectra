package com.example.yodharaksha.features

import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.google.firebase.database.*

@Composable
fun EnvironmentScreen(navController: NavController) {
    val combustibleHistory = remember { mutableStateListOf<Float>() }
    val harmfulHistory = remember { mutableStateListOf<Float>() }
    val humidityHistory = remember { mutableStateListOf<Float>() }
    val temperatureHistory = remember { mutableStateListOf<Float>() }

    // Firebase listener
    LaunchedEffect(Unit) {
        val dbRef = FirebaseDatabase.getInstance("https://yodharaksha-default-rtdb.firebaseio.com/")
            .getReference("environment")

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.child("combustibleGases").getValue(Int::class.java)?.let {
                    combustibleHistory.add(it.toFloat())
                    if (combustibleHistory.size > 50) combustibleHistory.removeAt(0)
                }
                snapshot.child("harmfulGases").getValue(Int::class.java)?.let {
                    harmfulHistory.add(it.toFloat())
                    if (harmfulHistory.size > 50) harmfulHistory.removeAt(0)
                }
                snapshot.child("humidity").getValue(Int::class.java)?.let {
                    humidityHistory.add(it.toFloat())
                    if (humidityHistory.size > 50) humidityHistory.removeAt(0)
                }
                snapshot.child("tempreature").getValue(Int::class.java)?.let {
                    temperatureHistory.add(it.toFloat())
                    if (temperatureHistory.size > 50) temperatureHistory.removeAt(0)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("EnvironmentScreen", "Firebase Error: ${error.message}")
            }
        })
    }

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(com.example.yodharaksha.R.raw.medical))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1B2A))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Lottie Animation
            LottieAnimation(
                composition,
                progress,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Right: Radial Gauges
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SensorGauge("Combustible Gases", combustibleHistory.lastOrNull() ?: 0f, 50f)
                SensorGauge("Harmful Gases", harmfulHistory.lastOrNull() ?: 0f, 50f)
                SensorGauge("Humidity", humidityHistory.lastOrNull() ?: 0f, 100f)
                SensorGauge("Temperature", temperatureHistory.lastOrNull() ?: 0f, 50f)
            }
        }
    }
}

@Composable
fun SensorGauge(title: String, value: Float, maxValue: Float) {
    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(value) {
        animatedValue.animateTo(
            targetValue = value / maxValue,
            animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing)
        )
    }

    val sweepAngle = animatedValue.value * 270f
    val color = if (value > maxValue * 0.7f) Color(0xFFFF3D3D) else Color(0xFF00FFFF) // Red or Cyan neon

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(12.dp)
    ) {
        // Neon Title
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF00FFFF),
            modifier = Modifier.padding(bottom = 4.dp),
            style = androidx.compose.ui.text.TextStyle(
                shadow = Shadow(
                    color = Color(0xFF00FFFF),
                    offset = Offset(0f, 0f),
                    blurRadius = 12f
                )
            )
        )

        // Neon Value
        Text(
            text = "${value.toInt()}",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            modifier = Modifier.padding(bottom = 8.dp),
            style = androidx.compose.ui.text.TextStyle(
                shadow = Shadow(
                    color = color,
                    offset = Offset(0f, 0f),
                    blurRadius = 16f
                )
            )
        )

        Canvas(modifier = Modifier.size(120.dp).padding(4.dp)) {
            // Background Arc
            drawArc(
                color = Color(0xFF1B263B),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = 12f, cap = StrokeCap.Round)
            )
            // Foreground Arc
            drawArc(
                color = color,
                startAngle = 135f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 12f, cap = StrokeCap.Round)
            )
        }
    }
}
