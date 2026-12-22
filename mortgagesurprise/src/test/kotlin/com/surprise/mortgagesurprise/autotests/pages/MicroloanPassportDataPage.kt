package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanPassportDataPage {
    private val passportDateInput: By = By.cssSelector("input[type='date']")
    private val codeInput: By = By.cssSelector("input[placeholder='770-001']")
    private val organizationInput: By = By.cssSelector("input[placeholder='ГУ МВД России по г. Москве']")
    private val nextButton: By = byText("Далее")

    @Step("Ввод даты выдачи паспорта: {passportDate}")
    fun fillPassportDate(passportDate: String): MicroloanPassportDataPage {
        `$`(passportDateInput).shouldBe(visible).value = passportDate
        return this
    }

    @Step("Ввод кода подразделения: {code}")
    fun fillCode(code: String): MicroloanPassportDataPage {
        `$`(codeInput).shouldBe(visible).value = code
        return this
    }

    @Step("Ввод органа, выдавшего паспорт: {organization}")
    fun fillOrganization(organization: String): MicroloanPassportDataPage {
        `$`(organizationInput).shouldBe(visible).value = organization
        return this
    }

    @Step("Переход к подтверждению заявки")
    fun clickNext(): MicroloanApplicationPage {
        `$`(nextButton).shouldBe(visible).click()
        return MicroloanApplicationPage()
    }

    @Step("Заполнение паспортных данных заявителя")
    fun fillForm(
        passportDate: String,
        code: String,
        organization: String
    ): MicroloanApplicationPage =
        fillPassportDate(passportDate)
            .fillCode(code)
            .fillOrganization(organization)
            .clickNext()
}
