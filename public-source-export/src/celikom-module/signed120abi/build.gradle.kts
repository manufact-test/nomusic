plugins { `java-library` }
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
// Synthetic compileOnly interface declarations are under src/main/java.
// They do not appear in the APK and are not proprietary host source files.
