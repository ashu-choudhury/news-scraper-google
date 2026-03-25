plugins {
    `java-library`
    application
    `maven-publish`
    kotlin("jvm") version "2.2.21"
}

group = "com.github.ashu-choudhury"
version = providers.gradleProperty("VERSION_NAME").get()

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

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            groupId = project.group.toString()
            artifactId = "news-scraper-google"
            version = project.version.toString()

            pom {
                name.set("news-scraper-google")
                description.set("A Kotlin/JVM library for scraping Google News headlines and resolving full article content.")
                url.set("https://github.com/ashu-choudhury/news-scraper-google")

                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }

                developers {
                    developer {
                        id.set("ashu-choudhury")
                        name.set("Ashu Choudhury")
                    }
                }

                scm {
                    url.set("https://github.com/ashu-choudhury/news-scraper-google")
                    connection.set("scm:git:https://github.com/ashu-choudhury/news-scraper-google.git")
                    developerConnection.set("scm:git:ssh://git@github.com/ashu-choudhury/news-scraper-google.git")
                }
            }
        }
    }
}
