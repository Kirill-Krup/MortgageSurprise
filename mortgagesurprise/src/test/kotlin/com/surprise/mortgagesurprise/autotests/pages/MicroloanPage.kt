package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanPage {
    val microloanButton: By = byText("Оформить микрозайм")

    @Step("Click_Login")
    fun clickLogin(): MicroloanPersonalDataPage {
        `$`(microloanButton).click()
        return MicroloanPersonalDataPage()
    }
}