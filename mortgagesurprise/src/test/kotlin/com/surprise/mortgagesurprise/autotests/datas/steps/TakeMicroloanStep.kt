package com.surprise.mortgagesurprise.autotests.datas.steps

import com.surprise.mortgagesurprise.autotests.pages.MicroloanPage
import io.qameta.allure.Step

class TakeMicroloanStep(
    private val fullName: String = "Иванов Иван Иванович",
    private val age: Int = 29,
    private val country: String = "Россия",
    private val city: String = "Москва",
    private val passportNumber: String = "4515 123456",
    private val passportIssueDate: String = "2020-05-15",
    private val departmentCode: String = "770-001",
    private val issuedBy: String = "ГУ МВД России по г. Москве"
) : BaseTestCaseStep() {

    private val microloanPage = MicroloanPage()

    @Step("Оформление заявки на микрозайм")
    override fun perform(): TestCaseStep {
        microloanPage.startMicroloanApplication()
            .fillForm(fullName, age, country, city, passportNumber)
            .fillForm(passportIssueDate, departmentCode, issuedBy)
            .apply()
        return this
    }
}
