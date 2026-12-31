plugins {
    id("application")
}

group = "com.freitaseric"
version = "0.4.4-SNAPSHOT"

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

application {
    mainClass = "com.freitaseric.venus.Venus"
}

tasks.jar {
    from("LICENSE") { into("META-INF") }
    manifest {
        attributes("Main-Class" to application.mainClass)
    }
}

tasks.run.configure {
    // The REPL reads from the terminal.
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
    systemProperty("venus.version", version)
    testLogging {
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}