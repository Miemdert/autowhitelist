plugins {
    java
}

allprojects {
    group = property("group") as String
    version = property("version") as String
}

subprojects {
    apply(plugin = "java")

    java {
        val javaVersion = JavaLanguageVersion.of(property("java_version") as String)
        toolchain.languageVersion.set(javaVersion)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://maven.fabricmc.net/")
        maven("https://oss.sonatype.org/content/repositories/snapshots/")
        flatDir {
            dirs("libs")
        }
    }
}