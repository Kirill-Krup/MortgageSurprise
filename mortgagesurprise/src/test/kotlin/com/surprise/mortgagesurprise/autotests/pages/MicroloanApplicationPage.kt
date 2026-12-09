package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanApplicationPage {
    val loginButton: By = byText("Подтвердить и отправить заявку")

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun clickNext(): MicroloanPage {
        `$`(loginButton).click()
        return MicroloanPage()
    }

    @Step("Нажатие кнопки 'Зарегистрироваться'")
    fun apply(): MicroloanPage =
        clickNext()
}