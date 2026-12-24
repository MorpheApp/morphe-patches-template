// Empty copies of app classes, so extension code can use them as if it was part of the app.
//
// Only add classes, methods and fields with names that are NOT obfuscated. The real class is used
// when the app runs, so a name that changes between app versions crashes with NoClassDefFoundError or
// NoSuchMethodError. For obfuscated code use an interface instead, see CalculatorHookPatch.kt.

plugins {
    id("com.android.library")
}

android {
    namespace = "app.template.extension.stub"
    compileSdk = 37

    defaultConfig {
        minSdk = 23
    }
}
