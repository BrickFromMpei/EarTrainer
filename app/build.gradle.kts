import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.eartrainer"
    compileSdk {
        version = release(37)
    }

    ndkVersion = "27.0.12077973"

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    defaultConfig {
        applicationId = "com.eartrainer"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
        externalNativeBuild {
            cmake {
                cppFlags += ""
                arguments += listOf("-DANDROID_STL=c++_shared")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// SoundFont не хранится в git — подтягивается при сборке (файл остаётся в assets).
abstract class FetchSoundfont : DefaultTask() {
    @get:Input
    abstract val url: Property<String>

    @get:OutputFile
    abstract val dest: RegularFileProperty

    @TaskAction
    fun run() {
        val f = dest.get().asFile
        if (!f.exists() || f.length() == 0L) {
            logger.lifecycle("Downloading SoundFont FluidR3Mono_GM.sf3 ...")
            f.parentFile.mkdirs()
            URI(url.get()).toURL().openStream().use { input ->
                f.outputStream().use { input.copyTo(it) }
            }
            logger.lifecycle("SoundFont ready: ${f.length()} bytes")
        } else {
            logger.lifecycle("SoundFont already present: ${f.name}")
        }
    }
}

val fetchSoundfont = tasks.register<FetchSoundfont>("fetchSoundfont") {
    group = "build"
    description = "Download FluidR3Mono_GM.sf3 into assets if missing."
    url.set("https://raw.githubusercontent.com/musescore/MuseScore/v4.3.2/share/sound/FluidR3Mono_GM.sf3")
    dest.set(file("src/main/assets/FluidR3Mono_GM.sf3"))
}

tasks.named("preBuild") { dependsOn(fetchSoundfont) }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}