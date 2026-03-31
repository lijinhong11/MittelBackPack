plugins {
    java
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT")
    compileOnly("dev.jorel:commandapi-paper-core:11.1.0")

    compileOnly("io.github.lijinhong11:MDatabase:1.1.0")
    compileOnly("io.github.lijinhong11:MittelLib:1.0.3")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"

    options.release = 21

    sourceCompatibility = "21"
    targetCompatibility = "21"
}
