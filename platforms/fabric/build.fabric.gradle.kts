buildscript {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        mavenCentral()
    }
}

plugins {
    id("dev.kikugie.loom-back-compat")
}

// Loom normally replaces pre-3.3.2 LWJGL with a Java-19-compatible build and
// pulls it from its exclusive Maven Central repository. This project targets
// the Java version that each Minecraft generation actually ships with, so keep
// the original LWJGL for old nodes (1.19.2 and 1.20.1 still ship 3.3.1). This
// also avoids depending on one hard-coded Maven Central mirror for that special
// repository. The threshold is only about library selection, not bytecode level.
if (sc.current.parsed < "1.20.5") {
    extensions.extraProperties["fabric.loom.runtimeJavaCompatibilityVersion"] = "8"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-fabric"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

sourceSets.main {
    java.srcDir(rootProject.file("../../core/src/main/java"))
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    if (sc.current.parsed >= "26.1") {
        // These aggregates no longer carry this module; use its standalone build.
        modImplementation("net.fabricmc.fabric-api:fabric-key-binding-api-v1:1.1.8+9c919dacc9")
    }
}

repositories {
    // LWJGL 3.2.2 (needed by 1.16.5) is served from Mojang's library repository.
    // Keep this explicit so a regional Maven Central mirror cannot drop the artifact.
    maven("https://libraries.minecraft.net/") { name = "Minecraft Libraries" }
    maven("https://maven.fabricmc.net/") { name = "FabricMC" }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks.withType(JavaCompile::class.java).configureEach {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val props = buildMap {
        put("id", sc.properties["mod.id"])
        put("name", sc.properties["mod.name"])
        put("version", sc.properties["mod.version"])
        put("minecraft", sc.properties["mod.mc_compat"])
        put("loader", sc.properties["deps.fabric_loader"])
        put("api_id", if (sc.current.parsed < "1.19.2") "fabric" else "fabric-api")
        put("mixin_entries", if (sc.current.parsed < "1.16.5") {
            "\"LegacyChatMixin\", \"ChatScreenMixin\""
        } else if (sc.current.parsed < "1.19.3") {
            "\"LegacyChatMixin\""
        } else {
            ""
        })
    }
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "easyhomo.mixins.json")) {
        expand(props)
    }
}

tasks.withType<Jar> {
    from(rootProject.file("../../LICENSE.txt")) {
        rename { "LICENSE-$it" }
    }
}
