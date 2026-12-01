plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.upb.practica_dosapis"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.upb.practica_dosapis"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Consumo de API REST: Retrofit + Gson
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // Ver las peticiones en Logcat (filtro "OkHttp")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // Corrutinas: suspend y viewModelScope
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    // viewModel() dentro de Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    // Imágenes desde una URL (la foto del animal)
    implementation("io.coil-kt:coil-compose:2.7.0")
    // Room: base de datos local (SQLite) con anotaciones
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    // Íconos de Material (el corazón lleno y vacío)
    implementation("androidx.compose.material:material-icons-core:1.7.8")
}