@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://www.zetetic.net/maven/") } // ✅ SQLCipher
        gradlePluginPortal()
    }

    plugins {
        id("com.android.application") version "8.13.1" apply false
        id("org.jetbrains.kotlin.android") version "2.2.21" apply false
        id("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
        id("com.google.devtools.ksp") version "2.2.20-2.0.2" apply false
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS) // ✅ مفضل بدل FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://www.zetetic.net/maven/") } // ✅ SQLCipher
    }
}

rootProject.name = "bidro hayati ai"
include(":app")
