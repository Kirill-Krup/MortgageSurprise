package com.surprise.mortgagesurprise.autotests.datas.scenarios

import com.surprise.mortgagesurprise.autotests.datas.steps.TestCaseStep

class BaseTestCaseScenario(
    private val steps: List<TestCaseStep>
) : TestCaseScenario {

    override fun runScenario() {
        for (step in steps) {
            step.perform()
        }
    }
}

interface TestCaseScenarioBuilder {
    fun addStep(step: TestCaseStep): TestCaseScenarioBuilder
    fun addSteps(steps: List<TestCaseStep>): TestCaseScenarioBuilder
    fun build(): TestCaseScenario
}

class BaseTestCaseScenarioBuilder : TestCaseScenarioBuilder {
    private val steps = mutableListOf<TestCaseStep>()

    override fun addStep(step: TestCaseStep): TestCaseScenarioBuilder {
        this.steps.add(step)
        return this
    }

    override fun addSteps(steps: List<TestCaseStep>): TestCaseScenarioBuilder {
        this.steps.addAll(steps)
        return this
    }

    override fun build(): TestCaseScenario {
        return BaseTestCaseScenario(ArrayList(steps))
    }
}