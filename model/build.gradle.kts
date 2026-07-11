plugins {
    id("base.android.library")
    id("base.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.base.model"
}

dependencies {
    implementation(libs.coroutines.core)
    // Greeting is @Serializable so the data layer can persist history as JSON if needed.
    api(libs.kotlinx.serialization.core)

    // `api` on purpose: the fallible repository/engine interfaces here return ApiResult<T>
    // (defined in :core), so it is part of this module's public surface. :core never depends
    // back on :model, so this stays acyclic.
    api(project(":core"))

    testImplementation(libs.junit)
}
