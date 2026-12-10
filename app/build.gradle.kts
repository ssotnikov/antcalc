import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

apply(from = "cable-catalog-validation.gradle.kts")

val distributionChannel = providers.gradleProperty("distributionChannel").orElse("store").get()
require(distributionChannel in setOf("store", "github-direct", "rustore")) { "Unsupported distribution channel" }
val githubDirect = distributionChannel == "github-direct"
val ruStore = distributionChannel == "rustore"

android {
    namespace = "local.antenna.calculator"
    compileSdk = 37
    buildToolsVersion = "36.0.0"
    ndkVersion = "28.2.13676358"

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    defaultConfig {
        applicationId = "local.antenna.calculator"
        minSdk = 26
        targetSdk = 37
        versionCode = 171
        versionName = "2.16.0-beta.3"
        buildConfigField("boolean", "COUNT_ANDROID_LAUNCH", githubDirect.toString())
        buildConfigField("boolean", "RUSTORE_BUILD", ruStore.toString())
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    sourceSets.getByName("main").assets.srcDir(rootProject.file("userguide"))
    if (githubDirect) {
        providers.environmentVariable("ANTCALC_DG7YBN_DIR").orNull?.let { directory ->
            val assets = file("$directory/assets")
            require(assets.resolve("antennas/dg7ybn.json").isFile) { "DG7YBN model resources are missing" }
            sourceSets.getByName("main").assets.srcDir(assets)
        }
    }

    if (githubDirect) {
        flavorDimensions += "distribution"
        productFlavors {
            create("githubDirect") {
                dimension = "distribution"
                val signingPolicy = groovy.json.JsonSlurper().parse(rootProject.file("distribution/signing.json")) as Map<*, *>
                val fingerprint = signingPolicy["certificate_sha256"] as String
                require(fingerprint.matches(Regex("[a-f0-9]{64}"))) { "Invalid production certificate fingerprint" }
                buildConfigField("String", "UPDATE_SIGNER_SHA256", "\"$fingerprint\"")
            }
        }
    } else {
        sourceSets.getByName("main").kotlin.directories.add("src/storeCommon/kotlin")
    }

    if (ruStore) {
        flavorDimensions += "distribution"
        productFlavors {
            create("rustore") { dimension = "distribution" }
        }
    } else if (!githubDirect) {
        sourceSets.getByName("main").kotlin.directories.add("src/store/kotlin")
        sourceSets.getByName("androidTest").kotlin.directories.add("src/androidTestStore/kotlin")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = false
            isShrinkResources = false
            // The public build stays unsigned; the shared release tool signs it outside Gradle.
            signingConfig = null
            vcsInfo { include = false }
        }
    }

    bundle {
        language { enableSplit = false }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.register("writeReleaseDependencyInventory") {
    val output = layout.buildDirectory.file("reports/release-dependencies.txt")
    outputs.file(output)
    outputs.upToDateWhen { false }
    doLast {
        val classpath = when {
            githubDirect -> "githubDirectReleaseRuntimeClasspath"
            ruStore -> "rustoreReleaseRuntimeClasspath"
            else -> "releaseRuntimeClasspath"
        }
        val modules = configurations.getByName(classpath).incoming.resolutionResult.allComponents
            .mapNotNull { it.id as? org.gradle.api.artifacts.component.ModuleComponentIdentifier }
            .map { "${it.group}:${it.module}:${it.version}" }.sorted()
        val nativeComponents = listOf("OpenNEC:2.5.1 (MIT, 2a80b9ea7a882648b884ef6930bf0af8a6d10917)")
        output.get().asFile.apply {
            parentFile.mkdirs()
            writeText((modules + nativeComponents).sorted().joinToString("\n", postfix = "\n"))
        }
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("antcalc.apk")
        }
    }
}

dependencies {
    if (ruStore) implementation("ru.rustore.sdk:appupdate:10.5.2")
    implementation(libs.androidx.core.splashscreen)
    implementation(project(":calculator-core"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.datastore.core.okio)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    if (githubDirect) androidTestImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    constraints {
        implementation(libs.androidx.lifecycle.runtime) {
            because("AGP 9.5 requires compatible bundled Lifecycle lint checks.")
        }
    }
}

// Validate the bundled Yagi geometry and published cut-list cases before assembly.
tasks.named("preBuild") { dependsOn(":calculator-core:test") }
