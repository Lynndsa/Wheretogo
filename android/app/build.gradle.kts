import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.detekt)
}

abstract class GuideAssets : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val recordings: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @get:Inject
    abstract val files: FileSystemOperations

    @TaskAction
    fun generate() {
        files.sync {
            from(recordings) { into("guides") }
            into(output)
        }
    }
}

androidComponents.onVariants { variant ->
    if (variant.buildType == "debug" && providers.gradleProperty("maintenanceUpdate").orNull == "true") {
        variant.outputs.forEach { output ->
            output.versionCode.set(2)
            output.versionName.set("1.1")
        }
    }
    val audio = tasks.register<GuideAssets>("generate${variant.name.replaceFirstChar { it.uppercase() }}GuideAssets") {
        recordings.from(rootProject.fileTree("../backend/audio") { include("id_custom_place=*.mp3") })
    }
    variant.sources.assets?.addGeneratedSourceDirectory(audio, GuideAssets::output)
}

android {
    namespace = "com.example.wheretogo"

    compileSdk {
        version = release(37)
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    val localProperties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localProperties.load(localPropertiesFile.inputStream())
    }

    defaultConfig {
        val orsApiKey = localProperties.getProperty("ORS_API_KEY") ?: ""

        buildConfigField(
            "String",
            "ORS_API_KEY",
            "\"$orsApiKey\""
        )
        applicationId = "com.example.wheretogo"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        val apiKey = localProperties.getProperty("MAPTILER_API_KEY") ?: ""
        buildConfigField("String", "MAPTILER_API_KEY", "\"$apiKey\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
            buildConfigField("String", "FAULT", "\"${project.findProperty("fault") ?: "NONE"}\"")
        }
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
}
detekt {
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))

    buildUponDefaultConfig = true
    baseline = file("detekt-baseline.xml")
    source.setFrom(
        files("src/main/java/com/example/wheretogo/ui/map")
    )
}
dependencies {
    implementation("androidx.media3:media3-exoplayer:1.6.1")

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.material)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.play.services.maps)



    // MapLibre
    implementation("org.maplibre.gl:android-sdk:13.8.0")

    // Coil
    implementation("io.coil-kt:coil-compose:2.7.0")

    implementation("androidx.navigation:navigation-compose:2.10.2")

    // Room
    val roomVersion = "2.8.5"

    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Network
    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.5.1"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    // Tests
    testImplementation(libs.junit)
    testImplementation("com.squareup.okhttp3:mockwebserver")          // версия берётся из okhttp-bom
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.retrofit2:converter-scalars:3.0.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")


    implementation("androidx.datastore:datastore-preferences:1.3.0")
}


