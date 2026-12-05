import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.chaquo.python)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

/**
 * Signing credentials, read from `local.properties` on a developer machine or
 * from environment variables on CI (where local.properties doesn't exist).
 */
private val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }
        ?.inputStream()?.use { load(it) }
}

val debugSigning = localProperties.signingCredentials("DEBUG")
val releaseSigning = localProperties.signingCredentials("RELEASE")
println("debugSigning = ${debugSigning?.storeFile?.path}")
println("releaseSigning = ${releaseSigning?.storeFile?.path}")

android {
    namespace = "dlp.android.ma7moud3ly"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "dlp.android.ma7moud3ly"
        minSdk = 26
        targetSdk = 37
        versionCode = localProperties.valueOf("VERSION_CODE")?.toInt() ?: 6
        versionName = localProperties.valueOf("VERSION_NAME") ?: "7.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }

    }

    signingConfigs {
        debugSigning?.let { credentials ->
            getByName("debug") {
                storeFile = credentials.storeFile
                storePassword = credentials.storePassword
                keyAlias = credentials.keyAlias
                keyPassword = credentials.keyPassword
            }
        }
        releaseSigning?.let { credentials ->
            create("release") {
                storeFile = credentials.storeFile
                storePassword = credentials.storePassword
                keyAlias = credentials.keyAlias
                keyPassword = credentials.keyPassword
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = releaseSigning?.let { signingConfigs.getByName("release") }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

chaquopy {
    defaultConfig {
        // Local Python path; on CI Chaquopy finds python3.11 on PATH.
        "C:/Program Files/Python/python311/python.exe"
            .takeIf { File(it).exists() }
            ?.let { buildPython(it) }
        version = "3.11"

        pip {
            // YT_DLP_VERSION pins a version (e.g. to test the in-app update); latest otherwise.
            install(localProperties.valueOf("YT_DLP_VERSION")?.let { "yt-dlp==$it" } ?: "yt-dlp")
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.splashscreen)

    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.coil)

    implementation(libs.google.gson)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

data class SigningCredentials(
    val storeFile: File,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String
)

/**
 * Returns [name] from these properties, or from the environment variable of the same name,
 * or null if neither is set.
 */
fun Properties.valueOf(name: String): String? =
    (getProperty(name) ?: System.getenv(name))?.takeIf { it.isNotBlank() }

/**
 * Resolves `<PREFIX>_STORE_FILE`, `_STORE_PASSWORD`, `_KEY_ALIAS` and `_KEY_PASSWORD`,
 * trying each prefix in order so one config can fall back to another.
 *
 * Returns null unless every value is present and the keystore exists.
 */
fun Properties.signingCredentials(vararg prefixes: String): SigningCredentials? {
    fun value(key: String): String? = prefixes.firstNotNullOfOrNull { prefix ->
        valueOf("${prefix}_$key")
    }
    return SigningCredentials(
        storeFile = rootProject.file(value("STORE_FILE") ?: return null)
            .takeIf { it.exists() } ?: return null,
        storePassword = value("STORE_PASSWORD") ?: return null,
        keyAlias = value("KEY_ALIAS") ?: return null,
        keyPassword = value("KEY_PASSWORD") ?: return null
    )
}