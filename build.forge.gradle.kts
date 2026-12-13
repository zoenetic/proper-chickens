import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev.legacyforge") version "2.0.150"
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-forge"

val requiredJava = JavaVersion.VERSION_17

legacyForge {
    version = "${sc.current.version}-${sc.properties["deps.forge"]}"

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

mixin {
    add(sourceSets.main.get(), "${sc.properties["mod.id"]}.refmap.json")
    config("${sc.properties["mod.id"]}.mixins.json")
}

dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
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
        filesMatching(listOf("META-INF/mods.toml", "*.mixins.json", "pack.mcmeta")) { expand(props) }

        val refmap = "${sc.properties["mod.id"]}.refmap.json"
        inputs.property("refmap", refmap)
        filesMatching("*.mixins.json") { filter { if (it == "{") "{\n  \"refmap\": \"$refmap\"," else it } }
        exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")

        val chickens = "assets/minecraft/textures/entity/chicken"
        filesMatching("$chickens/chicken_temperate.png") { path = "assets/minecraft/textures/entity/chicken.png" }
        exclude("$chickens/chicken_warm.png", "$chickens/chicken_cold.png")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    withType<Jar> {
        from("../../LICENSE")
    }

    jar {
        manifest.attributes("MixinConfigs" to "${sc.properties["mod.id"]}.mixins.json")
    }

    compileTestJava {
        enabled = false
    }
}

publishMods {
    file = tasks.named<Jar>("reobfJar").flatMap { it.archiveFile }
    version = "${project.version}-forge"
    displayName = "${sc.properties["mod.name"]} ${sc.properties["mod.version"]} for Forge ${sc.current.version}"
    changelog = providers.environmentVariable("CHANGELOG").orElse("")
    type = if ("-" in sc.properties["mod.version"]) BETA else STABLE
    modLoaders.add("forge")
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
