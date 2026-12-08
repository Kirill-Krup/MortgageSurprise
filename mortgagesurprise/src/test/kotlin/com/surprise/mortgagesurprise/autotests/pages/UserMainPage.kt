package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class UserMainPage {
    val microloanButton: By = byText("Микрозаймы (7–30 дней)")

    @Step("Click_Login")
    fun clickLogin(): MicroloanPage {
        `$`(microloanButton).click()
        return MicroloanPage()
    }
}