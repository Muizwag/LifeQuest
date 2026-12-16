plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.dayx.lifequest"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.dayx.lifequest"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            // Release builds run much smoother than debug builds: optimized code, no debug overhead.
            isMinifyEnabled = true
            isShrinkResources = true
            // proguard-rules.pro keeps the translation files, which the app finds by name (see that file)
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // signed with the debug key so you can install it directly without creating a keystore
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        // leaves out the extra "is this null?" checks the compiler adds to every function: a little less work at runtime
        freeCompilerArgs += listOf("-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions")
    }
    buildFeatures { compose = true }
    // files from the libraries that the app does not need
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    // Installs the "baseline profile" (see baseline-prof.txt) on the phone, so the release app starts faster
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")

    // ML Kit Image Labeling (used for on-device photo proof checking)
    implementation("com.google.mlkit:image-labeling:17.0.9")
}