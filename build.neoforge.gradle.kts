import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev") version "2.0.150"
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-neoforge"

val requiredJava: JavaVersion =
    when {
        sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
        else -> JavaVersion.VERSION_21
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
            gameDirectory = file("../../run/")
            client()
        }
    }
}

java {
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
    toolchain.languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
}

tasks {
    processResources {
        val props =
            mapOf(
                "id" to sc.properties["mod.id"],
                "name" to sc.properties["mod.name"],
                "version" to sc.properties["mod.version"],
                "minecraft" to sc.properties["mod.mc_compat"],
                "java" to "JAVA_${requiredJava.majorVersion}",
                "client_mixins" to sc.properties["mod.client_mixins"],
            )
        inputs.properties(props)
        if (sc.current.parsed < "1.21.5") {
            val chickens = "assets/minecraft/textures/entity/chicken"
            filesMatching("$chickens/chicken_temperate.png") { path = "assets/minecraft/textures/entity/chicken.png" }
            exclude("$chickens/chicken_warm.png", "$chickens/chicken_cold.png")
        }
        inputs.properties(props)
        filesMatching(listOf("META-INF/neoforge.mods.toml", "*.mixins.json")) { expand(props) }
        exclude("fabric.mod.json", "META-INF/mods.toml", "pack.mcmeta")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    withType<Jar> {
        from("../../LICENSE")
    }

    compileTestJava {
        enabled = false
    }
}

publishMods {
    file = tasks.jar.flatMap { it.archiveFile }
    version = "${project.version}-neoforge"
    displayName = "${sc.properties["mod.name"]} ${sc.properties["mod.version"]} for NeoForge ${sc.current.version}"
    changelog = providers.environmentVariable("CHANGELOG").orElse("")
    type = if ("-" in sc.properties["mod.version"]) BETA else STABLE
    modLoaders.add("neoforge")
    dryRun = providers.environmentVariable("MODRINTH_TOKEN").map { false }.orElse(true)

    modrinth {
        projectId = sc.properties["publish.modrinth"]
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        environment = CLIENT_ONLY
        minecraftVersions.addAll(
            sc.properties
                .rawOrNull("mod", "mc_releases")
                ?.asList()
                .orEmpty()
                .map { it.toString() },
        )
    }
}
