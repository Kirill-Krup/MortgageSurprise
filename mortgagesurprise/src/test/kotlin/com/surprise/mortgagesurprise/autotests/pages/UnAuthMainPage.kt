package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class UnAuthMainPage {
    private val loginButton: By = byText("Войти")

    @Step("Переход на страницу входа")
    fun clickLogin(): LoginPage {
        `$`(loginButton).click()
        return LoginPage()
    }
}
