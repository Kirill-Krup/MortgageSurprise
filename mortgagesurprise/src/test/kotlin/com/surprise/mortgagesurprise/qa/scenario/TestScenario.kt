package com.surprise.mortgagesurprise.qa.scenario

fun interface TestStep {
    fun perform()
}

fun interface TestScenario {
    fun run()
}

class DefaultTestScenario(
    private val steps: List<TestStep>
) : TestScenario {

    override fun run() {
        steps.forEach { it.perform() }
    }
}

class ScenarioBuilder {
    private val steps = mutableListOf<TestStep>()

    fun step(step: TestStep): ScenarioBuilder {
        steps.add(step)
        return this
    }

    fun steps(vararg stepsToAdd: TestStep): ScenarioBuilder {
        steps.addAll(stepsToAdd)
        return this
    }

    fun build(): TestScenario = DefaultTestScenario(steps.toList())
}

fun scenario(block: ScenarioBuilder.() -> Unit): TestScenario =
    ScenarioBuilder().apply(block).build()
