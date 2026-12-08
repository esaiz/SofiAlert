plugins {
    id("com.android.application")
}

android {
    namespace = "com.lacronicadesdeelsofa.sofialert"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.lacronicadesdeelsofa.sofialert"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
