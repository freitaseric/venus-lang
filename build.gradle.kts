plugins {
    id("application")
}

group = "com.freitaseric"
version = "0.4.7-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // After changing this version, run tools/generate_lsp_metadata.py.
    implementation("org.eclipse.lsp4j:org.eclipse.lsp4j:1.0.0")
    // Line editing in the REPL. The JNI provider works in the native executables.
    implementation("org.jline:jline-reader:4.7.1")
    implementation("org.jline:jline-terminal-jni:4.7.1")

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
    // One jar with the dependencies inside, to run with `java -jar` and to build the native executables.
    from(configurations.runtimeClasspath.map { classpath -> classpath.map { zipTree(it) } }) {
        exclude("module-info.class", "META-INF/MANIFEST.MF", "META-INF/versions/*/module-info.class")
        // Signatures of the original jars do not match the merged one.
        exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "about.html")
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(listOf("LICENSE", "THIRD-PARTY.txt")) { into("META-INF") }
    manifest {
        attributes("Main-Class" to application.mainClass, "Enable-Native-Access" to "ALL-UNNAMED")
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