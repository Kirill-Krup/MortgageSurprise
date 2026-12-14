package com.surprise.mortgagesurprise.autotests.tests

import com.codeborne.selenide.Configuration.*
import com.codeborne.selenide.Selenide.closeWebDriver
import com.codeborne.selenide.logevents.SelenideLogger.addListener
import io.qameta.allure.Step
import io.qameta.allure.selenide.AllureSelenide
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach

abstract class BaseUiTest : BaseE2ETest() {

    companion object Constants {
        const val USERNAME: String = "testuser"
        const val PASSWORD: String = "testuser"
    }

    @BeforeEach
    fun init() {
        baseUrl = "http://localhost:3000"
        browser = "chrome"
        browserSize = "1920x1080"
        screenshots = true
        savePageSource = false
        pageLoadTimeout = 15000

        addListener(
            "AllureSelenide", AllureSelenide()
                .screenshots(true)
                .savePageSource(true)
        )
    }

    @AfterEach
    @Step("Close browser")
    fun closeBrowser() {
        closeWebDriver()
    }
}