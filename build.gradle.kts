plugins {
    id("java")
}

group = "com.freitaseric"
version = "0.4.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

val generateVersion = tasks.register<Copy>("generateVersion") {
    description = ""
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/version"))
    inputs.property("version", version)
    expand("version" to version)
}

sourceSets.main {
    java.srcDir(generateVersion)
}

tasks.test {
    useJUnitPlatform()
    systemProperty("venus.version", version)
    testLogging {
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}