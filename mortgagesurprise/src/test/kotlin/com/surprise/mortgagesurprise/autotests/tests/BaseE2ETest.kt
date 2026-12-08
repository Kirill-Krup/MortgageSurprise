package com.surprise.mortgagesurprise.autotests.tests

import com.surprise.mortgagesurprise.qa.util.StateCleanerUtil
import org.junit.jupiter.api.BeforeEach
import org.testcontainers.containers.ComposeContainer
import org.testcontainers.containers.wait.strategy.Wait
import java.io.File
import java.net.http.HttpClient
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean

abstract class BaseE2ETest {

    @BeforeEach
    fun cleanAllState() {
        if (composeStarted.get()) {
            StateCleanerUtil.clean(httpClient, COMPOSE_CONTAINER)
        }
    }

    companion object {
        private val httpClient: HttpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build()

        private val composeStarted = AtomicBoolean(false)

        private fun resolveComposeFile(): File {
            val candidates = listOf(
                Path.of("..", "docker-compose.e2e.yml"),
                Path.of("docker-compose.e2e.yml")
            )
            return candidates.firstOrNull { Files.exists(it) }?.toFile()
                ?: error("Could not locate docker-compose.e2e.yml from ${Path.of("").toAbsolutePath()}")
        }

        val COMPOSE_CONTAINER: ComposeContainer by lazy {
            ComposeContainer(resolveComposeFile())
                .withBuild(true)
                .withExposedService("frontend", 80, Wait.forHttp("/").withStartupTimeout(Duration.ofMinutes(2)))
                .withExposedService(
                    "app",
                    8080,
                    Wait.forHttp("/actuator/health")
                        .withStartupTimeout(Duration.ofMinutes(3))
                )
                .withExposedService("postgres", 5432, Wait.forListeningPort())
                .withExposedService("mongodb", 27017, Wait.forListeningPort())
                .withExposedService("redis", 6379, Wait.forListeningPort())
                .withExposedService(
                    "rabbitmq",
                    15672,
                    Wait.forHttp("/api/overview")
                        .forStatusCodeMatching { it == 200 || it == 401 }
                        .withStartupTimeout(Duration.ofMinutes(2))
                )
                .withExposedService(
                    "mailpit", 8025, Wait.forHttp("/api/v1/info")
                        .withStartupTimeout(Duration.ofMinutes(2))
                )
        }
    }
}