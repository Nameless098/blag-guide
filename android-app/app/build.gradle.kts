plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.blagguide.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.blagguide.app"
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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    // Room 2.8.5 (именно 2.x для полной поддержки Java и annotationProcessor!)
    implementation("androidx.room:room-runtime:2.8.5")
    annotationProcessor("androidx.room:room-compiler:2.8.5")
    // Сеть (Retrofit + Gson)
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    // Загрузка фото (Glide)
    implementation("com.github.bumptech.glide:glide:5.0.10")
    // Векторная карта MapLibre Native (вместо osmdroid)
    implementation("org.maplibre.gl:android-sdk:13.0.1")
}