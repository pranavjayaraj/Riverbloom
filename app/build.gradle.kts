plugins {
    id("base.android.application.compose")
    id("base.hilt")
}

android {
    namespace = "com.base.app"
    defaultConfig {
        applicationId = "com.base.app"
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
    }
}

dependencies {
    implementation(project(":navigation"))
    implementation(project(":core"))
    implementation(project(":feature:home"))
    implementation(project(":feature:home:api"))
    implementation(project(":feature:insights"))
    implementation(project(":feature:insights:api"))
    implementation(project(":feature:reflect"))
    implementation(project(":feature:reflect:api"))
    implementation(project(":feature:stories"))
    implementation(project(":feature:stories:api"))
    implementation(project(":model"))
    implementation(project(":repository"))

    // The app host owns the real navigation graph (NavHost) and drives ObserveNavigation,
    // so it depends on navigation-compose directly rather than inheriting it from :navigation.
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.splashscreen)
    implementation(libs.timber)
}
