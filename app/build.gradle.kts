import com.android.build.api.dsl.ApplicationExtension
import com.mvnh.buildsrc.Constants
import com.mvnh.buildsrc.GenerateFeatureTask
import com.mvnh.buildsrc.RepackageProjectTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.baselineprofile)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(Constants.JVM_VERSION.toString())
    }
}

configure<ApplicationExtension> {
    namespace = "${Constants.BASE_PACKAGE}.${Constants.APP_NAME}"
    compileSdk {
        version = release(Constants.COMPILE_SDK)
    }

    defaultConfig {
        applicationId = "${Constants.BASE_PACKAGE}.${Constants.APP_NAME}"
        minSdk = Constants.MIN_SDK
        targetSdk = Constants.TARGET_SDK
        versionCode = Constants.VERSION_CODE
        versionName = Constants.VERSION_NAME
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = Constants.JVM_VERSION_OBJ
        targetCompatibility = Constants.JVM_VERSION_OBJ
    }
    buildFeatures {
        compose = true
    }
}



dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.material)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.androidx.profileinstaller)
    "baselineProfile"(project(":baselineprofile"))
    ksp(libs.hilt.android.compiler)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.androidx.core.splashscreen)

    implementation(project(Constants.CoreModules.UI))
    implementation(project(Constants.CoreModules.NAVIGATION))
    rootProject.subprojects
        .filter { sub ->
            val path = sub.path
            path.startsWith(":feature:") &&
                    !path.endsWith(":api") &&
                    sub.projectDir.resolve("build.gradle.kts").exists()
        }
        .forEach { featureModule ->
            implementation(project(featureModule.path))
        }
}

tasks.register<GenerateFeatureTask>("generateFeature")
tasks.register<RepackageProjectTask>("repackageProject")