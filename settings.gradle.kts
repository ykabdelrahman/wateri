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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "wateri"

// Add a module by adding one line here; its build file picks a `wateri.*` convention plugin.
val modules = listOf(
    ":app",
    ":core:model",
    ":core:common",
    ":core:domain",
    ":core:data",
    ":core:designsystem",
    ":core:notifications",
    ":feature:onboarding",
    ":feature:home",
    ":feature:log",
    ":feature:history",
    ":feature:achievements",
    ":feature:settings",
    ":feature:widgets",
    ":baselineprofile",
)
include(modules)
