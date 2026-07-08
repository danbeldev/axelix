import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    id("shared")
}

val restAssuredVersion = "5.5.7"
val awaitilityVersion = "4.3.0"
val assertjVersion = "3.27.7"
val junitVersion = "5.11.4"
val slf4jVersion = "2.0.18"
val logbackVersion = "1.5.37"

dependencies {
    testImplementation("io.rest-assured:rest-assured:${restAssuredVersion}")
    testImplementation("io.rest-assured:json-path:${restAssuredVersion}")

    testImplementation("org.awaitility:awaitility:${awaitilityVersion}")
    testImplementation("org.assertj:assertj-core:${assertjVersion}")

    testImplementation("org.junit.jupiter:junit-jupiter-api:${junitVersion}")
    testImplementation("org.junit.jupiter:junit-jupiter-params:${junitVersion}")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${junitVersion}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("org.slf4j:slf4j-api:${slf4jVersion}")
    testRuntimeOnly("ch.qos.logback:logback-classic:${logbackVersion}")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.test {
    enabled = false
}

val e2eTest by tasks.registering(Test::class) {
    testClassesDirs = tasks.test.get().testClassesDirs
    classpath = tasks.test.get().classpath

    enabled = providers.gradleProperty("axelix.e2e.run").getOrElse("false").toBoolean()
    useJUnitPlatform()

    systemProperty("axelix.e2e.masterBaseUrl", providers.gradleProperty("axelix.e2e.masterBaseUrl").getOrElse("http://localhost:8080"))
    systemProperty("axelix.e2e.superAdmin.username", providers.gradleProperty("axelix.e2e.superAdmin.username").getOrElse("admin"))
    systemProperty("axelix.e2e.superAdmin.password", providers.gradleProperty("axelix.e2e.superAdmin.password").getOrElse("admin"))

    // Discovery mode
    systemProperty("axelix.e2e.discoveryModeAutoEnabled", providers.gradleProperty("axelix.e2e.discoveryModeAutoEnabled").getOrElse("false"))
    systemProperty("axelix.e2e.discoveryModeSelfRegEnabled", providers.gradleProperty("axelix.e2e.discoveryModeSelfRegEnabled").getOrElse("true"))

    // Auth mode
    systemProperty("axelix.e2e.authModeLocalEnabled", providers.gradleProperty("axelix.e2e.authModeLocalEnabled").getOrElse("true"))
    systemProperty("axelix.e2e.authModeOAuth2Enabled", providers.gradleProperty("axelix.e2e.authModeOAuth2Enabled").getOrElse("false"))

    // MCP server
    systemProperty("axelix.e2e.mcpEnabled", providers.gradleProperty("axelix.e2e.mcpEnabled").getOrElse("true"))

    testLogging {
        showStandardStreams = true
        events("passed", "skipped", "failed")
    }
}