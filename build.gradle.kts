import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.bundling.Jar
import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    id("org.gradle.java-library")
}

group = "pk.ajneb97"
version = "1.24.4"

extensions.configure<JavaPluginExtension> {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

// VaultAPI drags in an ancient org.bukkit:bukkit providing the same Gradle
// capability as paper-api; always select the (dynamically resolved) paper-api.
configurations.configureEach {
    resolutionStrategy.capabilitiesResolution {
        withCapability("org.bukkit:bukkit") {
            select("io.papermc.paper:paper-api:26.1.2.build.+")
        }
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://repo.helpch.at/releases/")
    maven("https://jitpack.io")
    maven("https://libraries.minecraft.net/")
}

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(libs.placeholderapi)
    compileOnly(libs.vault)
    compileOnly(libs.authlib)
    compileOnly(libs.jetbrains.annotations)
    implementation(libs.hikari)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<ProcessResources>().configureEach {
    val pluginVersion = version.toString()
    inputs.property("projectVersion", pluginVersion)
    filesMatching(listOf("plugin.yml", "paper-plugin.yml")) {
        expand("projectVersion" to pluginVersion)
    }
}

// HikariCP (and its slf4j dependency) ship inside the plugin jar,
// replacing the old Maven shade configuration.
tasks.named<Jar>("jar") {
    archiveBaseName.set("PlayerKits2")
    archiveClassifier.set("")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val runtimeFiles = configurations.named("runtimeClasspath").get()
        .filter { it.name.contains("Hikari") || it.name.contains("slf4j") }
    from(runtimeFiles.map { zipTree(it) })
}
