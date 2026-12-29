import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

fun readSarvamApiKey(): String {
    val envFile = rootProject.file(".env")
    if (!envFile.exists()) return ""
    val props = Properties()
    envFile.inputStream().use { props.load(it) }
    return props.getProperty("SARVAM_API_KEY", "").trim().trim('"')
}

android {
    namespace = "com.sarvam.prototype"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sarvam.prototype"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.1.1"

        buildConfigField("String", "SWALPA_ENDPOINT", "\"\"")
        val escapedKey = readSarvamApiKey().replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "SARVAM_API_KEY", "\"$escapedKey\"")
    }

    // Package the same offline place cards as the static web preview.
    sourceSets["main"].assets.srcDir(rootProject.file("web/assets/atlas"))

    buildTypes {
        // Distribute only this variant on the public website. It never embeds a developer key.
        create("publicDemo") {
            applicationIdSuffix = ".demo"
            buildConfigField("String", "SARVAM_API_KEY", "\"\"")
            buildConfigField("String", "SWALPA_ENDPOINT", "\"https://swalpa-swalpa-web.vercel.app/api/sarvam\"")
            isDebuggable = false
            matchingFallbacks += listOf("release")
        }
        release {
            isMinifyEnabled = false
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

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.okhttp)
}
