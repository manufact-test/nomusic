# CELIKOM — test-only R8 trial, never production default.
# Xposed entry point names are preserved for runtime bootstrapping. R8 can
# obfuscate regular owned class names and most internal methods.
# See: https://github.com/libxposed/api (minification rules).

-dontwarn io.github.libxposed.annotation.**
-adaptresourcefilecontents META-INF/xposed/java_init.list

# External module bootstrap: META-INF/xposed/java_init.list names these.
-keep class pro.celikom.a1exitwitness.ExitCallsiteWitness {
    public <init>();
}
-keep class pro.celikom.yandex.nativehooklab.NativeHookEntry {
    public <init>();
}

# Invoked as an Android Activity by fixed package/class name. Tested by
# installing the outer APK: preserving the class name is mandatory.
-keep class pro.celikom.a1exitwitness.CelikomRestartTrampolineActivity {
    public <init>();
}

# Host ABI-compatible type names and their method names are looked up by
# publisher bytecode / reflection. These cannot be blindly renamed.
-keep class CelikomLocalFB0DataSource120 { *; }
-keep class CelikomOriginalFB0Factory120 { *; }
-keep class CelikomMode0SourceFirstChild120 { *; }

# Retain runtime-visible annotations needed by Xposed and Android.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
