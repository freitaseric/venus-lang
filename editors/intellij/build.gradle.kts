plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

// The plugin has its own version, apart from the language.
version = "0.1.0"

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    intellijPlatform {
        // Builds against an installed IDE, to avoid downloading one. Another path: -PideaPath=...
        local(providers.gradleProperty("ideaPath").orElse("/Applications/IntelliJ IDEA.app"))
        bundledPlugin("org.jetbrains.plugins.textmate")
        bundledModule("intellij.platform.lsp")
    }
}

intellijPlatform {
    buildSearchableOptions = false
    instrumentCode = false
    pluginConfiguration {
        // LspIntegrationProvider exists since 2026.1.4.
        ideaVersion { sinceBuild = "261" }
    }
}

tasks.prepareSandbox {
    // The same grammar the other editors use.
    from("../textmate") { into(pluginName.map { "$it/textmate" }) }
}
