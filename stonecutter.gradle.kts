import org.gradle.kotlin.dsl.register

stonecutter active "26.4-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)
    
    properties {
        tags(version, loader)
    }
    
    constants {
        match(loader, "fabric", "neoforge", "forge")
    }
}


tasks.register("reset") {
    group = "stonecutter"
    dependsOn("Reset active project")
}

for (node in stonecutter.versions) {
    tasks.register("use-${node.project}") {
        group = "stonecutter"
        dependsOn("Set active project to ${node.project}")
    }
}

tasks.register("buildAll") {
    group = "build"
    dependsOn(stonecutter.versions.map { ":${it.project}:build" })
}

tasks.register("publishAll") {
    group = "publishing"
    dependsOn(stonecutter.versions.map { ":${it.project}:publishMods" })
}