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
val useLocalYoutubedl = providers.gradleProperty("useLocalYoutubedl").isPresent

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        if (useLocalYoutubedl) {
            mavenLocal()
        } else {
            maven { url = uri("https://jitpack.io") }
        }
    }
}

rootProject.name = "Downmuxer"
include(":app")
