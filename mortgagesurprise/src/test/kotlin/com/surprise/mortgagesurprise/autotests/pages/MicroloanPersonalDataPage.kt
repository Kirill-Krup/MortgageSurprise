package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanPersonalDataPage {
    private val nameInput: By = By.cssSelector("input[placeholder='ИВАНОВ ИВАН ИВАНОВИЧ']")
    private val ageInput: By = By.cssSelector("input[placeholder='28']")
    private val countryInput: By = By.cssSelector("input[placeholder='Россия']")
    private val cityInput: By = By.cssSelector("input[placeholder='Москва']")
    private val passportInput: By = By.cssSelector("input[placeholder='4515 123456']")
    private val nextButton: By = byText("Далее")

    @Step("Ввод ФИО: {name}")
    fun fillName(name: String): MicroloanPersonalDataPage {
        `$`(nameInput).shouldBe(visible).value = name
        return this
    }

    @Step("Ввод возраста: {age}")
    fun fillAge(age: Int): MicroloanPersonalDataPage {
        `$`(ageInput).shouldBe(visible).value = age.toString()
        return this
    }

    @Step("Ввод страны: {country}")
    fun fillCountry(country: String): MicroloanPersonalDataPage {
        `$`(countryInput).shouldBe(visible).value = country
        return this
    }

    @Step("Ввод города: {city}")
    fun fillCity(city: String): MicroloanPersonalDataPage {
        `$`(cityInput).shouldBe(visible).value = city
        return this
    }

    @Step("Ввод серии и номера паспорта")
    fun fillPassportNumber(passportNumber: String): MicroloanPersonalDataPage {
        `$`(passportInput).shouldBe(visible).value = passportNumber
        return this
    }

    @Step("Переход к паспортным данным")
    fun clickNext(): MicroloanPassportDataPage {
        `$`(nextButton).shouldBe(visible).click()
        return MicroloanPassportDataPage()
    }

    @Step("Заполнение персональных данных заявителя")
    fun fillForm(
        name: String,
        age: Int,
        country: String,
        city: String,
        passportNumber: String
    ): MicroloanPassportDataPage =
        fillName(name)
            .fillAge(age)
            .fillCountry(country)
            .fillCity(city)
            .fillPassportNumber(passportNumber)
            .clickNext()
}
