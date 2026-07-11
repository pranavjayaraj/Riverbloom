plugins {
    id("base.android.library")
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    // `api` on purpose: the destination implements Screen and is @Serializable, so both
    // :navigation and the serialization runtime (transitively via :navigation) are part of
    // this module's public surface.
    api(project(":navigation"))
}

android {
    namespace = "com.base.feature.insights.api"
}
