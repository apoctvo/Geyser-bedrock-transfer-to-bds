plugins {
    java
}

group = "dev.seiken"
version = "1.0.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.opencollab.dev/main/")
}

dependencies {
    // Ganti ke versi Velocity lo kalau repo-nya ada (cek jd.papermc.io/velocity)
    compileOnly("com.velocitypowered:velocity-api:4.1.0-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:4.1.0-SNAPSHOT")
    compileOnly("org.geysermc.geyser:api:2.4.0-SNAPSHOT")
}

tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
