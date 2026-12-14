package com.surprise.mortgagesurprise.autotests.tests

import com.surprise.mortgagesurprise.autotests.datas.scenarios.BaseTestCaseScenarioBuilder
import com.surprise.mortgagesurprise.autotests.datas.steps.AuthStep
import com.surprise.mortgagesurprise.autotests.datas.steps.TakeMicroloanStep
import com.surprise.mortgagesurprise.autotests.datas.steps.VerifyMicroloanApplicationStep
import com.surprise.mortgagesurprise.qa.util.BaseUiTest
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@Epic("Microloan")
@Feature("Microloan Application E2E")
class MicroloanApplicationTest : BaseUiTest() {

    @Test
    @DisplayName("UI: Register or login user and submit microloan application")
    fun shouldSubmitMicroloanApplication() {
        BaseTestCaseScenarioBuilder()
            .addStep(AuthStep())
            .addStep(TakeMicroloanStep())
            .addStep(VerifyMicroloanApplicationStep())
            .build()
            .runScenario()
    }
}
