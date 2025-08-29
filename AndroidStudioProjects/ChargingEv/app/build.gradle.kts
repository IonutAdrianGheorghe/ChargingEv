plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.compose")   // ← FĂRĂ version aici
}

android {
    namespace = "com.example.chargingev"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.chargingev"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "OCM_API_KEY", "\"975d07f8-7be8-4f4c-86a3-3ad65a394bce\"")
        buildConfigField("String", "GOOGLE_MAPS_KEY", "\"AIzaSyBN_SY0TYHGpkTo33RS_QgbHiykn7Ti1u0\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }


    buildFeatures { compose = true
        buildConfig = true}
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }

    // (opțional) evită conflicte de licențe
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Compose minim
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.1")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    //  Google Maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.maps.android:maps-compose:2.14.0")

    // Utils pentru polyline, distanțe, clustering etc.
    implementation("com.google.maps.android:android-maps-utils:3.8.2")

    // pozitia exacta
    implementation("com.google.android.gms:play-services-location:21.3.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}