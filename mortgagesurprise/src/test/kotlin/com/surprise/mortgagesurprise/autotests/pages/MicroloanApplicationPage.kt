package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanApplicationPage {
    private val submitButton: By = byText("Подтвердить и отправить заявку")

    @Step("Подтверждение и отправка заявки на микрозайм")
    fun apply(): MicroloanPage {
        `$`(submitButton).shouldBe(visible).click()
        return MicroloanPage()
    }
}
