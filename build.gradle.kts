// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Android Gradle plugin for building Android apps
    id("com.android.application") version "8.13.0" apply false

    // Kotlin Android plugin so you can use Kotlin with Android
    id("org.jetbrains.kotlin.android") version "2.2.20" apply false

    // Dagger Hilt plugin for dependency injection
    id("com.google.dagger.hilt.android") version "2.57.1" apply false

    // Google Services plugin (needed for Firebase and Play services)
    id("com.google.gms.google-services") version "4.4.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.20" apply false
}

