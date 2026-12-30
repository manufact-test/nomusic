plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val releaseKey = System.getenv("CELIKOM_ANDROID_KEYSTORE")
android {
    namespace = "pro.celikom.nativeprobe"
    compileSdk = 36
    defaultConfig {
        applicationId = "pro.celikom.nativeprobe"; minSdk = 28; targetSdk = 36
        versionCode = 17; versionName = "0.3.16-probe"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { buildConfig = true }
    flavorDimensions += "observation"
    productFlavors {
        create("full") {
            dimension = "observation"
            buildConfigField("boolean", "PANEL_ONLY", "false")
            buildConfigField("boolean", "SESSION_ONLY", "false")
        }
        create("panelOnly") {
            dimension = "observation"
            buildConfigField("boolean", "PANEL_ONLY", "true")
            buildConfigField("boolean", "SESSION_ONLY", "false")
        }
        create("sessionProbe") {
            dimension = "observation"
            applicationIdSuffix = ".sessionprobe"
            versionCode = 1
            versionName = "0.1.0-session-probe"
            buildConfigField("boolean", "PANEL_ONLY", "true")
            buildConfigField("boolean", "SESSION_ONLY", "true")
        }
        create("shareProbe") {
            dimension = "observation"; applicationIdSuffix = ".shareprobe"
            versionCode = 1; versionName = "0.1.0-share-probe"
            buildConfigField("boolean", "PANEL_ONLY", "true")
            buildConfigField("boolean", "SESSION_ONLY", "false")
        }
    }
    sourceSets {
        getByName("full").java.srcDir("src/audioShared/java")
        getByName("panelOnly").java.srcDir("src/audioShared/java")
        getByName("sessionProbe").java.srcDir("src/audioShared/java")
        getByName("sessionProbe").java.srcDir("src/panelOnly/java")
        getByName("androidTestFull").java.srcDir("src/androidTestAudioShared/java")
        getByName("androidTestPanelOnly").java.srcDir("src/androidTestAudioShared/java")
    }
    signingConfigs {
        create("distribution") {
            if (!releaseKey.isNullOrBlank()) {
                storeFile = file(releaseKey)
                storePassword = System.getenv("CELIKOM_ANDROID_STORE_PASSWORD")
                keyAlias = System.getenv("CELIKOM_ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("CELIKOM_ANDROID_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") { signingConfig = signingConfigs.getByName("distribution") }
        create("distributionCandidate") {
            initWith(getByName("release"))
            signingConfig = null
            isDebuggable = false
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.core:core:1.13.1")
    implementation("androidx.media3:media3-session:1.8.0")
    debugImplementation("androidx.media3:media3-exoplayer:1.8.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
}

// Never silently deliver a release signed by another ephemeral debug key.
gradle.taskGraph.whenReady {
    if (allTasks.any { it.name.startsWith("validateSigning") && it.name.endsWith("Release") }) {
        check(!releaseKey.isNullOrBlank() && listOf("CELIKOM_ANDROID_STORE_PASSWORD", "CELIKOM_ANDROID_KEY_ALIAS", "CELIKOM_ANDROID_KEY_PASSWORD").all { !System.getenv(it).isNullOrBlank() }) {
            "Distribution requires the owner's persistent signing key in private build secrets"
        }
    }
}
