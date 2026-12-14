package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanPassportDataPage {
    val passportDateInput: By = By.cssSelector("input[type='date']")
    val codeInput: By = By.cssSelector("input[placeholder='770-001']")
    val organizationInput: By = By.cssSelector("input[placeholder='ГУ МВД России по г. Москве']")
    val nextButton: By = byText("Далее")

    @Step("Ввод email при регистрации: {email}")
    fun fillPassportDate(passportDate: String): MicroloanPassportDataPage {
        `$`(passportDateInput).value = passportDate
        return this
    }

    @Step("Ввод пароля при регистрации")
    fun fillCode(code: Int): MicroloanPassportDataPage {
        `$`(codeInput).value = code.toString()
        return this
    }

    @Step("Повторный ввод пароля")
    fun fillOrganization(organization: String): MicroloanPassportDataPage {
        `$`(organizationInput).value = organization
        return this
    }

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun clickNext(): MicroloanApplicationPage {
        `$`(nextButton).click()
        return MicroloanApplicationPage()
    }

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun fillForm(
        passportDate: String, code: Int, organization: String
    ): MicroloanApplicationPage =
        fillPassportDate(passportDate).fillCode(code)
            .fillOrganization(organization)
            .clickNext()
}