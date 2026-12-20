plugins { id("com.android.application") }
android {
    namespace = "pro.celikom.a1exitwitness"
    compileSdk = 35
    defaultConfig {
        applicationId = "pro.celikom.a1exitwitness"
        minSdk = 28
        targetSdk = 33
        versionCode = 1
        versionName = "1.0.0-private-main-exit-only"
        // Optional per-deployment diagnostic-admin configuration. Never
        // commit personal addresses or their fingerprints to public sources.
        val diagnosticDigests =
            System.getenv("CELIKOM_ADMIN_DIAGNOSTIC_EMAIL_SHA256") ?: ""
        require(diagnosticDigests.isEmpty() ||
            diagnosticDigests.matches(Regex("[a-f0-9]{64}(,[a-f0-9]{64})*"))) {
            "INVALID_DIAGNOSTIC_ADMIN_HASH_CONFIGURATION"
        }
        buildConfigField("String", "ADMIN_DIAGNOSTIC_EMAIL_SHA256",
            "\\\"" + diagnosticDigests + "\\\"")
        buildConfigField("boolean", "OWN_RESOURCE_ROUTE_TRIAL",
            if (System.getenv("CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL") == "1") "true" else "false")
    }
    // The exported module gathers the matching compiler inputs under one
    // conventional source root. No historical or uncompiled experiments.
    buildFeatures { buildConfig = true }
    buildTypes { getByName("debug") { isMinifyEnabled = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources { merges += "META-INF/xposed/*" } }
}
dependencies {
    compileOnly("io.github.libxposed:api:102.0.0")
    // These are compile-only ABI interface declarations, never packaged.
    compileOnly(project(":signed120abi"))
}
// Signed host method names that are Java keywords require this deterministic
// *own-class-only* bytecode normalization after javac and before D8.
tasks.withType<org.gradle.api.tasks.compile.JavaCompile>().configureEach {
    doLast {
        val root = destinationDirectory.get().asFile
        val owned = root.resolve("CelikomLocalFB0DataSource120.class")
        if (owned.exists()) {
            val script = rootProject.file("ci/a1_own_mode0_classfile_abi.py")
            val process = ProcessBuilder("python3", script.absolutePath, root.absolutePath)
                .inheritIO().start()
            check(process.waitFor() == 0) { "CELIKOM_OWN_ABI_REWRITE_FAILED" }
        } else if (name == "compileDebugJavaWithJavac") {
            error("CELIKOM_OWN_SOURCE_NOT_COMPILED")
        }
    }
}
