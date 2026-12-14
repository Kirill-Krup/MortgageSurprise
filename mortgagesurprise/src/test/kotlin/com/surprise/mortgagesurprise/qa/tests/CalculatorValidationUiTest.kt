package com.surprise.mortgagesurprise.qa.tests

import com.surprise.mortgagesurprise.qa.scenario.scenario
import com.surprise.mortgagesurprise.qa.steps.CalculateMortgageStep
import com.surprise.mortgagesurprise.qa.steps.FillMortgageParametersStep
import com.surprise.mortgagesurprise.qa.steps.OpenMortgageCalculatorStep
import com.surprise.mortgagesurprise.qa.util.BaseUiTest
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@Epic("Mortgage Calculator")
@Feature("UI Validation and Controls")
class CalculatorValidationUiTest : BaseUiTest() {

    @Test
    @DisplayName("UI: Check all calculator form controls are visible")
    fun shouldDisplayCalculatorFormControls() {
        scenario {
            step(OpenMortgageCalculatorStep())
        }.run()
    }

    @Test
    @DisplayName("UI: Show error when down payment exceeds property price")
    fun shouldShowErrorWhenDownPaymentExceedsPropertyPrice() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "5000000",
                    downPayment = "6000000",
                    termYears = "20",
                    annualRate = "15"
                )
            )
            step(CalculateMortgageStep(expectError = true))
        }.run()
    }

    @Test
    @DisplayName("UI: Show error when down payment equals property price")
    fun shouldShowErrorWhenDownPaymentEqualsPropertyPrice() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "5000000",
                    downPayment = "5000000",
                    termYears = "20",
                    annualRate = "15"
                )
            )
            step(CalculateMortgageStep(expectError = true))
        }.run()
    }

    @Test
    @DisplayName("UI: Show error when loan term is zero")
    fun shouldShowErrorWhenLoanTermIsZero() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "5000000",
                    downPayment = "1000000",
                    termYears = "0",
                    annualRate = "15"
                )
            )
            step(CalculateMortgageStep(expectError = true))
        }.run()
    }
}
