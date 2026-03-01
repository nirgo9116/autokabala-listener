pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()      // hosts com.google.mlkit:text-recognition and androidx.*
        mavenCentral() // hosts io.ktor, org.jetbrains.kotlinx, etc.
    }
}

rootProject.name = "AutoKabalaListener"
include(":app")
