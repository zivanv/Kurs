plugins {
    alias(libs.plugins.android.application)
}

fun loadEnvValue(name: String): String {
    val envFile = rootProject.file(".env")
    if (!envFile.exists()) return ""

    return envFile.readLines()
        .asSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .mapNotNull { line ->
            val delimiterIndex = line.indexOf('=')
            if (delimiterIndex <= 0) return@mapNotNull null

            val key = line.substring(0, delimiterIndex).trim()
            val value = line.substring(delimiterIndex + 1).trim().removeSurrounding("\"")
            if (key == name) value else null
        }
        .firstOrNull()
        .orEmpty()
}

val apiNinjasKey = loadEnvValue("API_NINJAS_KEY")

android {
    namespace = "com.example.cursed"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.cursed"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_NINJAS_KEY", "\"$apiNinjasKey\"")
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
    buildFeatures {
        buildConfig = true
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.conscrypt.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
