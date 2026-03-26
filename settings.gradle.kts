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
        google()
        mavenCentral()
    }
}

rootProject.name = "LoanHub"

include(":app")
include(":baselineprofile")

val featuresDir = File(rootDir, "feature")
if (featuresDir.exists() && featuresDir.isDirectory) {
    featuresDir.listFiles()
        ?.filter { it.isDirectory }
        ?.forEach { featureDir ->
            if (File(featureDir, "build.gradle.kts").exists()) {
                include(":feature:${featureDir.name}")
            } else {
                featureDir.listFiles()
                    ?.filter { it.isDirectory && File(it, "build.gradle.kts").exists() }
                    ?.forEach { subDir ->
                        include(":feature:${featureDir.name}:${subDir.name}")
                    }
            }
        }
}

val coreDir = File(rootDir, "core")
if (coreDir.exists() && coreDir.isDirectory) {
    coreDir.listFiles()
        ?.filter { it.isDirectory && File(it, "build.gradle.kts").exists() }
        ?.forEach { coreModuleDir ->
            include(":core:${coreModuleDir.name}")
        }
}