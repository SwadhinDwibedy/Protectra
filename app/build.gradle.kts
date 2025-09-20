plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services") // Firebase Services
}

android {
    namespace = "com.example.yodharaksha"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.yodharaksha"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation("com.patrykandpatrick.vico:compose-m3:1.14.0")
// maps
    implementation("com.google.maps.android:maps-compose:2.11.1")
    implementation("com.google.android.gms:play-services-maps:18.1.0")


// Lottie ( only if you want to use Lottie animations)
    implementation("com.airbnb.android:lottie-compose:6.0.1")

// (optional, only if you want to use biometrics)
    implementation("androidx.biometric:biometric:1.2.0-alpha04")

// Jetpack Compose animation + navigation
    implementation ("androidx.navigation:navigation-compose:2.7.5")
    implementation ("androidx.compose.animation:animation:1.5.4")

// firebase intgration
    implementation(platform("com.google.firebase:firebase-bom:33.3.0")) // latest BOM
    implementation("com.google.firebase:firebase-auth") // Auth SDK
    implementation("com.google.firebase:firebase-database-ktx:21.0.0")


// Firestore
    implementation ("com.google.firebase:firebase-firestore-ktx")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.core)
    implementation(libs.assets)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}