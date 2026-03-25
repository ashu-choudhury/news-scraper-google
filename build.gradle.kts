plugins {
    `java-library`
    application
    kotlin("jvm") version "2.2.21"
}

group = "com.ashuchoudhury"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jsoup:jsoup:1.18.3")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

java {
    withSourcesJar()
    withJavadocJar()
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runRealSmokeTest") {
    group = "verification"
    description = "Runs a live Google News smoke test against real network data."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.ashuchoudhury.newsscraper.tools.RealGoogleNewsSmokeTestKt")
}
