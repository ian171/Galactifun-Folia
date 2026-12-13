plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.3.0"
    id("io.freefair.lombok") version "9.8.2"
    id("net.minecrell.plugin-yml.bukkit") version "0.6.0"
    //id("xyz.jpenilla.run-paper") version "2.2.0"
}

repositories {
    mavenLocal()
    mavenCentral()
    maven(url = "https://repo.papermc.io/repository/maven-public/")
    maven(url = "https://jitpack.io")
}

dependencies {
    // Folia API for 1.20.4+ with region-based threading support
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("io.github.TheBusyBiscuit:Slimefun4:RC-37")
    compileOnly("com.google.code.findbugs:jsr305:3.0.2")
    compileOnly("org.apache.commons:commons-lang3:3.12.0")
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testImplementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
}

group = "io.github.addoncommunity.galactifun"
version = "MODIFIED"
description = "Galactifun"
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    archiveFileName = "galactifun.jar"
}

bukkit {
    name = rootProject.name
    description = "Space addon for Slimefun - Folia Compatible"
    main = "io.github.addoncommunity.galactifun.Galactifun"
    version = project.version.toString()
    authors = listOf("Seggan", "Mooy1", "GallowsDove", "ProfElements","Chen")
    apiVersion = "1.20"
    foliaSupported = true
    softDepend = listOf("ClayTech", "BentoBox")
    loadBefore = listOf("Multiverse-Core")
    depend = listOf("Slimefun")

    commands {
        register("galactifun") {
            description = "Galactifun main command"
            usage = "/galactifun <subcommand>"
            aliases = listOf("gf", "galactic")
        }
    }
}

//tasks.runServer {
//    downloadPlugins {
//        url("https://blob.build/dl/Slimefun4/Dev/1116")
//    }
//    maxHeapSize = "4G"
//    minecraftVersion("1.20.4")
//}
