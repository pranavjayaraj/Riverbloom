rootProject.name = "base-app"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

include(":app")
include(":core")
include(":navigation")
include(":feature:home")
include(":feature:home:api")
include(":feature:insights")
include(":feature:insights:api")
include(":feature:reflect")
include(":feature:reflect:api")
include(":feature:stories")
include(":feature:stories:api")
include(":model")
include(":repository")
