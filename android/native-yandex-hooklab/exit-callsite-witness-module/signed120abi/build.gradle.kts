plugins { `java-library` }

// ONLY compile-shape declarations, from the existing verified JVM fixture.
// This module is compileOnly from :app; no mock CC2/fB0/VJa/UC2/Uri goes
// into the APK, and no publisher APK/DEX, signatures, or DRM are modified.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
sourceSets.getByName("main").java.apply {
    srcDir("../../authorized-integration/tests/native120class")
    srcDir("../../tests/src")
    include("CC2.java")
    include("vC2.java")
    include("UC2.java")
    include("VJa.java")
    include("fB0.java")
    include("android/net/Uri.java")
}
