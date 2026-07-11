plugins {
    id("base.android.feature.compose")
}

dependencies {
    implementation(project(":model"))
    implementation(project(":navigation"))
    implementation(project(":feature:home:api"))
    // Depends only on the Insights feature's api (its destination) to navigate there — never its impl.
    implementation(project(":feature:insights:api"))
    implementation(libs.coroutines.core)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.compose.activity)

    testImplementation(libs.junit)
    testImplementation(libs.orbit.test)
    testImplementation(libs.coroutines.test)
}

android {
    namespace = "com.base.feature.home"
}
