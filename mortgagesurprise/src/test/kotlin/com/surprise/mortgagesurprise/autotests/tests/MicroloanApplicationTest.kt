package com.surprise.mortgagesurprise.autotests.tests

import com.surprise.mortgagesurprise.autotests.datas.scenarios.BaseTestCaseScenarioBuilder
import com.surprise.mortgagesurprise.autotests.datas.steps.AuthStep
import com.surprise.mortgagesurprise.autotests.datas.steps.TakeMicroloanStep
import com.surprise.mortgagesurprise.autotests.datas.steps.VerifyMicroloanApplicationStep
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class MicroloanApplicationTest : BaseUiTest() {

    @Test
    @DisplayName("")
    fun testScenario() {
        BaseTestCaseScenarioBuilder().addStep(AuthStep())
            .addStep(TakeMicroloanStep())
            .addStep(VerifyMicroloanApplicationStep())
            .build()
            .runScenario()
    }
}