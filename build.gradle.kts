import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  id("com.diffplug.spotless") version "6.25.0"
  kotlin("jvm") version "1.9.0"
  kotlin("plugin.serialization") version "1.9.0"
  application
}

group = "com.yome"

version = "0.1.0-SNAPSHOT"

repositories { mavenCentral() }

dependencyLocking { lockAllConfigurations() }

dependencies {
  implementation(kotlin("stdlib"))
  implementation("org.postgresql:postgresql:42.7.12")
  implementation("org.flywaydb:flyway-core:10.20.1")
  implementation("org.flywaydb:flyway-database-postgresql:10.20.1")
  // Align Flyway's Jackson modules with the fixes for CVE-2026-89425 and CVE-2026-110879.
  implementation(platform("com.fasterxml.jackson:jackson-bom:2.18.12"))
  implementation("redis.clients:jedis:5.2.0")
  implementation(platform("io.netty:netty-bom:4.1.137.Final"))
  implementation("org.yaml:snakeyaml:2.2")
  implementation("io.ktor:ktor-server-core-jvm:2.3.13")
  implementation("io.ktor:ktor-server-netty-jvm:2.3.13")
  implementation("io.ktor:ktor-server-content-negotiation-jvm:2.3.13")
  implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:2.3.13")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

  constraints {
    // CVE-2024-25710 and CVE-2024-26308 are fixed in 1.26.0; remove when all parents use that or
    // newer.
    implementation("org.apache.commons:commons-compress:1.26.1")
    // CVE-2025-48924 is fixed in 3.18.0; remove when all parents resolve to that or newer.
    implementation("org.apache.commons:commons-lang3:3.20.0")
    // CVE-2026-59171; remove when all parents resolve to 20260719 or newer.
    implementation("org.json:json:20260719")
  }

  testImplementation(kotlin("test"))
  testImplementation("org.testcontainers:junit-jupiter:1.21.4")
  testImplementation("org.testcontainers:postgresql:1.21.4")
}

java {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

application { mainClass.set("com.yome.dozor.bootstrap.ApplicationKt") }

spotless {
  kotlin {
    target("src/**/*.kt")
    ktfmt().googleStyle()
  }

  kotlinGradle {
    target("*.gradle.kts")
    ktfmt().googleStyle()
  }
}

tasks.test { useJUnitPlatform() }
