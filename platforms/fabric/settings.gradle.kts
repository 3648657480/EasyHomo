pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("dev.kikugie.loom-back-compat") version "0.4.4"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        fun match(project: String, vararg loaders: String, version: String = project) {
            for (loader in loaders) {
                version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
            }
        }

        match("1.16.1", "fabric")
        match("1.16.2", "fabric")
        match("1.16.3", "fabric")
        match("1.16.4", "fabric")
        match("1.16.5", "fabric")
        match("1.17", "fabric")
        match("1.17.1", "fabric")
        match("1.18", "fabric")
        match("1.18.1", "fabric")
        match("1.18.2", "fabric")
        match("1.19", "fabric")
        match("1.19.1", "fabric")
        match("1.19.2", "fabric")
        match("1.19.3", "fabric")
        match("1.19.4", "fabric")
        match("1.20", "fabric")
        match("1.20.1", "fabric")
        match("1.20.2", "fabric")
        match("1.20.3", "fabric")
        match("1.20.4", "fabric")
        match("1.20.5", "fabric")
        match("1.20.6", "fabric")
        match("1.21", "fabric")
        match("1.21.1", "fabric")
        match("1.21.2", "fabric")
        match("1.21.3", "fabric")
        match("1.21.4", "fabric")
        match("1.21.5", "fabric")
        match("1.21.6", "fabric")
        match("1.21.7", "fabric")
        match("1.21.8", "fabric")
        match("1.21.9", "fabric")
        match("1.21.10", "fabric")
        match("1.21.11", "fabric")
        match("26.1", "fabric")
        match("26.1.1", "fabric")
        match("26.1.2", "fabric")
        match("26.2", "fabric")
        match("26.3", "fabric")
        match("26.4", "fabric")
        match("26.4.1", "fabric")
        vcsVersion = "26.4.1-fabric"
    }
}

rootProject.name = "easyhomo-fabric"
