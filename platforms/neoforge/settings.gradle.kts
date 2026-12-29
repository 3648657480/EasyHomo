pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://neoforged.forgecdn.net/releases/") { name = "NeoForged CDN" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        fun match(project: String, vararg loaders: String, version: String = project) {
            for (loader in loaders) {
                version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
            }
        }

        match("1.20.4", "neoforge")
        match("1.20.6", "neoforge")
        match("1.21.1", "neoforge")
        match("1.21.4", "neoforge")
        match("1.21.8", "neoforge")
        match("1.21.11", "neoforge")
        match("26.1.2", "neoforge")
        match("26.3", "neoforge")
        vcsVersion = "26.3-neoforge"
    }
}

rootProject.name = "easyhomo-neoforge"
