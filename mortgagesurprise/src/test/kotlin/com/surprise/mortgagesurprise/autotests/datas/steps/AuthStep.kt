package com.surprise.mortgagesurprise.autotests.datas.steps

import com.surprise.mortgagesurprise.autotests.pages.LoginPage
import com.surprise.mortgagesurprise.autotests.pages.RegisterPage
import com.surprise.mortgagesurprise.autotests.pages.UserMainPage
import io.qameta.allure.Step

class AuthStep : BaseTestCaseStep() {
    private val registerPage = RegisterPage()
    private val loginPage = LoginPage()

    @Step("Умная авторизация: Регистрация или Логин для {email}")
    fun registerOrLogin(email: String, password: String): UserMainPage {
        registerPage.registerNewAccount(email, password)
        if (registerPage.isUserAlreadyExistsErrorVisible()) {
            return loginPage.loginToUserAccount(email, password)
        }
        return UserMainPage()
    }

    override fun perform(): TestCaseStep {
        registerOrLogin("test@example.com", "password123")
        return this
    }
}
