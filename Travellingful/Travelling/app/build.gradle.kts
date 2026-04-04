import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val localProperties = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        localFile.inputStream().use { load(it) }
    }
}

fun readSecret(name: String): String {
    return (localProperties.getProperty(name)
        ?: System.getenv(name)
        ?: "")
        .replace("\"", "\\\"")
}

android {
    namespace = "com.example.travelling"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.travelling"
        minSdk = 25
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SMTP_HOST", "\"${readSecret("SMTP_HOST")}\"")
        buildConfigField("String", "SMTP_PORT", "\"${readSecret("SMTP_PORT")}\"")
        buildConfigField("String", "SENDER_EMAIL", "\"${readSecret("SENDER_EMAIL")}\"")
        buildConfigField("String", "SENDER_PASSWORD", "\"${readSecret("SENDER_PASSWORD")}\"")
        buildConfigField("String", "SENDER_NAME", "\"${readSecret("SENDER_NAME")}\"")
        buildConfigField("String", "OPENROUTER_API_KEY", "\"${readSecret("OPENROUTER_API_KEY")}\"")
        buildConfigField("String", "OPENROUTER_MODEL", "\"${readSecret("OPENROUTER_MODEL")}\"")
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

    packaging {
        resources {
            excludes += setOf(
                "META-INF/NOTICE.md",
                "META-INF/LICENSE.md",
                "META-INF/NOTICE",
                "META-INF/LICENSE",
                "META-INF/DEPENDENCIES"
            )
        }
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // Room
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    
    // Lifecycle
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    
    // Navigation
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    
    // Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // Email (SMTP)
    implementation(libs.android.mail)
    implementation(libs.android.activation)
    
    // UI
    implementation(libs.glide)
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    implementation(libs.viewpager2)
    implementation(libs.fragment)
    implementation(libs.swiperefreshlayout)
    implementation(libs.zxing.core)
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
