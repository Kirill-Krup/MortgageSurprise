package com.surprise.mortgagesurprise.qa.tests

import com.surprise.mortgagesurprise.qa.pages.MortgageCalculatorPage
import com.surprise.mortgagesurprise.qa.util.BaseUiTest
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@Epic("Mortgage Calculator")
@Feature("UI Calculation")
class MortgageCalculatorUiTest : BaseUiTest() {

    private val calculatorPage = MortgageCalculatorPage()

    @Test
    @DisplayName("UI: Calculate annuity mortgage with full parameters")
    fun shouldCalculateAnnuityMortgageOnUi() {
        val initialPayment = calculatorPage
            .openPage()
            .shouldSeeResult()
            .getMonthlyPaymentText()

        calculatorPage
            .enterPropertyPrice("8000000")
            .enterDownPayment("1600000")
            .enterTermYears("20")
            .enterAnnualRate("16.5")
            .selectAnnuityPayment()
            .clickCalculate()
            .shouldSeeResult()
            .shouldSeeMonthlyPaymentChangedFrom(initialPayment)
            .shouldSeeSingleMonthlyPayment()
            .shouldSeeResultCurrency("RUB")
    }

    @Test
    @DisplayName("UI: Calculate differentiated mortgage and show payment range")
    fun shouldCalculateDifferentiatedMortgageOnUi() {
        calculatorPage
            .openPage()
            .enterPropertyPrice("9000000")
            .enterDownPayment("2000000")
            .enterTermYears("15")
            .enterAnnualRate("18")
            .selectDifferentiatedPayment()
            .clickCalculate()
            .shouldSeeResult()
            .shouldSeeDifferentiatedPaymentRange()
            .shouldSeeResultCurrency("RUB")
    }

    @Test
    @DisplayName("UI: Switch currency to USD and calculate mortgage")
    fun shouldSwitchCurrencyAndCalculateOnUi() {
        calculatorPage
            .openPage()
            .selectCurrency("USD")
            .shouldSeeCalculateButtonCurrency("$")
            .enterPropertyPrice("250000")
            .enterDownPayment("50000")
            .enterTermYears("20")
            .enterAnnualRate("7.5")
            .clickCalculate()
            .shouldSeeResult()
            .shouldSeeResultCurrency("USD")
    }

    @Test
    @DisplayName("UI: Calculate mortgage using down payment percentage")
    fun shouldCalculateMortgageUsingDownPaymentPercent() {
        val initialPayment = calculatorPage
            .openPage()
            .shouldSeeResult()
            .getMonthlyPaymentText()

        calculatorPage
            .enterPropertyPrice("10000000")
            .enterDownPaymentPercent("30")
            .enterTermYears("25")
            .enterAnnualRate("15")
            .clickCalculate()
            .shouldSeeResult()
            .shouldSeeMonthlyPaymentChangedFrom(initialPayment)
            .shouldSeeSingleMonthlyPayment()
    }
}
