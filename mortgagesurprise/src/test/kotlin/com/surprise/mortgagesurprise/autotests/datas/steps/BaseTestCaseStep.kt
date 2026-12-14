package com.surprise.mortgagesurprise.autotests.datas.steps

abstract class BaseTestCaseStep : TestCaseStep {
    private var nextStep: TestCaseStep? = null

    override fun next(): TestCaseStep? = nextStep

    override fun setNext(step: TestCaseStep): TestCaseStep {
        this.nextStep = step
        return step
    }
}