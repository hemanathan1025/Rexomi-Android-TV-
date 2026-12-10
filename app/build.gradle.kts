import java.util.Properties

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}
val tmdbReadAccessToken = localProperties.getProperty("TMDB_READ_ACCESS_TOKEN").orEmpty().trim()
val tmdbApiKey = localProperties.getProperty("TMDB_API_KEY").orEmpty().trim()
val tmdbCredential = tmdbReadAccessToken.ifEmpty { tmdbApiKey }
// TMDB v4 read access tokens are JWT-shaped. Accept one in either property,
// since it is easy to paste the v4 token into the generic TMDB_API_KEY entry.
val tmdbApiKeyIsBearerToken = tmdbReadAccessToken.isEmpty() &&
    tmdbApiKey.startsWith("eyJ") && tmdbApiKey.split('.').size == 3
val tmdbUsesBearerToken = tmdbReadAccessToken.isNotEmpty() || tmdbApiKeyIsBearerToken
val escapedTmdbCredential = tmdbCredential
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.rexomi.tv"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rexomi.tv"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "TMDB_CREDENTIAL", "\"$escapedTmdbCredential\"")
        buildConfigField("boolean", "TMDB_USES_BEARER_TOKEN", tmdbUsesBearerToken.toString())
        buildConfigField("String", "TMDB_BASE_URL", "\"https://api.themoviedb.org/3/\"")
        buildConfigField("String", "TMDB_IMAGE_BASE_URL", "\"https://image.tmdb.org/t/p/w500\"")
        buildConfigField("String", "TMDB_BACKDROP_BASE_URL", "\"https://image.tmdb.org/t/p/w780\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.tv.material)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.retrofit)
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)
    implementation(libs.coil.network.okhttp)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.datastore.preferences)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
