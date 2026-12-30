import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev") version "2.0.152"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-neoforge"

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

// The origin Maven host is not reachable from every region, and ModDevGradle
// adds it before this script runs. Replace the repository set with NeoForged's
// CloudFront mirror so its internal configurations (NeoForm Runtime, etc.) do
// not try the unreachable origin first.
repositories.clear()
repositories {
    maven("https://neoforged.forgecdn.net/releases/") { name = "NeoForged CDN" }
    maven("https://neoforged.forgecdn.net/mojang-meta") { name = "Mojang Meta CDN" }
    maven("https://libraries.minecraft.net/") { name = "Minecraft Libraries" }
    maven("https://maven.aliyun.com/repository/public/") { name = "Aliyun Central" }
    mavenCentral()
}

neoForge {
    version = sc.properties["deps.neo_loader"]

    mods {
        register(sc.properties["mod.id"]) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            gameDirectory = rootProject.file("../../run/neoforge/${sc.current.version}/client")
            client()
        }
        register("server") {
            gameDirectory = rootProject.file("../../run/neoforge/${sc.current.version}/server")
            server()
        }
    }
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
        put("loader", sc.properties["deps.neo_loader"])
    }
    inputs.properties(props)
    filesMatching(listOf("META-INF/mods.toml", "META-INF/neoforge.mods.toml")) {
        expand(props)
    }
    if (sc.current.parsed < "1.20.5") {
        exclude("META-INF/neoforge.mods.toml")
    } else {
        exclude("META-INF/mods.toml")
    }
}

tasks.withType<Jar> {
    from(rootProject.file("../../LICENSE.txt")) {
        rename { "LICENSE-$it" }
    }
}

tasks.named("createMinecraftArtifacts") {
    dependsOn("stonecutterGenerate")
    usesService(StonecutterTaskMutexService.create(gradle, name))
}
