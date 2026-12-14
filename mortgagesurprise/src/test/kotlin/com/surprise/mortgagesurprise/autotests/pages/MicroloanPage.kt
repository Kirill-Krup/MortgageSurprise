package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selectors.byText
import com.codeborne.selenide.Selenide.`$`
import io.qameta.allure.Step
import org.openqa.selenium.By

class MicroloanPage {
    private val microloanButton: By = byText("Оформить микрозайм")

    @Step("Нажатие кнопки 'Оформить микрозайм'")
    fun startMicroloanApplication(): MicroloanPersonalDataPage {
        `$`(microloanButton).shouldBe(visible).click()
        return MicroloanPersonalDataPage()
    }

    @Step("Проверка отображения страницы микрозаймов")
    fun shouldBeVisible(): MicroloanPage {
        `$`(microloanButton).shouldBe(visible)
        return this
    }
}
