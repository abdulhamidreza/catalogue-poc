pluginManagement {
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

rootProject.name = "catalogue-poc"

include(
    ":app",
    ":core:model",
    ":core:design",
    ":core:network",
    ":core:database",
    ":feature:home:api",
    ":feature:home:impl",
    ":feature:catalog:api",
    ":feature:catalog:impl",
    ":feature:product:api",
    ":feature:product:impl",
    ":feature:enquiry:api",
    ":feature:enquiry:impl",
    ":feature:wishlist:api",
    ":feature:wishlist:impl",
)
