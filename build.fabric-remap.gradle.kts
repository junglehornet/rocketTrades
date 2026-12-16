plugins {
    id("net.fabricmc.fabric-loom-remap")
    id("me.modmuss50.mod-publish-plugin")
}

val mcVersion = stonecutter.current.version
val modId = property("mod_id").toString()
val modVersion = property("mod_version").toString()
val javaVersion = property("java_version").toString().toInt()

version = "$modVersion+$mcVersion-fabric"
group = property("mod_group").toString()

base {
    archivesName.set(modId)
}

stonecutter {
    constants["fabric"] = true
    constants["forge"] = false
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

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
}

val modName = project.property("mod_name").toString()
val modDescription = project.property("mod_description").toString()
val modAuthor = project.property("mod_author").toString()
val modLicense = project.property("mod_license").toString()
val modHomepage = project.property("mod_homepage").toString()
val modSources = project.property("mod_sources").toString()
val modIssues = project.property("mod_issues").toString()
val fabricLoaderVersion = project.property("fabric_loader_version").toString()
val mcRangeFabric = project.property("mc_range_fabric").toString()

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_description" to modDescription,
        "mod_author" to modAuthor,
        "mod_license" to modLicense,
        "mod_homepage" to modHomepage,
        "mod_sources" to modSources,
        "mod_issues" to modIssues,
        "fabric_loader_version" to fabricLoaderVersion,
        "mc_range_fabric" to mcRangeFabric,
        "java_version" to javaVersion.toString()
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") {
        expand(props)
        filter { line ->
            if (line.contains("rockettrades.mixins.json")) "" else line
        }
    }
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "pack.mcmeta", "rockettrades.mixins.json")
}

tasks.register<Copy>("collectJar") {
    from(tasks.remapJar)
    into(rootProject.layout.buildDirectory.dir("libs"))
}

tasks.build {
    finalizedBy("collectJar")
}

publishMods {
    file.set(tasks.remapJar.flatMap { it.archiveFile })
    displayName.set("RocketTrades $modVersion (Fabric $mcVersion)")
    version.set(project.version.toString())
    type.set(STABLE)
    modLoaders.add("fabric")
    changelog.set(providers.environmentVariable("CHANGELOG").orElse("Release $modVersion"))
    dryRun.set(providers.environmentVariable("PUBLISH_DRY_RUN").map { it.toBoolean() }.orElse(false))

    val pubVersions = property("pub_mc_versions").toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }

    modrinth {
        projectId.set(providers.environmentVariable("MODRINTH_PROJECT_ID").orElse(property("modrinth_project_id").toString()))
        accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
        minecraftVersions.addAll(pubVersions)
        requires("fabric-api")
    }

    curseforge {
        projectId.set(providers.environmentVariable("CURSEFORGE_PROJECT_ID").orElse(property("curseforge_project_id").toString()))
        accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
        minecraftVersions.addAll(pubVersions)
        client.set(false)
        server.set(true)
        requires("fabric-api")
    }
}
