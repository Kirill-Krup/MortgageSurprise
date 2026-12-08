plugins {
	java
	id("org.springframework.boot") version "4.1.2"
	id("io.spring.dependency-management") version "1.1.7"
    kotlin("jvm") version "2.3.0"
    id("io.qameta.allure") version "3.0.0"
}

group = "com.surprise"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenLocal()
	mavenCentral()
}

dependencies {
    // region Core & Custom Libraries
    implementation("com.surprise:common-lib")
    // endregion

    // region Spring Boot Starters (Web, Security & Core)
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    // endregion

    // region Data & Databases (SQL, NoSQL, Cache)
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("com.github.ben-manes.caffeine:caffeine")
    runtimeOnly("org.postgresql:postgresql")
    // endregion

    // region Database Migrations
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    // endregion

    // region Messaging & Streaming
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.amqp:spring-rabbit-stream")
    // endregion

    // region HTTP Clients & Utils
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:5.0.3")
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")
    implementation("com.github.librepdf:openpdf:2.0.3")
    // endregion

    // region Observability & Telemetry (Metrics, Tracing, Logs)
    implementation(platform("net.ttddyy.observation:datasource-micrometer-bom:2.3.0"))
    implementation("org.springframework.boot:spring-boot-starter-opentelemetry")
    implementation("io.opentelemetry:opentelemetry-exporter-otlp")
    implementation("io.opentelemetry:opentelemetry-api-incubator:1.62.0-alpha")
    implementation("net.ttddyy.observation:datasource-micrometer-opentelemetry")
    implementation("net.ttddyy.observation:datasource-micrometer-spring-boot")
    implementation("io.opentelemetry.instrumentation:opentelemetry-logback-appender-1.0:2.21.0-alpha")
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    // endregion

    // region Code Generation (Lombok)
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")
    // endregion

    // region Base Testing Frameworks
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-mail-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.26.0")
    // endregion

    // region Integration Testing (Testcontainers & Wiremock)
    testImplementation("org.testcontainers:junit-jupiter:1.20.4")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.springframework.boot:spring-boot-starter-mongodb-test")
    testImplementation("org.testcontainers:testcontainers-mongodb")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-rabbitmq")
    testImplementation("com.redis:testcontainers-redis:2.2.4")
    testImplementation("redis.clients:jedis")
    testImplementation("ch.martinelli.oss:testcontainers-mailpit:1.3.0")
    testImplementation("org.wiremock:wiremock-standalone:3.12.1")
    // endregion

    // region UI, HTTP & API Testing (Selenide & Retrofit)
    testImplementation("com.codeborne:selenide:7.3.2")
    testImplementation("com.squareup.retrofit2:retrofit:2.11.0")
    testImplementation("com.squareup.retrofit2:converter-jackson:2.11.0")
    testImplementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // endregion

    // region Test Reporting (Allure)
    testImplementation("io.qameta.allure:allure-junit5:2.27.0")
    testImplementation("io.qameta.allure:allure-selenide:2.27.0")
    testImplementation("io.qameta.allure:allure-okhttp3:2.27.0")
    // endregion
}

tasks.withType<Test> {
	useJUnitPlatform()
}

tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("ui")
    }
}

tasks.register<Test>("unitTest") {
    description = "Runs unit tests."
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        excludeTags("integration", "ui")
    }
}

tasks.register<Test>("integrationTest") {
    description = "Runs integration tests with Testcontainers."
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("integration")
    }
}

tasks.register<Test>("uiTest") {
    description = "Runs UI tests with Selenide and Testcontainers."
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("ui")
    }
    systemProperty("ui.base.url", System.getProperty("ui.base.url", ""))
    systemProperty("selenide.headless", System.getProperty("selenide.headless", "true"))
    systemProperty("selenide.browser", System.getProperty("selenide.browser", "chrome"))
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showExceptions = true
        showStackTraces = true
    }
}
