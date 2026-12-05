plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val vName = (project.findProperty("versionName") as String?) ?: "0.1.0-beta"
val vCode = (project.findProperty("versionCode") as String?)?.toIntOrNull() ?: 1
// Isi lewat -PadmobAppId=... saat rilis. Default = ID uji milik Google (tidak menghasilkan pendapatan).
val admobAppId = (project.findProperty("admobAppId") as String?)?.takeIf { it.isNotBlank() } ?: "ca-app-pub-3940256099942544~3347511713"

android {
    namespace = "com.kazamatech.zevora"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.kazamatech.zevora"
        minSdk = 26
        targetSdk = 34
        versionCode = vCode
        versionName = vName
        manifestPlaceholders["admobAppId"] = admobAppId
    }

    signingConfigs {
        create("release") {
            val ks = System.getenv("ZEVORA_KEYSTORE_FILE")
            if (ks != null && file(ks).exists()) {
                storeFile = file(ks)
                storePassword = System.getenv("ZEVORA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ZEVORA_KEY_ALIAS")
                keyPassword = System.getenv("ZEVORA_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val rel = signingConfigs.getByName("release")
            // Tanpa keystore rahasia, APK ditandatangani debug key agar tetap bisa dipasang (beta).
            signingConfig = if (rel.storeFile != null) rel else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    lint { abortOnError = false; checkReleaseBuilds = false }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.google.android.gms:play-services-ads:23.3.0")
}
