plugins {
    kotlin("jvm") version "1.9.24"
    kotlin("kapt") version "1.9.24"
    id("io.micronaut.application") version "4.3.8"
}

version = "0.1"
group = "smarty"

repositories {
    mavenCentral()
}

dependencies {
    kapt("io.micronaut:micronaut-http-validation")
    kapt("io.micronaut.serde:micronaut-serde-processor")
    implementation("io.micronaut:micronaut-http-client")
    implementation("io.micronaut.kotlin:micronaut-kotlin-runtime")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    implementation("io.nats:jnats:2.26.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    runtimeOnly("org.yaml:snakeyaml")
    runtimeOnly("ch.qos.logback:logback-classic")
    runtimeOnly("com.fasterxml.jackson.module:jackson-module-kotlin")
    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}

application {
    mainClass.set("smarty.ApplicationKt")
}

kotlin {
    jvmToolchain(17)
}

micronaut {
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("smarty.*")
    }
}

tasks.register<JavaExec>("runMain") {
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("smarty.MainKt")
}

tasks.register<JavaExec>("runNeud") {
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("smarty.NeudKt")
}

tasks.register<JavaExec>("runNeudPersisted") {
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("smarty.NeudPersistedKt")
}

tasks.register<JavaExec>("runMat") {
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("smarty.MatrixKt")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        showStandardStreams = true
        showStackTraces = true
        events("passed", "failed", "skipped", "standardOut", "standardError")
    }
}
