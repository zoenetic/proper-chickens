import java.util.zip.ZipFile

plugins {
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-fabric"

val requiredJava: JavaVersion =
    when {
        sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
        sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
        else -> JavaVersion.VERSION_17
    }

val fabricApi = "net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}"

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modLocalRuntime(fabricApi)
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("net.fabricmc:fabric-loader-junit:${sc.properties["deps.fabric_loader"]}")
    if (sc.current.parsed >= "26.1") {
        testRuntimeOnly(fabricApi)
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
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
                "loader" to Regex("\\d+\\.\\d+").find(sc.properties["deps.fabric_loader"])!!.value,
                "java" to "JAVA_${requiredJava.majorVersion}",
                "client_mixins" to sc.properties["mod.client_mixins"],
            )
        inputs.properties(props)
        if (sc.current.parsed < "1.21.5") {
            val chickens = "assets/minecraft/textures/entity/chicken"
            filesMatching("$chickens/chicken_temperate.png") { path = "assets/minecraft/textures/entity/chicken.png" }
            exclude("$chickens/chicken_warm.png", "$chickens/chicken_cold.png")
        }
        filesMatching(listOf("fabric.mod.json", "*.mixins.json")) { expand(props) }
        exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "pack.mcmeta")
    }

    withType<Jar> {
        from("../../LICENSE")
    }
}

publishMods {
    file = loomx.modJar.flatMap { it.archiveFile }
    version = "${project.version}-fabric"
    displayName = "${sc.properties["mod.name"]} ${sc.properties["mod.version"]} for Fabric ${sc.current.version}"
    changelog = providers.environmentVariable("CHANGELOG").orElse("")
    type = if ("-" in sc.properties["mod.version"]) BETA else STABLE
    modLoaders.add("fabric")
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
        requires("fabric-api")
    }
}

tasks.test {
    useJUnitPlatform()
}

val verifyJar =
    tasks.register("verifyJar") {
        group = "verification"

        val shipped = publishMods.file
        inputs.file(shipped)

        val expectedMixins =
            sc.properties["mod.client_mixins"]
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
                .toSet()

        val prefix = "assets/minecraft/textures/entity/"
        val expectedTextures =
            if (sc.current.parsed >= "1.21.5") {
                setOf("${prefix}chicken/chicken_temperate.png", "${prefix}chicken/chicken_cold.png", "${prefix}chicken/chicken_warm.png")
            } else {
                setOf("${prefix}chicken.png")
            }

        doLast {
            ZipFile(shipped.get().asFile).use { zip ->
                check(zip.getEntry("fabric.mod.json") != null) { "Fabric mod json does not exist" }
                check(zip.getEntry("META-INF/neoforge.mods.toml") == null) { "Neoforge mods toml should not exist" }
                check(zip.getEntry("META-INF/mods.toml") == null) { "Mods toml should not exist" }
                check(zip.getEntry("pack.mcmeta") == null) { "Pack.mcmeta should not exist" }

                var fabricModJsonEntry = zip.getEntry("fabric.mod.json")
                check(
                    !zip
                        .getInputStream(fabricModJsonEntry)
                        .bufferedReader()
                        .readText()
                        .contains($$"${"),
                )
                { $$"fabric.mod.json contains literal ${ in " + zip.name }

                var mixinConfigEntry = zip.getEntry("properchickens.mixins.json")
                var mixinConfigText = zip.getInputStream(mixinConfigEntry).bufferedReader().readText()
                check(!mixinConfigText.contains($$"${"))
                { $$"properchickens.mixins.json contains literal ${ in " + zip.name }

                var mixinConfig = groovy.json.JsonSlurper().parseText(mixinConfigText) as Map<*, *>
                val client = mixinConfig["client"] as? List<*> ?: throw GradleException("Mixin config has no client list")
                val mixins = client.map { it as String }.toSet()

                check(mixins == expectedMixins)
                {
                    "Invalid set of client mixins in ${zip.name}: want ${expectedMixins.joinToString(
                        ", ",
                    )} got: ${mixins.joinToString(", ")}"
                }

                mixins.forEach {
                    var path = mixinConfig["package"].toString().replace('.', '/')
                    check(zip.getEntry("$path/$it.class") != null)
                    { "$path/$it.class missing from jar ${zip.name}" }
                }

                var textures =
                    zip
                        .entries()
                        .asSequence()
                        .filter {
                            !it.isDirectory && it.name.endsWith(".png")
                        }.map {
                            it.name
                        }.toSet()
                check(textures == expectedTextures)
                {
                    "Invalid set of textures in ${zip.name}: want ${expectedTextures.joinToString(
                        ", ",
                    )} got: ${textures.joinToString(", ")}"
                }
            }
        }
    }

tasks.named("check") { dependsOn(verifyJar) }
tasks.named("publishModrinth") { dependsOn(verifyJar) }
