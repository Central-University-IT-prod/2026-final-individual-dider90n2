// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.baselineprofile) apply false
}

tasks.register("cleanCore") {
    group = "build"
    description = "Cleans all core modules"
    dependsOn(
        subprojects.filter { it.path.startsWith(":core:") }
            .map { "${it.path}:clean" }
    )
}

tasks.register("cleanFeature") {
    group = "build"
    description = "Cleans all feature modules"
    dependsOn(
        subprojects.filter { it.path.startsWith(":feature:") }
            .map { "${it.path}:clean" }
    )
}
