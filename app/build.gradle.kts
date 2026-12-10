import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    kotlin("plugin.serialization") version "1.9.0"
}

// Resolution order: Gradle property, local.properties, environment variable.
fun String.readOptionalSecret(envName: String): String {
    val fromGradle = providers.gradleProperty(this).orNull
    val fromLocal = rootProject.file("local.properties")
        .takeIf { it.isFile }
        ?.let { file -> Properties().apply { file.inputStream().use { load(it) } }.getProperty(this) }
    val fromEnv = providers.environmentVariable(envName).orNull
    return (fromGradle ?: fromLocal ?: fromEnv)?.trim().orEmpty()
}

fun String.asBuildConfigString(): String = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val supabaseUrl = "hungrypeople.supabase.url".readOptionalSecret("SUPABASE_URL")
val supabaseKey = "hungrypeople.supabase.key".readOptionalSecret("SUPABASE_KEY")

// Release signing stays optional; the repository never falls back to the debug keystore.
val releaseStoreFile = "hungrypeople.release.storeFile".readOptionalSecret("HUNGRYPEOPLE_RELEASE_STORE_FILE")
val releaseStorePassword = "hungrypeople.release.storePassword".readOptionalSecret("HUNGRYPEOPLE_RELEASE_STORE_PASSWORD")
val releaseKeyAlias = "hungrypeople.release.keyAlias".readOptionalSecret("HUNGRYPEOPLE_RELEASE_KEY_ALIAS")
val releaseKeyPassword = "hungrypeople.release.keyPassword".readOptionalSecret("HUNGRYPEOPLE_RELEASE_KEY_PASSWORD")
val hasReleaseSigning = releaseStoreFile.isNotEmpty() &&
    releaseStorePassword.isNotEmpty() &&
    releaseKeyAlias.isNotEmpty() &&
    releaseKeyPassword.isNotEmpty()

android {
    namespace = "io.github.tekuroha.hungrypeople"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.tekuroha.hungrypeople"
        minSdk = 24
        targetSdk = 34
        versionCode = 3
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Empty values select the explicit demo repository at runtime.
        buildConfigField("String", "SUPABASE_URL", supabaseUrl.asBuildConfigString())
        buildConfigField("String", "SUPABASE_KEY", supabaseKey.asBuildConfigString())
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }

        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Null keeps the release unsigned.
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    // Keep the app and instrumentation classpaths on one modern tracing version.
    implementation(libs.androidx.tracing)
    implementation(platform(libs.bom))
    implementation(libs.postgrest.kt)
    implementation(libs.ktor.client.android)
    implementation(libs.slf4j.api)
    implementation(libs.slf4j.simple)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}