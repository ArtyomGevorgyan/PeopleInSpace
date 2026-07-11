plugins {
    id("com.android.application")
    id("kotlinx-serialization")
    id("com.github.ben-manes.versions")
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(17)
}

android {
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "dev.johnoreilly.peopleinspace"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()

        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "com.kaspersky.kaspresso.runner.KaspressoRunner"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    namespace = "dev.johnoreilly.peopleinspace"

    testOptions {
        managedDevices {
            localDevices {
                create("pixel5api32") {
                    device = "Pixel 5"
                    apiLevel = 32
                    systemImageSource = "google"
                }
            }
        }
        // Required so kaspresso-allure-support's TestStorageResultsWriter has a Test Storage content
        // provider to write allure-results output files to (see androidTestUtil below).
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }
}

dependencies {
    implementation(libs.osmdroidAndroid)

    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    implementation(libs.androidx.activity.compose)
    implementation(libs.splash.screen)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)

    implementation(libs.coil3.compose)
    implementation(libs.coil3.network.ktor)

    implementation(libs.glance.appwidget)
    implementation(libs.androidx.remote.core)
    implementation(libs.androidx.remote.creation)
    implementation(libs.androidx.remote.creation.compose)
    implementation(libs.androidx.remote.player.view)
    implementation(libs.androidx.remote.player.core)
    implementation(libs.androidx.remote.player.compose)
    implementation(libs.androidx.remote.tooling.preview)
    implementation(libs.androidx.wear.remote.material3)
    implementation(libs.androidx.preference.ktx)

    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Compose testing dependencies
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.androidx.compose.ui.test.junit)
    androidTestImplementation(libs.androidx.navigation.compose.testing)
    androidTestImplementation(libs.androidx.truth)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Kaspresso UI test stack (not previously present -- added by qa-automation-writer)
    androidTestImplementation(libs.kaspresso)
    // Allure step/screenshot/logcat capture support, used via Kaspresso.Builder.withForcedAllureSupport()
    // in tests/BaseTest.kt (not previously present -- added by qa-automation-writer).
    androidTestImplementation(libs.kaspresso.allure.support)
    androidTestImplementation(libs.kakao.compose)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.koin.test)
    androidTestImplementation(libs.koin.test.junit4)
    // Installs the Test Storage APK the Orchestrator (testOptions.execution above) runs under, so
    // kaspresso-allure-support's TestStorageResultsWriter has a content provider to write to.
    androidTestUtil(libs.androidx.test.orchestrator)


    implementation(projects.common)
}

// Kaspresso 1.5.5's POM declares a `strictly 1.0.0` constraint on androidx.drawerlayout:drawerlayout,
// which wins resolution over the 1.1.1 that com.google.android.material:material actually needs --
// drawerlayout 1.0.0 predates the `drawerLayoutStyle` attribute Material's styles reference, so
// resource linking for the androidTest APK fails with "style attribute 'attr/drawerLayoutStyle' not
// found". Force a newer drawerlayout for the androidTest configurations only; project-level `force`
// takes precedence over a transitive `strictly` constraint.
configurations.matching { it.name.contains("AndroidTest") }.configureEach {
    resolutionStrategy {
        force("androidx.drawerlayout:drawerlayout:1.2.0")
    }
}

