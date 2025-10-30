plugins {
    //alias(libs.plugins.android.application)
    //alias(libs.plugins.google.services)
    id("com.android.application")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.sample_lottery"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.sample_lottery"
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
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Core Android dependencies
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // Firebase dependencies
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.messaging)
    
    // QR Code scanning
    implementation(libs.zxing.core)
    implementation(libs.zxing.android)
    
    // Image loading
    implementation(libs.glide)
    
    // Location services
    implementation(libs.location)
    
    // Permissions
    implementation(libs.permission)
    
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}