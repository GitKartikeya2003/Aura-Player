plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt") // Or id("com.google.devtools.ksp") if you prefer KSP
    id("com.google.dagger.hilt.android")
    kotlin("plugin.serialization") version "2.1.0"
}

android {
    namespace = "com.example.videoplayer"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.videoplayer"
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

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //exoplayer
    implementation("androidx.media3:media3-exoplayer:1.7.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.7.1")
    implementation("androidx.media3:media3-ui:1.7.1")
    implementation("androidx.media3:media3-ui-compose:1.7.1")

    implementation("com.google.dagger:hilt-android:2.51.1") // Use the same version as the plugin
    kapt("com.google.dagger:hilt-compiler:2.51.1") // For kapt
    // OR if you are using KSP:
    // ksp("com.google.dagger:hilt-compiler:2.51.1")

    // For Hilt ViewModel integration (optional, but commonly used)
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0") // Or latest version

    // For Hilt WorkManager integration (optional)
    implementation("androidx.hilt:hilt-work:1.2.0") // Or latest version
    kapt("androidx.hilt:hilt-compiler:1.2.0") // Or latest version for kapt
    // OR if you are using KSP for WorkManager extensions:
    // ksp("androidx.hilt:hilt-compiler:1.2.0")

    //pending intent crashing fix
    implementation("androidx.work:work-runtime-ktx:2.7.1")


    // Jetpack Compose Integration
    implementation ("androidx.navigation:navigation-compose:+")





    // Testing Navigation
    androidTestImplementation ("androidx.navigation:navigation-testing:+")
    // Testing Hilt
    androidTestImplementation ("com.google.dagger:hilt-android-testing:+")
    kaptAndroidTest ("com.google.dagger:hilt-android-compiler:+")


    implementation("com.google.accompanist:accompanist-permissions:+")

    //Coil
    implementation("io.coil-kt:coil-compose:2.7.0") // For Jetpack Compose
    implementation("io.coil-kt:coil-video:2.7.0")   // For video frame support


    implementation("androidx.compose.material:material-icons-core:+")
    implementation("androidx.compose.material:material-icons-extended:+")




}

