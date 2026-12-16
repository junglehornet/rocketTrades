plugins {
    id("net.neoforged.moddev")
    id("me.modmuss50.mod-publish-plugin")
}

val mcVersion = stonecutter.current.version
val modId = property("mod_id").toString()
val modVersion = property("mod_version").toString()
val javaVersion = property("java_version").toString().toInt()
val useMixin = stonecutter.eval(mcVersion, ">=26.1")

version = "$modVersion+$mcVersion-neoforge"
group = property("mod_group").toString()

base {
    archivesName.set(modId)
}

stonecutter {
    constants["fabric"] = false
    constants["forge"] = false
    constants["neoforge"] = true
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

neoForge {
    version = property("neoforge_version").toString()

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
val neoforgeLoaderRange = project.property("neoforge_loader_range").toString()
val neoforgeVersionRange = project.property("neoforge_version_range").toString()
val mcRangeNeoforge = project.property("mc_range_neoforge").toString()

tasks.processResources {
    val mixinsSection = if (useMixin) {
        """
        [[mixins]]
        config = "rockettrades.mixins.json"
        """.trimIndent()
    } else {
        ""
    }
    val props = mapOf(
        "version" to project.version.toString(),
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_description" to modDescription,
        "mod_author" to modAuthor,
        "mod_license" to modLicense,
        "mod_homepage" to modHomepage,
        "mod_issues" to modIssues,
        "neoforge_loader_range" to neoforgeLoaderRange,
        "neoforge_version_range" to neoforgeVersionRange,
        "mc_range_neoforge" to mcRangeNeoforge,
        "mixins_section" to mixinsSection
    )
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(props)
    }
    exclude("fabric.mod.json", "META-INF/mods.toml", "pack.mcmeta")
    if (!useMixin) {
        exclude("rockettrades.mixins.json")
    }
}

tasks.register<Copy>("collectJar") {
    from(tasks.jar)
    into(rootProject.layout.buildDirectory.dir("libs"))
}

tasks.build {
    finalizedBy("collectJar")
}

publishMods {
    file.set(tasks.jar.flatMap { it.archiveFile })
    displayName.set("RocketTrades $modVersion (NeoForge $mcVersion)")
    version.set(project.version.toString())
    type.set(STABLE)
    modLoaders.add("neoforge")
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
