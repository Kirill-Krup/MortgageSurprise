package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class UserMainPage {
    private val microloanButton: By = byText("Микрозаймы (7–30 дней)")

    @Step("Переход в раздел 'Микрозаймы'")
    fun openMicroloanSection(): MicroloanPage {
        `$`(microloanButton).click()
        return MicroloanPage()
    }
}
