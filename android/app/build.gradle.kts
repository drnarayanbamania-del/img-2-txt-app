plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// A debug build packs every ABI (~76 MB). Pass -PabiFilter=arm64-v8a to ship just that
// slice (~29 MB) for a modern phone; with no property nothing is filtered.
val abiFilter: String? = (project.findProperty("abiFilter") as String?)
    ?.takeIf { it.isNotBlank() }

// Pro unlock config. A build for real users passes the owner's values:
//   ./gradlew :app:assembleDebug -PproUpiId=owner@okaxis -PproPriceInr=149
// Without them the app ships the placeholder UPI ID, so the pay buttons stay hidden and only
// the admin PIN unlocks Pro (see ProPurchaseRepository.upiConfigured).
fun buildConfigString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val proUpiId: String = (project.findProperty("proUpiId") as String?)
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: "SET-YOUR-UPI-ID@bank"

val proPriceInr: String = (project.findProperty("proPriceInr") as String?)
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: "350"

// The subscription verifier. Pro is only unlocked by a token this service signs, so the APK
// has to know where it lives; -PproApiBaseUrl points a build at production.
val proApiBaseUrl: String = (project.findProperty("proApiBaseUrl") as String?)
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: "https://bamania-s-writing-to-text-pro-verifier-37xk54-preview.freebuff.site"

android {
    namespace = "com.handwritingtotext.aitricker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.handwritingtotext"
        minSdk = 24
        targetSdk = 35
        versionCode = 23
        versionName = "0.1.0"
        buildConfigField("String", "PRO_UPI_ID", buildConfigString(proUpiId))
        buildConfigField("String", "PRO_PRICE_INR", buildConfigString(proPriceInr))
        buildConfigField("String", "PRO_API_BASE_URL", buildConfigString(proApiBaseUrl))
        if (abiFilter != null) {
            ndk { abiFilters += abiFilter }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    testOptions {
        // Robolectric needs the merged resources to run Room against a real SQLite.
        unitTests.isIncludeAndroidResources = true
    }
}

// CI should show which tests ran, not just whether the task passed.
tasks.withType<Test>().configureEach {
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = false
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // On-device translation: the model for a language pair downloads once, then works
    // offline. minSdk 23 is required, and the module's minSdk is 24.
    implementation("com.google.mlkit:translate:17.0.3")

    // Bundled language identification (~900 KB): detects the recognised text's language
    // without a download, so the translation source and suggested target are chosen from
    // the text itself.
    implementation("com.google.mlkit:language-id:17.0.6")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // JSON is still used by backup/restore.
    implementation("com.google.code.gson:gson:2.11.0")

    // On-device OCR. Both models are bundled, so scanning needs no network and no backend:
    // the Latin and Devanagari results are merged per page, so mixed Hindi + English pages
    // keep both scripts.
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:text-recognition-devanagari:16.0.1")
    // Awaits ML Kit's Task from a coroutine.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}
