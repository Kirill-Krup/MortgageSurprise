package com.surprise.mortgagesurprise.autotests.datas.steps

import com.surprise.mortgagesurprise.autotests.pages.MicroloanPage
import io.qameta.allure.Step

class VerifyMicroloanApplicationStep : BaseTestCaseStep() {

    private val microloanPage = MicroloanPage()

    @Step("Проверка возврата на страницу микрозаймов после отправки заявки")
    override fun perform(): TestCaseStep {
        microloanPage.shouldBeVisible()
        return this
    }
}
