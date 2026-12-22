package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.Selenide.open
import io.qameta.allure.Step
import org.openqa.selenium.By

class RegisterPage {
    private val emailInput: By = By.id("reg-email")
    private val passwordInput: By = By.id("reg-password")
    private val confirmPasswordInput: By = By.id("reg-confirm-password")
    private val registerButton: By = byText("Зарегистрироваться")

    // Локатор для ошибки неуникального пользователя
    private val alreadyExistsError: By = byText("Пользователь с таким email уже зарегистрирован")

    @Step("Ввод email при регистрации: {email}")
    fun fillEmail(email: String): RegisterPage {
        `$`(emailInput).value = email
        return this
    }

    @Step("Ввод пароля при регистрации")
    fun fillPassword(password: String): RegisterPage {
        `$`(passwordInput).value = password
        return this
    }

    @Step("Повторный ввод пароля")
    fun fillConfirmPassword(password: String): RegisterPage {
        `$`(confirmPasswordInput).value = password
        return this
    }

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun clickRegister(): RegisterPage {
        `$`(registerButton).click()
        return this
    }

    @Step("Проверка, появилась ли ошибка 'Пользователь уже зарегистрирован'")
    fun isUserAlreadyExistsErrorVisible(): Boolean {
        // Метод .is(visible) возвращает boolean сразу, не падая по таймауту, если элемента нет
        return `$`(alreadyExistsError).`is`(visible)
    }

    @Step("Регистрация нового аккаунта")
    fun registerNewAccount(email: String, password: String): RegisterPage {
        open("/register") // или ваш относительный путь к регистрации
        fillEmail(email)
            .fillPassword(password)
            .fillConfirmPassword(password)
            .clickRegister()
        return this
    }
}