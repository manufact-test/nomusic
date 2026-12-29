plugins { id("com.android.application") }

// OFF by default. Only an isolated owner-approved experiment may set this to 1.
// Do NOT enable in main, GOLD, customer APK or Android OTA workflows.
val celikomR8Trial = System.getenv("CELIKOM_A1_R8_OBFUSCATION_TRIAL") == "1"
android {
    namespace = "pro.celikom.a1exitwitness"
    compileSdk = 35
    defaultConfig {
        applicationId = "pro.celikom.a1exitwitness"
        minSdk = 28
        targetSdk = 33
        versionCode = 1
        versionName = "1.0.0-private-main-exit-only"
        // Explicit CI-only opt in; the default remains a read-only observer.
        buildConfigField("boolean", "OWN_RESOURCE_ROUTE_TRIAL",
            if (System.getenv("CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL") == "1") "true" else "false")
    }
    // Compile the canonical pure-Java admission models from the existing
    // native hooklab project. No fork or second copy of the state machine.
    sourceSets.getByName("main").java.apply {
        srcDir("../../app/src/main/java")
        // The already tested #120 coordinator/Factory/fB0 source is packaged
        // in THIS original diagnostic module, not a second player. Class-backed
        // host ABI stubs are compileOnly and never packaged as publisher code.
        srcDir("../../authorized-integration/src")
        include("CelikomMode0SourceFirstChild120.java")
        include("CelikomOriginalFB0Factory120.java")
        include("CelikomLocalFB0DataSource120.java")
        // Source roots contain frozen #170 experiments; sourceSet include()
        // is not always honored by AGP's javac sourcepath auto-discovery.
        exclude("CelikomLocalG73DataSource170.java")
        exclude("CelikomOriginalG73Factory170.java")
        include("pro/celikom/a1exitwitness/**")
        include("pro/celikom/yandex/nativehooklab/**")
        // A1-333: retain source/tests for audit, but do not package proven
        // production-unreferenced experiments in the next owner APK.
        exclude("**/NativePcmProbe.java")
        exclude("**/NativeProductionFactoryProxyGate.java")
        exclude("**/NativeSourceInstanceFence.java")
        include("pro/celikom/yandex/nativehooklab/NativeTrackIdentityGate.java")
        include("pro/celikom/yandex/nativehooklab/NativeGrantContract.java")
        include("pro/celikom/yandex/nativehooklab/NativePrePrepareAdmission.java")
        include("pro/celikom/yandex/nativehooklab/NativeReplacementLifecycle.java")
    }
    buildFeatures { buildConfig = true }
    buildTypes {
        getByName("debug") {
            isMinifyEnabled = celikomR8Trial
            if (celikomR8Trial) {
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "celikom-r8-trial.pro"
                )
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources { merges += "META-INF/xposed/*" } }
}
val androidSdkRoot = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
    ?: error("A1_498_ANDROID_SDK_ROOT_REQUIRED")
val apksignerJar = file("$androidSdkRoot/build-tools/35.0.0/lib/apksigner.jar")
check(apksignerJar.isFile) { "A1_498_APKSIGNER_JAR_MISSING" }

dependencies {
    // Verify actual APK bytes. The SDK's pinned apksigner distribution supplies
    // ApkVerifier locally; do not rely on LSPatch-shadowed PackageManager signer fields.
    implementation(files(apksignerJar))
    // Query IPackageManager directly to avoid LSPatch's in-process ApplicationInfo origin-path rewrite.
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")
    compileOnly("io.github.libxposed:api:102.0.0")
    // Exact source-level signed #120 shapes are compile-time placeholders.
    // These synthetic fixtures MUST NOT be present in CELIKOM's APK.
    compileOnly(project(":signed120abi"))
}

// Java source cannot spell issuer's keyword-named CC2 methods. Restore
// their verified names only inside the freshly compiled OWN class file;
// never patch any Yandex binary or the compileOnly publisher shapes.
tasks.withType<org.gradle.api.tasks.compile.JavaCompile>().configureEach {
    // The existing authorized-integration source directory is shared;
    // NEVER bring either #170-only G73 subclass into our #120 APK.
    // Keep retired candidates out of the APK even if javac sourcepath
    // auto-discovery sees their retained source files.
    exclude("**/CelikomLocalG73DataSource170.java",
            "**/CelikomOriginalG73Factory170.java",
            "**/NativePcmProbe.java",
            "**/NativeProductionFactoryProxyGate.java",
            "**/NativeSourceInstanceFence.java")
    doLast {
        val root = destinationDirectory.get().asFile
        val owned = root.resolve("CelikomLocalFB0DataSource120.class")
        if (owned.exists()) {
            val script = rootProject.file("../ci/a1_own_mode0_classfile_abi.py")
            val process = ProcessBuilder(
                "python3", script.absolutePath, root.absolutePath)
                .inheritIO().start()
            check(process.waitFor() == 0) {
                "NATIVE120_OWN_CLASSFILE_ABI_REWRITE_FAILED"
            }
        } else if (name == "compileDebugJavaWithJavac") {
            error("NATIVE120_OWN_CLASS_BACKED_SOURCE_NOT_COMPILED")
        }
    }
}
