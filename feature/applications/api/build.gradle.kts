import com.mvnh.buildsrc.Constants
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(Constants.JVM_VERSION.toString())
    }
}

android {
    namespace = "${Constants.BASE_PACKAGE}.feature.applications.api"
    compileSdk {
        version = release(Constants.COMPILE_SDK)
    }

    defaultConfig {
        minSdk = Constants.MIN_SDK
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = Constants.JVM_VERSION_OBJ
        targetCompatibility = Constants.JVM_VERSION_OBJ
    }
}

dependencies {
    implementation(project(Constants.CoreModules.NAVIGATION))
    implementation(libs.kotlinx.serialization.json)
}
