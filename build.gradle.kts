import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    kotlin("jvm") version "2.4.20-Beta1"
    id("com.gradleup.shadow") version "9.5.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("de.eldoria.plugin-yml.paper") version "0.7.1"
}

group= "cat.emir"
version= "2.0.0"

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.skriptlang.org/releases")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    paperLibrary("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    compileOnly("net.luckperms:api:5.5")
    compileOnly("me.clip:placeholderapi:2.12.2")
    compileOnly("com.github.SkriptLang:Skript:2.12.2")

    // for echolib
    implementation("cat.emir:EchoLib:1.0.6")
    paperLibrary("org.spongepowered:configurate-yaml:4.1.2")
    paperLibrary("io.github.classgraph:classgraph:4.8.179")
    paperLibrary("com.h2database:h2:2.3.232")
    paperLibrary("com.zaxxer:HikariCP:7.0.2")
}

tasks {
    runServer {
        minecraftVersion("1.21.11")
        jvmArgs("-Xms2G", "-Xmx2G", "-Dcom.mojang.eula.agree=true")
        downloadPlugins {
            modrinth("viaversion", "5.9.0")
            modrinth("viabackwards", "5.9.0")
            modrinth("luckperms", "v5.5.17-bukkit")
            modrinth("placeholderapi", "2.12.2")
            modrinth("skript", "2.13.2")
            url("https://github.com/SkriptLang/skript-reflect/releases/download/v2.6.1/skript-reflect-2.6.1.jar")
        }
    }

    jar.get().enabled = false

    build {
        dependsOn("shadowJar")
    }

    shadowJar {
        archiveClassifier = ""
    }
}

// Configuring paper-plugin.yml
paper {
    authors = listOf("EmirhanTr3")
    description = "Replace the vanilla nametags with text displays."
    website = "https://github.com/EmirhanTr3/EchoIdentity"
    main = "cat.emir.echoidentity.EchoIdentity"
    loader = "cat.emir.echoidentity.load.LibraryLoader"
    apiVersion = "1.21.11"

    // Keep this on!
    generateLibrariesJson = true

    serverDependencies {
        register("LuckPerms") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
        register("PlaceholderAPI") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
        register("Skript") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
    }
}

kotlin {
    jvmToolchain(21)
}
