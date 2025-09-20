package com.example.yodharaksha.features

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.yodharaksha.R
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlin.math.sin

// ---------------- Health Metric Data ----------------
// ---------------- Health Metric Data ----------------
data class HealthMetric(
    val title: String,
    val value: String,
    val percentage: Double,
    val valuesForGraph: List<Float>
)

@Composable
fun HomeScreen(navController: NavController) {
    // ✅ Correct database instance with URL
    val database = Firebase.database("https://yodharaksha-default-rtdb.firebaseio.com/")
    val safetyRef = database.getReference("saftey") // ✅ no need to prefix "main" unless your node is inside it


    // Realtime Database states
    var bodyTemp by remember { mutableStateOf(36.5f) }
    var heartRate by remember { mutableStateOf(80) }
    var bloodPressure by remember { mutableStateOf("120/80") }
    var pulse by remember { mutableStateOf(75) }
    var oxygen by remember { mutableStateOf(98) }
    var ecg by remember { mutableStateOf(0.2f) }

    // Realtime Database listener
    LaunchedEffect(Unit) {
        safetyRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bodyTemp = snapshot.child("bodyTemp").getValue(Float::class.java) ?: 36.5f
                heartRate = snapshot.child("heartRate").getValue(Int::class.java) ?: 80
                bloodPressure = snapshot.child("bloodPressure").getValue(String::class.java) ?: "120/80"
                pulse = snapshot.child("pulse").getValue(Int::class.java) ?: 75
                oxygen = snapshot.child("oxygen").getValue(Int::class.java) ?: 98
                ecg = snapshot.child("ecg").getValue(Float::class.java) ?: 0.2f
            }

            override fun onCancelled(error: DatabaseError) {
                println("Failed to read data: ${error.message}")
            }
        })
    }

    // Sample data for graphs
    val metrics = listOf(
        HealthMetric("Body Temp", "$bodyTemp°C", (bodyTemp / 50.0).coerceIn(0.0, 1.0),
            listOf(36.2f, 36.4f, 36.7f, 37.0f, 37.2f, 37.4f, bodyTemp)),
        HealthMetric("Heart Rate", "$heartRate bpm", (heartRate / 200.0).coerceIn(0.0, 1.0),
            listOf(70f, 75f, 80f, 85f, 90f, heartRate.toFloat())),
        HealthMetric("Blood Pressure", bloodPressure, 0.7,
            listOf(110f, 115f, 120f, 125f, 130f, 120f)),
        HealthMetric("Pulse", "$pulse bpm", (pulse / 200.0).coerceIn(0.0, 1.0),
            listOf(65f, 70f, 72f, 75f, 78f, pulse.toFloat())),
        HealthMetric("Oxygen Level", "$oxygen%", (oxygen / 100.0).coerceIn(0.0, 1.0),
            listOf(96f, 97f, 95f, 94f, 92f, oxygen.toFloat())),
        HealthMetric("ECG", "$ecg", (ecg / 5.0).coerceIn(0.0, 1.0),
            listOf(0.1f, 0.3f, 0.6f, 0.9f, ecg))
    )

    // Background gradient
    val backgroundGradient = Brush.horizontalGradient(listOf(
        Color(0xFF0D1B2A),
        Color(0xFF1B263B),
        Color(0xFF415A77),
        Color(0xFFE0E1DD)
    ))

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(16.dp)
    ) {
        // Left Lottie animation
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(12.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF1B263B))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            NeonWaveBackground()
            LottieAnimationViewFromRaw(R.raw.select_man, modifier = Modifier.fillMaxSize(0.8f))
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Right metrics
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                val infiniteTransition = rememberInfiniteTransition()
                val animatedColor by infiniteTransition.animateColor(
                    initialValue = Color(0xFF00FFCC),
                    targetValue = Color(0xFFFF4081),
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1500, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )

                Text(
                    text = "Health Insights Panel",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = animatedColor,
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(8.dp),
                            clip = false
                        )
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    animatedColor.copy(alpha = 0.5f),
                                    animatedColor.copy(alpha = 0.2f)
                                )
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            items(metrics.size) { i ->
                ECGMetricCard(metrics[i])
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                NeonButton(text = "Go Back", gradient = Brush.horizontalGradient(listOf(Color(0xFF00FFCC), Color(0xFFFF4081))),
                    onClick = { navController.navigate("login") })
            }
        }
    }
}

// ------------------ ECG Metric Card ----------------
@Composable
fun ECGMetricCard(metric: HealthMetric) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1B263B).copy(alpha = 0.85f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(metric.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        DynamicColorGraph(metric)
        Spacer(modifier = Modifier.height(8.dp))
        Text(metric.value, color = getMetricTextColor(metric), fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

// ------------------ Dynamic Graph ----------------
@Composable
fun DynamicColorGraph(metric: HealthMetric) {
    val values = metric.valuesForGraph

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        if (values.size < 2) return@Canvas

        val widthStep = size.width / (values.size - 1)
        val maxVal = values.maxOrNull() ?: 1f
        val minVal = values.minOrNull() ?: 0f
        val range = (maxVal - minVal).coerceAtLeast(0.1f) // avoid division by zero

        for (i in 0 until values.size - 1) {
            val startX = i * widthStep
            val startY = size.height - ((values[i] - minVal) / range) * size.height
            val endX = (i + 1) * widthStep
            val endY = size.height - ((values[i + 1] - minVal) / range) * size.height

            val segmentValue = values[i + 1]
            val color = when (metric.title) {
                "Body Temp" -> if (segmentValue in 36f..37.5f) Color.Green else Color.Red
                "Heart Rate" -> if (segmentValue in 60f..100f) Color.Green else Color.Red
                "Pulse" -> if (segmentValue in 60f..100f) Color.Green else Color.Red
                "Oxygen Level" -> if (segmentValue >= 95f) Color.Green else Color.Red
                "Blood Pressure" -> {
                    val parts = metric.value.split("/")
                    if (parts.size == 2) {
                        val systolic = parts[0].toIntOrNull() ?: 0
                        val diastolic = parts[1].toIntOrNull() ?: 0
                        if (systolic in 90..120 && diastolic in 60..80) Color.Green else Color.Red
                    } else Color.Red
                }
                "ECG" -> if (segmentValue < 1f) Color.Green else Color.Red
                else -> Color.White
            }

            drawLine(
                color = color,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }
    }
}

// ------------------ Neon Button ----------------
@Composable
fun NeonButton(text: String, gradient: Brush, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(60.dp).shadow(8.dp, RoundedCornerShape(24.dp)),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(gradient, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            Text(text = text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

// ------------------ Lottie Animation ----------------
@Composable
fun LottieAnimationViewFromRaw(resId: Int, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resId))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
    LottieAnimation(composition, progress = { progress }, modifier = modifier)
}

// ------------------ Neon Wave ----------------
@Composable
fun NeonWaveBackground() {
    val infiniteTransition = rememberInfiniteTransition()
    val phase by infiniteTransition.animateFloat(0f, 2 * Math.PI.toFloat(), animationSpec = infiniteRepeatable(tween(4000)))

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val waveAmplitude = 20f
        val waveFrequency = 0.02f

        for (y in 0 until height.toInt() step 8) {
            val offsetY = y + sin(y * waveFrequency + phase) * waveAmplitude
            drawLine(start = Offset(0f, offsetY), end = Offset(width, offsetY), color = Color(0xFF00FFFF).copy(alpha = 0.1f), strokeWidth = 2f)
        }
    }
}

// ----------------- Decide text color -----------------
fun getMetricTextColor(metric: HealthMetric): Color {
    return when (metric.title) {
        "Body Temp" -> metric.value.replace("°C", "").toFloatOrNull()?.let { if (it in 36f..37.5f) Color.Green else Color.Red } ?: Color.White
        "Heart Rate" -> metric.value.replace(" bpm", "").toIntOrNull()?.let { if (it in 60..100) Color.Green else Color.Red } ?: Color.White
        "Blood Pressure" -> {
            val parts = metric.value.split("/")
            if (parts.size == 2) {
                val systolic = parts[0].toIntOrNull() ?: 0
                val diastolic = parts[1].toIntOrNull() ?: 0
                if (systolic in 90..120 && diastolic in 60..80) Color.Green else Color.Red
            } else Color.White
        }
        "Pulse" -> metric.value.replace(" bpm", "").toIntOrNull()?.let { if (it in 60..100) Color.Green else Color.Red } ?: Color.White
        "Oxygen Level" -> metric.value.replace("%", "").toIntOrNull()?.let { if (it >= 95) Color.Green else Color.Red } ?: Color.White
        "ECG" -> metric.value.toFloatOrNull()?.let { if (it < 1f) Color.Green else Color.Red } ?: Color.White
        else -> Color.White
    }
}
