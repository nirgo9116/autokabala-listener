import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// Load credentials from local.properties (never committed to VCS).
val localProperties = Properties().also { props ->
    rootProject.file("local.properties")
        .takeIf { it.exists() }
        ?.inputStream()
        ?.use { props.load(it) }
}

android {
    namespace = "com.autokabala.listener"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.autokabala.listener"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // iCount API credentials injected at build time from local.properties.
        buildConfigField("String", "ICOUNT_USER",       "\"${localProperties.getProperty("icount.user", "")}\"")
        buildConfigField("String", "ICOUNT_API_KEY",    "\"${localProperties.getProperty("icount.apikey", "")}\"")
        buildConfigField("String", "ICOUNT_COMPANY_ID", "\"${localProperties.getProperty("icount.company", "")}\"")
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

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // Room (local database for payment records & client matching)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Ktor (iCount API networking)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.kotlinx.serialization.json)

    // ML Kit on-device text recognition (bundled model, no Play Services required).
    //
    // WHY NOT 'text-recognition-hebrew':
    //   The artifact 'com.google.mlkit:text-recognition-hebrew' does NOT exist in
    //   Google's Maven repository.  ML Kit's on-device recogniser supports five
    //   scripts: Latin, Chinese, Devanagari, Japanese, and Korean.  Hebrew (a
    //   Semitic script) is not among them, so there is no language-specific module.
    //
    // WHAT WE DO INSTEAD:
    //   • Use the standard 'text-recognition' (Latin model) — it reliably reads
    //     Arabic numerals, so payment amounts (e.g. ₪250) are extracted perfectly.
    //   • PaymentOcrParser applies Unicode-aware regex and Hebrew trigger-phrase
    //     heuristics on the raw OCR output to identify sender names.
    //   • If native Hebrew character recognition is required in future, consider
    //     Google Cloud Vision API (server-side) or Tesseract4Android with a Hebrew
    //     training corpus.
    implementation(libs.mlkit.text.recognition)

    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
