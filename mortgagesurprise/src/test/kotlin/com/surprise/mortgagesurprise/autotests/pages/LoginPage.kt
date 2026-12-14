package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Configuration.baseUrl
import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.Selenide.open
import io.qameta.allure.Step
import org.openqa.selenium.By

class LoginPage {
    val emailInput: By = By.id("auth-email")
    val passwordInput: By = By.id("auth-password")
    val loginButton: By = byText("Войти")

    @Step("Fill_Username")
    fun fillUsername(login: String): LoginPage {
        `$`(emailInput).value = login
        return this
    }

    @Step("Fill_Password")
    fun fillPassword(password: String): LoginPage {
        `$`(passwordInput).value = password
        return this
    }

    @Step("Click_Login")
    fun clickLogin() {
        `$`(loginButton).click()
    }

    @Step("Login")
    fun loginToUserAccount(login: String, password: String): UserMainPage {
        open(baseUrl)
        fillUsername(login)
            .fillPassword(password)
            .clickLogin()
        return UserMainPage()
    }
}