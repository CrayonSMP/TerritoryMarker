plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
}

group = "space.qouve"
version = "1.0-SNAPSHOT"

val libs = "space.qouve.libs"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.momirealms.net/releases/")
    maven("https://repo.codemc.io/repository/maven-releases/")
}

dependencies {
    // Provided by the server
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    compileOnly("net.momirealms:craft-engine-core:26.11")
    compileOnly("net.momirealms:craft-engine-bukkit:26.11")

    // Bundled into the plugin jar
    implementation("com.github.retrooper:packetevents-spigot:2.14.0")
    implementation("com.j256.ormlite:ormlite-jdbc:6.1")
    implementation("org.mariadb.jdbc:mariadb-java-client:3.5.1")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    shadowJar {
        archiveClassifier.set("")

        filesMatching("META-INF/services/**") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
        mergeServiceFiles()

        relocate("com.github.retrooper", "$libs.packetevents")
        relocate("io.github.retrooper", "$libs.packetevents")
        relocate("com.j256.ormlite", "$libs.ormlite")
        relocate("org.mariadb.jdbc", "$libs.mariadb")

        dependencies {
            exclude { it.moduleGroup == "net.kyori" && it.moduleName != "adventure-nbt" }
            exclude(dependency("com.google.code.gson:.*:.*"))
        }

        minimize {
            exclude(dependency("com.j256.ormlite:.*:.*"))
            exclude(dependency("org.mariadb.jdbc:.*:.*"))
        }
    }

    build {
        dependsOn(shadowJar)
    }

    test {
        useJUnitPlatform()
    }
}