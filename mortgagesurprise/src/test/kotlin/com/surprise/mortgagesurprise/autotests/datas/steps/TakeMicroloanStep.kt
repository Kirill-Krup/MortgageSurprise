package com.surprise.mortgagesurprise.autotests.datas.steps

import com.surprise.mortgagesurprise.autotests.pages.MicroloanPage

class TakeMicroloanStep : BaseTestCaseStep() {
    private val microloanPage: MicroloanPage = MicroloanPage()

    fun takeMicroloan() {
        microloanPage.clickLogin()
            .fillForm("", 1, "", "", "")
            .fillForm("", 1, "")
            .apply()
    }

    override fun perform(): TestCaseStep {
        takeMicroloan()
        return this
    }
}