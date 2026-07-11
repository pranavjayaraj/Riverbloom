plugins {
    // Bare id, not the catalog alias: nested under :feature:reflect, whose convention plugins
    // are already on the parent classpath with version "unspecified".
    id("base.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.base.feature.reflect.api"
}

dependencies {
    // `api` on purpose: the destination implements Screen and is @Serializable, so both
    // :navigation and the serialization runtime (transitively via :navigation) are part of
    // this module's public surface.
    api(project(":navigation"))
}
