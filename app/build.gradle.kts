plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.conflux"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.conflux"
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // ViewModel & LiveData
    implementation ("androidx.lifecycle:lifecycle-viewmodel:2.10.0")
    implementation ("androidx.lifecycle:lifecycle-livedata:2.8.5")

// Room Database
    implementation ("androidx.room:room-runtime:2.6.1")
    annotationProcessor ("androidx.room:room-compiler:2.6.1")

// Navigation Component
    implementation ("androidx.navigation:navigation-fragment:2.7.7")
    implementation ("androidx.navigation:navigation-ui:2.7.7")

// Material Components
    implementation ("com.google.android.material:material:1.12.0")

// Glide (untuk load gambar)
    implementation ("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.16.0")

// RecyclerView
    implementation ("androidx.recyclerview:recyclerview:1.3.2")

// CardView
    implementation ("androidx.cardview:cardview:1.0.0")

// Untuk mengakses storage (jika perlu simpan file)
    implementation ("androidx.appcompat:appcompat:1.6.1")

    implementation("de.hdodenhof:circleimageview:3.1.0")

    implementation("androidx.work:work-runtime:2.9.0")
}