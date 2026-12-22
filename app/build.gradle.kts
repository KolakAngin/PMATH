plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    id("kotlin-parcelize")
}

android {
    namespace = "com.syamsudinnoor.aft.aviation.pertamina"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.syamsudinnoor.aft.aviation.pertamina"
        minSdk = 23
        targetSdk = 36
        //versionCode = 2
        versionCode = 1
        versionName = "1.1.1"
        //versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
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

    buildFeatures{
        viewBinding = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    //implementation(libs.androidx.activity) // digantikan oleh activity-ktx
    //implementation(libs.androidx.constraintlayout) // Anda bisa hapus jika tidak pakai

    // --- DEPENDENSI BARU UNTUK ARSITEKTUR ---
    implementation(libs.androidx.activity.ktx) // Untuk by viewModels() di Activity
    implementation(libs.androidx.fragment.ktx) // Untuk by viewModels() di Fragment
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx) // Untuk lifecycleScope


    // --- Dependensi Room yang sudah ada ---
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.viewpager2)

    //PDF Document
    implementation(libs.itext7.core)

    //Splash Screen
    implementation(libs.androidx.core.splashscreen)
    //swipe refresh
    implementation(libs.androidx.swiperefreshlayout)

    implementation(libs.library)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)


}