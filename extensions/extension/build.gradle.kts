// The code that the patches add to the app. Built to extensions/extension.mpe.

extension {
    name = "extensions/extension.mpe"
}

dependencies {
    // Only used by the compiler, for annotations such as @Nullable.
    compileOnly(libs.annotation)

    // Already added to the app by the shared extension. Using 'implementation' here instead
    // would add the same classes to the app a second time.
    compileOnly(libs.morphe.extensions.library)

    // Classes of the app that extension code uses. They exist in the app, and must not be added to it again.
    compileOnly(project(":extensions:extension:stub"))
}

android {
    namespace = "app.template.extension"
}
