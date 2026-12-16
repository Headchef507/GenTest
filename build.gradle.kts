plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.25"
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.hi.ms"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
}


// Configure Gradle IntelliJ Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-gradle-intellij-plugin.html
intellij {
    version.set("2024.1.7")
    type.set("IC") // Target IDE Platform

    plugins.set(listOf(/* Plugin Dependencies */))
}

dependencies {

    implementation("dev.langchain4j:langchain4j:0.36.2") // Or the latest version available
    implementation("dev.langchain4j:langchain4j-core:0.36.2") // Or the latest version available
    implementation("dev.langchain4j:langchain4j-ollama:0.36.2")
    implementation("dev.langchain4j:langchain4j-mistral-ai:0.36.2")
    implementation("com.github.javaparser:javaparser-core:3.25.8")
    implementation("org.eclipse.jdt:org.eclipse.jdt.core:3.37.0")
    implementation("com.google.googlejavaformat:google-java-format:1.32.0") //https://github.com/google/google-java-format
}

tasks {
    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }

    patchPluginXml {
        sinceBuild.set("241")
        untilBuild.set("243.*")
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}
