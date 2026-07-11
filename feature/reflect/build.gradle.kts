plugins {
    id("base.android.feature.compose")
}

android {
    namespace = "com.base.feature.reflect"
}

dependencies {
    implementation(project(":model"))
    implementation(project(":navigation"))
    implementation(project(":feature:reflect:api"))
    // Depends only on the Insights feature's api (its destination) to navigate there — never its impl.
    implementation(project(":feature:insights:api"))
    // Depends only on the Stories feature's api (its destination) to navigate there — never its impl.
    implementation(project(":feature:stories:api"))
    implementation(libs.coroutines.core)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.compose.activity)

    testImplementation(libs.junit)
    testImplementation(libs.orbit.test)
    testImplementation(libs.coroutines.test)
}
