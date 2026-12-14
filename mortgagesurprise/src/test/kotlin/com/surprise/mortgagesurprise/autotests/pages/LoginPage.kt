package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.Selenide.open
import io.qameta.allure.Step
import org.openqa.selenium.By

class LoginPage {
    private val emailInput: By = By.id("auth-email")
    private val passwordInput: By = By.id("auth-password")
    private val loginButton: By = byText("Войти")

    @Step("Ввод email при входе: {login}")
    fun fillUsername(login: String): LoginPage {
        `$`(emailInput).value = login
        return this
    }

    @Step("Ввод пароля при входе")
    fun fillPassword(password: String): LoginPage {
        `$`(passwordInput).value = password
        return this
    }

    @Step("Нажатие кнопки 'Войти'")
    fun clickLogin() {
        `$`(loginButton).click()
    }

    @Step("Авторизация пользователя {login}")
    fun loginToUserAccount(login: String, password: String): UserMainPage {
        open("/")
        fillUsername(login)
            .fillPassword(password)
            .clickLogin()
        return UserMainPage()
    }
}
