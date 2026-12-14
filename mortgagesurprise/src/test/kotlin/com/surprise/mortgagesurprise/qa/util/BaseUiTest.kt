package com.surprise.mortgagesurprise.qa.util

import com.codeborne.selenide.Configuration
import com.codeborne.selenide.Selenide.closeWebDriver
import com.codeborne.selenide.logevents.SelenideLogger
import com.surprise.mortgagesurprise.qa.config.TestConfig
import io.qameta.allure.selenide.AllureSelenide
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.testcontainers.containers.ComposeContainer
import org.testcontainers.containers.wait.strategy.Wait
import java.io.File
import java.net.http.HttpClient
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean

@Tag("ui")
abstract class BaseUiTest {

    @BeforeEach
    fun cleanAllState() {
        if (composeStarted.get()) {
            StateCleanerUtil.clean(httpClient, COMPOSE_CONTAINER)
        }
    }

    @AfterEach
    fun closeBrowser() {
        closeWebDriver()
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
                .withExposedService("app", 8080, Wait.forHttp("/actuator/health").withStartupTimeout(Duration.ofMinutes(3)))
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
                .withExposedService("mailpit", 8025, Wait.forHttp("/api/v1/info").withStartupTimeout(Duration.ofMinutes(2)))
        }

        @BeforeAll
        @JvmStatic
        @Synchronized
        fun setUpUiEnvironment() {
            if (System.getProperty("ui.base.url").isNullOrBlank()) {
                if (!composeStarted.get()) {
                    COMPOSE_CONTAINER.start()
                    composeStarted.set(true)
                }
                val frontendHost = COMPOSE_CONTAINER.getServiceHost("frontend", 80)
                val frontendPort = COMPOSE_CONTAINER.getServicePort("frontend", 80)
                System.setProperty("ui.base.url", "http://$frontendHost:$frontendPort")
            }

            Configuration.baseUrl = TestConfig.uiBaseUrl
            Configuration.browser = System.getProperty("selenide.browser", "chrome")
            Configuration.browserSize = System.getProperty("selenide.browserSize", "1920x1080")
            Configuration.headless = System.getProperty("selenide.headless", "true").toBoolean()
            Configuration.timeout = TestConfig.TIMEOUT_SECONDS * 1000
            Configuration.pageLoadTimeout = 15_000
            Configuration.screenshots = true

            if (!SelenideLogger.hasListener("AllureSelenide")) {
                SelenideLogger.addListener(
                    "AllureSelenide",
                    AllureSelenide().screenshots(true).savePageSource(true)
                )
            }
        }
    }
}
