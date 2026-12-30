plugins {
    kotlin("jvm") version "2.4.0"
}

group = "pl.maro"
version = "1.0-SNAPSHOT"
val kotestVersion = "6.3.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("io.kotest:kotest-runner-junit5:$kotestVersion")
    testImplementation("io.kotest:kotest-assertions-core:$kotestVersion")
}

kotlin {
    jvmToolchain(26)
}

tasks.test {
    useJUnitPlatform()
}