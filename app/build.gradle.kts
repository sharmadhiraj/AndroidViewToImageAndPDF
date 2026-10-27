plugins {
    id("com.android.application")
}

android {
    namespace = "com.sharmadhiraj.androidviewtoimageandpdf"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.sharmadhiraj.androidviewtoimageandpdf"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.core:core-ktx:1.19.1")
}
