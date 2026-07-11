import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        // Gradle 8.10's embedded Kotlin (1.9) compiles this module but the plugin JARs it reads
        // (KGP 2.2.20, Hilt 2.57.1) carry newer Kotlin metadata. Skip the metadata-version gate
        // so they can be consumed; we only touch their stable Gradle-facing APIs.
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.kotlin.composeCompilerGradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.hilt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "base.android.library"
            implementationClass = "AndroidLibraryPlugin"
        }
        register("androidLibraryCompose") {
            id = "base.android.library.compose"
            implementationClass = "AndroidLibraryComposePlugin"
        }
        register("androidApplicationCompose") {
            id = "base.android.application.compose"
            implementationClass = "AndroidApplicationComposePlugin"
        }
        register("androidFeatureCompose") {
            id = "base.android.feature.compose"
            implementationClass = "AndroidFeatureComposePlugin"
        }
        register("hiltPlugin") {
            id = "base.hilt"
            implementationClass = "HiltPlugin"
        }
    }
}
