import java.util.Properties

plugins {
    id("base.android.library")
    id("base.hilt")
    alias(libs.plugins.kotlin.serialization)
}

// Read GEMINI_API_KEY from the (git-ignored) local.properties so it never lands in source.
// Absent key → empty string → the Story SDK runs fully on-device (no network calls).
val geminiApiKey: String = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}.getProperty("GEMINI_API_KEY", "")

android {
    namespace = "com.base.repository"

    buildFeatures { buildConfig = true }
    defaultConfig {
        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
    }
}

dependencies {
    implementation(project(":model"))
    implementation(libs.coroutines.core)

    // On-device generative reflection: Gemma 4 E2B (.litertlm) via the LiteRT-LM runtime.
    implementation(libs.litertLm)
    // Serialize the daily summary into the model prompt, and parse the model's JSON reply.
    implementation(libs.kotlinx.serialization.json)
    // Persist user settings (the AI-reflections toggle).
    implementation(libs.androidx.datastore.preferences)

    // Story Highlights: cache the 7-day reel (Room) + call the Gemini API (Retrofit/Moshi/OkHttp).
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converterMoshi)
    implementation(libs.okhttp)
    implementation(libs.okhttp.loggingInterceptor)
    implementation(libs.moshi)
    implementation(libs.moshi.kotlin)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}
