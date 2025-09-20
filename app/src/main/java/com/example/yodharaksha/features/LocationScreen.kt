package com.example.yodharaksha.features

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

@Composable
fun LocationScreen(navController: NavController) {
    // ✅ Connect to your Firebase Realtime Database with explicit URL
    val database = Firebase.database("https://yodharaksha-default-rtdb.firebaseio.com/")
    val locationRef = database.getReference("environment/location")

    // ✅ States for location values (fallback defaults)
    var latitude by remember { mutableStateOf(20.223325) }
    var longitude by remember { mutableStateOf(85.774675) }

    // ✅ Camera position state
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(latitude, longitude), 12f)
    }

    // ✅ Listen for location updates from Firebase
    LaunchedEffect(Unit) {
        locationRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lat = snapshot.child("latitude").getValue(Double::class.java)
                val lng = snapshot.child("longitude").getValue(Double::class.java)

                if (lat != null && lng != null) {
                    latitude = lat
                    longitude = lng

                    // Smoothly move camera when location updates
                    cameraPositionState.move(CameraUpdateFactory.newLatLng(LatLng(lat, lng)))
                }
            }

            override fun onCancelled(error: DatabaseError) {
                println("Failed to read location: ${error.message}")
            }
        })
    }

    // ✅ Google Map UI
    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            Marker(
                state = MarkerState(position = LatLng(latitude, longitude)),
                title = "Current Location",
                snippet = "Live from Firebase"
            )
        }
    }
}
