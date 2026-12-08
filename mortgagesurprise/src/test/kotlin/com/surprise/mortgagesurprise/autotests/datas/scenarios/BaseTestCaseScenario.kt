package com.surprise.mortgagesurprise.autotests.datas.scenarios

import com.surprise.mortgagesurprise.autotests.datas.steps.TestCaseStep

class BaseTestCaseScenario : TestCaseScenario {
    private var firstStep: TestCaseStep? = null

    override fun createScenario(testCaseSteps: List<TestCaseStep>): TestCaseScenario {
        if (testCaseSteps.isEmpty()) return this
        for (i in 0 until testCaseSteps.lastIndex) {
            testCaseSteps[i].setNext(testCaseSteps[i + 1])
        }
        this.firstStep = testCaseSteps.first()
        return this
    }

    override fun runScenario() {
        var currentStep = firstStep
        while (currentStep != null) {
            currentStep.perform()
            currentStep = currentStep.next()
        }
    }
}