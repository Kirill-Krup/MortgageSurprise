package com.surprise.mortgagesurprise.qa.tests

import com.surprise.mortgagesurprise.qa.pages.MortgageCalculatorPage
import com.surprise.mortgagesurprise.qa.util.BaseUiTest
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@Epic("Mortgage Calculator")
@Feature("UI Validation and Controls")
class CalculatorValidationUiTest : BaseUiTest() {

    private val calculatorPage = MortgageCalculatorPage()

    @Test
    @DisplayName("UI: Check all calculator form controls are visible")
    fun shouldDisplayCalculatorFormControls() {
        calculatorPage
            .openPage()
            .shouldHaveFormControlsVisible()
    }

    @Test
    @DisplayName("UI: Show error when down payment is greater than or equal to property price")
    fun shouldShowErrorWhenDownPaymentExceedsPropertyPrice() {
        calculatorPage
            .openPage()
            .enterPropertyPrice("5000000")
            .enterDownPayment("6000000")
            .enterTermYears("20")
            .enterAnnualRate("15")
            .clickCalculate()
            .shouldSeeError()
    }

    @Test
    @DisplayName("UI: Show error when loan term is zero")
    fun shouldShowErrorWhenLoanTermIsZero() {
        calculatorPage
            .openPage()
            .enterPropertyPrice("5000000")
            .enterDownPayment("1000000")
            .enterTermYears("0")
            .enterAnnualRate("15")
            .clickCalculate()
            .shouldSeeError()
    }
}
