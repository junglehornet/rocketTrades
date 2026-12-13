plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.150" apply false
    id("me.modmuss50.mod-publish-plugin") version "2.2.1" apply false
}

stonecutter active "26.4-fabric"

stonecutter tasks {
    order("publishMods")
}

tasks.register("chiseledBuild") {
    group = "project"
    description = "Builds all Stonecutter version/loader targets"
    dependsOn(subprojects.map { "${it.path}:build" })
}

tasks.register("chiseledPublishMods") {
    group = "publishing"
    description = "Publishes all Stonecutter version/loader targets to Modrinth and CurseForge"
    dependsOn(subprojects.map { "${it.path}:publishMods" })
}
