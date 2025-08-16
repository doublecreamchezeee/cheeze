plugins {
    id("org.springframework.boot") version "3.3.4" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
    kotlin("jvm") version "2.0.20" apply false
    kotlin("plugin.spring") version "2.0.20" apply false
}

allprojects {
    group = "backend"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }
}
