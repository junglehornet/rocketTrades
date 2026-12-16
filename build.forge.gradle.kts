plugins {
    id("net.neoforged.moddev.legacyforge")
    id("me.modmuss50.mod-publish-plugin")
}

val mcVersion = stonecutter.current.version
val modId = property("mod_id").toString()
val modVersion = property("mod_version").toString()
val javaVersion = property("java_version").toString().toInt()

version = "$modVersion+$mcVersion-forge"
group = property("mod_group").toString()

base {
    archivesName.set(modId)
}

stonecutter {
    constants["fabric"] = false
    constants["forge"] = true
    constants["neoforge"] = false
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

legacyForge {
    version = property("forge_version").toString()

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

repositories {
    mavenCentral()
}

val modName = project.property("mod_name").toString()
val modDescription = project.property("mod_description").toString()
val modAuthor = project.property("mod_author").toString()
val modLicense = project.property("mod_license").toString()
val modHomepage = project.property("mod_homepage").toString()
val modIssues = project.property("mod_issues").toString()
val forgeLoaderRange = project.property("forge_loader_range").toString()
val forgeVersionRange = project.property("forge_version_range").toString()
val mcRangeForge = project.property("mc_range_forge").toString()

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_description" to modDescription,
        "mod_author" to modAuthor,
        "mod_license" to modLicense,
        "mod_homepage" to modHomepage,
        "mod_issues" to modIssues,
        "forge_loader_range" to forgeLoaderRange,
        "forge_version_range" to forgeVersionRange,
        "mc_range_forge" to mcRangeForge
    )
    inputs.properties(props)
    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
        expand(props)
    }
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml", "rockettrades.mixins.json")
}

tasks.register<Copy>("collectJar") {
    from(tasks.named("reobfJar"))
    into(rootProject.layout.buildDirectory.dir("libs"))
}

tasks.build {
    finalizedBy("collectJar")
}

publishMods {
    file.set(tasks.named<org.gradle.jvm.tasks.Jar>("reobfJar").flatMap { it.archiveFile })
    displayName.set("RocketTrades $modVersion (Forge $mcVersion)")
    version.set(project.version.toString())
    type.set(STABLE)
    modLoaders.add("forge")
    changelog.set(providers.environmentVariable("CHANGELOG").orElse("Release $modVersion"))
    dryRun.set(providers.environmentVariable("PUBLISH_DRY_RUN").map { it.toBoolean() }.orElse(false))

    val pubVersions = property("pub_mc_versions").toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }

    modrinth {
        projectId.set(providers.environmentVariable("MODRINTH_PROJECT_ID").orElse(property("modrinth_project_id").toString()))
        accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
        minecraftVersions.addAll(pubVersions)
    }

    curseforge {
        projectId.set(providers.environmentVariable("CURSEFORGE_PROJECT_ID").orElse(property("curseforge_project_id").toString()))
        accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
        minecraftVersions.addAll(pubVersions)
        client.set(false)
        server.set(true)
    }
}
