package com.surprise.mortgagesurprise.autotests.datas.steps

interface TestCaseStep {
    fun perform(): TestCaseStep
    fun next(): TestCaseStep?
    fun setNext(step: TestCaseStep): TestCaseStep
}