plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    jacoco
}

val coverageEnabled = providers.gradleProperty("pinaxCoverage").orNull == "true"

android {
    namespace = "com.albertomrmekko.pinax"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.albertomrmekko.pinax"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    buildTypes {
        debug {
            enableUnitTestCoverage = coverageEnabled
            enableAndroidTestCoverage = coverageEnabled
        }
    }
    testCoverage { jacocoVersion = "0.8.16" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

jacoco { toolVersion = "0.8.16" }

tasks.register<JacocoReport>("pinaxCoverageReport") {
    description = "Informe combinado de cobertura de pruebas locales e instrumentadas de debug."
    group = "verification"
    dependsOn("compileDebugKotlin")
    mustRunAfter("testDebugUnitTest", "connectedDebugAndroidTest")
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
        include("com/albertomrmekko/pinax/**/*.class")
        exclude("**/*_Impl*.class", "**/R.class", "**/R$*.class", "**/BuildConfig.class")
    })
    executionData.setFrom(fileTree(layout.buildDirectory) {
        include("outputs/unit_test_code_coverage/debugUnitTest/*.exec", "jacoco/testDebugUnitTest.exec", "outputs/code_coverage/debugAndroidTest/**/*.ec")
    })
    reports { xml.required = true; html.required = true }
    doFirst {
        require(coverageEnabled) { "Activa la cobertura con -PpinaxCoverage=true." }
        require(executionData.files.any { it.extension == "exec" } && executionData.files.any { it.extension == "ec" }) {
            "Se necesitan datos de pruebas locales e instrumentadas antes de generar el informe."
        }
    }
}

room3 { schemaDirectory("$projectDir/schemas") }

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.navigation3.ui)
    implementation(libs.datastore.preferences)
    implementation(libs.room.runtime)
    implementation(libs.gson)
    ksp(libs.room.compiler)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
