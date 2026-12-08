package com.surprise.mortgagesurprise.autotests.datas.scenarios

import com.surprise.mortgagesurprise.autotests.datas.steps.TestCaseStep

interface TestCaseScenario {
    fun createScenario(testCaseSteps: List<TestCaseStep>): TestCaseScenario
    fun runScenario()
}