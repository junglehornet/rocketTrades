pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "rockettrades"

stonecutter {
    create(rootProject) {
        fun target(mcVersion: String, loader: String, buildScript: String) {
            version("$mcVersion-$loader", mcVersion).buildscript(buildScript)
        }

        // 1.20.1 (Java 17, pre-DataComponents, Forge + Fabric)
        target("1.20.1", "fabric", "build.fabric-remap.gradle.kts")
        target("1.20.1", "forge", "build.forge.gradle.kts")

        // 1.21.1 (Java 21, DataComponents + ItemCost, NeoForge + Fabric)
        target("1.21.1", "fabric", "build.fabric-remap.gradle.kts")
        target("1.21.1", "neoforge", "build.neoforge.gradle.kts")

        // 1.21.4 (Java 21, RegistryAccess.lookupOrThrow)
        target("1.21.4", "fabric", "build.fabric-remap.gradle.kts")
        target("1.21.4", "neoforge", "build.neoforge.gradle.kts")

        // 1.21.5 (Java 21, ResourceKey<VillagerProfession>, DataComponentExactPredicate)
        target("1.21.5", "fabric", "build.fabric-remap.gradle.kts")
        target("1.21.5", "neoforge", "build.neoforge.gradle.kts")

        // 1.21.11 (Java 21, Identifier rename + Permissions API)
        target("1.21.11", "fabric", "build.fabric-remap.gradle.kts")
        target("1.21.11", "neoforge", "build.neoforge.gradle.kts")

        // 26.1 (Java 25, unobfuscated, data-driven villager trades)
        target("26.1", "fabric", "build.fabric.gradle.kts")
        target("26.1", "neoforge", "build.neoforge.gradle.kts")

        // 26.4 (Java 25, latest release)
        target("26.4", "fabric", "build.fabric.gradle.kts")
        target("26.4", "neoforge", "build.neoforge.gradle.kts")

        vcsVersion = "26.4-fabric"
    }
}
