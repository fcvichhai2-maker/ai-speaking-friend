plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.aispeakingfriend.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aispeakingfriend.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 11
        versionName = "2.4.1"

        // Configure your deployed backend HTTPS URL via gradle property -PBACKEND_BASE_URL=...
        val backendUrl = (project.findProperty("BACKEND_BASE_URL") as String?)
            ?: "https://ai-speaking-friend-backend-59a9.onrender.com"
        buildConfigField("String", "BACKEND_BASE_URL", "\"$backendUrl\"")
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug-signing.p12")
            storePassword = "android"
            keyAlias = "aispeakingfriend"
            keyPassword = "android"
            storeType = "PKCS12"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    testImplementation("junit:junit:4.13.2")
}
