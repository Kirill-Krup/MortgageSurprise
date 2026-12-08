package com.surprise.mortgagesurprise.autotests.tests

import com.surprise.mortgagesurprise.autotests.datas.scenarios.BaseTestCaseScenario
import com.surprise.mortgagesurprise.autotests.datas.steps.AuthStep
import com.surprise.mortgagesurprise.autotests.datas.steps.TakeMicroloanStep
import com.surprise.mortgagesurprise.autotests.datas.steps.VerifyMicroloanApplicationStep
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class MicroloanApplicationTest : BaseUiTest() {
    private val baseTestCaseScenario: BaseTestCaseScenario = BaseTestCaseScenario()

    @Test
    @DisplayName("")
    fun testScenario() {
        baseTestCaseScenario.createScenario(
            listOf(
                AuthStep(), TakeMicroloanStep(),
                VerifyMicroloanApplicationStep()
            )
        ).runScenario()
    }

}