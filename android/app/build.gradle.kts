plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// App Check needs a Firebase project config. Applying the plugin only when the file is
// present keeps CI and fresh clones buildable without one.
val hasGoogleServices = file("google-services.json").exists()
if (hasGoogleServices) {
    apply(plugin = "com.google.gms.google-services")
}

// The backend host cannot be recovered from the decompiled app, so it is a build
// property: pass -PapiBaseUrl=https://your-host/ (or set it in local.properties
// as apiBaseUrl=...). The placeholder below keeps the build configuration valid.
val apiBaseUrl: String = (project.findProperty("apiBaseUrl") as String?)
    ?: "https://ocr.example.com/"

// A debug build packs every ABI (~76 MB). Pass -PabiFilter=arm64-v8a to ship just that
// slice (~29 MB) for a modern phone; with no property nothing is filtered.
val abiFilter: String? = (project.findProperty("abiFilter") as String?)
    ?.takeIf { it.isNotBlank() }

android {
    namespace = "com.handwritingtotext.aitricker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.handwritingtotext"
        minSdk = 24
        targetSdk = 35
        versionCode = 23
        versionName = "0.1.0"
        if (abiFilter != null) {
            ndk { abiFilters += abiFilter }
        }
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        buildConfigField("boolean", "HAS_GOOGLE_SERVICES", hasGoogleServices.toString())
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

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // App Check: the backend rejects requests without an X-Firebase-AppCheck token.
    // Play Integrity attests real installs; the debug provider exists so a sideloaded
    // debug APK can still obtain a token once its secret is allow-listed.
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-appcheck-playintegrity")
    implementation("com.google.firebase:firebase-appcheck-debug")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}
