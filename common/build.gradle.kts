plugins {
    `java-library`
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:${property("paper_version")}")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.0")
    implementation("com.opencsv:opencsv:5.12.0")
    implementation("org.yaml:snakeyaml:2.2")
    compileOnly("org.miendert.localize.Localize:lclz:1.1")
    compileOnly("org.miendert.localize.Localize:lclzfabric:1.1")
}