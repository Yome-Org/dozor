import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  id("com.diffplug.spotless") version "8.12.0"
  kotlin("jvm") version "2.5.0"
  kotlin("plugin.serialization") version "2.5.0"
  application
}

group = "com.yome"

version = "0.1.0-SNAPSHOT"

repositories { mavenCentral() }

dependencyLocking { lockAllConfigurations() }

dependencies {
  implementation(kotlin("stdlib"))
  implementation("org.postgresql:postgresql:42.7.15")
  implementation("org.flywaydb:flyway-core:13.13.0")
  implementation("org.flywaydb:flyway-database-postgresql:13.13.0")
  implementation("redis.clients:jedis:8.1.0")
  implementation(platform("io.netty:netty-bom:4.2.21.Final"))
  implementation("org.yaml:snakeyaml:2.7")
  implementation("io.ktor:ktor-server-core-jvm:3.6.2")
  implementation("io.ktor:ktor-server-netty-jvm:3.6.2")
  implementation("io.ktor:ktor-server-content-negotiation-jvm:3.6.2")
  implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:3.6.2")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

  constraints {
    implementation("com.fasterxml.jackson.core:jackson-core:2.23.0")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.23.0")
    implementation("org.apache.commons:commons-compress:1.28.0")
    implementation("org.apache.commons:commons-lang3:3.22.0")
    implementation("org.json:json:20260814")
    implementation("org.postgresql:postgresql:42.7.15")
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
