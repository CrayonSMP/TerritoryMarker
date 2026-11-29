plugins {
    id("java")
    id("com.gradleup.shadow") version "9.0.0-beta12"
}

group = "space.qouve"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    // Paper-API im aktuellen 26.x-Format (enthält Bukkit & Spigot)
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")

    // ORMLite & MariaDB Treiber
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
        relocate("com.j256.ormlite", "space.qouve.libs.ormlite")
        relocate("org.mariadb.jdbc", "space.qouve.libs.mariadb")
        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }

    test {
        useJUnitPlatform()
    }
}
