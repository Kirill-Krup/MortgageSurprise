package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanPersonalDataPage {
    val nameInput: By = By.cssSelector("input[placeholder='ИВАНОВ ИВАН ИВАНОВИЧ']")
    val ageInput: By = By.cssSelector("input[placeholder='28']")
    val countryInput: By = By.cssSelector("input[placeholder='Россия']")
    val cityInput: By = By.cssSelector("input[placeholder='Москва']")
    val passportInput: By = By.cssSelector("input[placeholder='4515 123456']")
    val nextButton: By = byText("Далее")

    @Step("Ввод email при регистрации: {email}")
    fun fillName(name: String): MicroloanPersonalDataPage {
        `$`(nameInput).value = name
        return this
    }

    @Step("Ввод пароля при регистрации")
    fun fillAge(age: Int): MicroloanPersonalDataPage {
        `$`(ageInput).value = age.toString()
        return this
    }

    @Step("Повторный ввод пароля")
    fun fillCountry(country: String): MicroloanPersonalDataPage {
        `$`(countryInput).value = country
        return this
    }

    @Step("Повторный ввод пароля")
    fun fillCity(city: String): MicroloanPersonalDataPage {
        `$`(cityInput).value = city
        return this
    }

    @Step("Повторный ввод пароля")
    fun fillPassportNumber(passportNumber: String): MicroloanPersonalDataPage {
        `$`(passportInput).value = passportNumber
        return this
    }

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun clickNext(): MicroloanPassportDataPage {
        `$`(nextButton).click()
        return MicroloanPassportDataPage()
    }

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun fillForm(
        name: String, age: Int, country: String,
        city: String, passportNumber: String
    ): MicroloanPassportDataPage =
        fillName(name).fillAge(age)
            .fillCountry(country)
            .fillCity(city)
            .fillPassportNumber(passportNumber)
            .clickNext()
}