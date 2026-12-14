package com.surprise.mortgagesurprise.qa.tests

import com.surprise.mortgagesurprise.qa.config.QaTestData
import com.surprise.mortgagesurprise.qa.scenario.scenario
import com.surprise.mortgagesurprise.qa.steps.CalculateMortgageStep
import com.surprise.mortgagesurprise.qa.steps.FillMortgageParametersStep
import com.surprise.mortgagesurprise.qa.steps.OpenMortgageCalculatorStep
import com.surprise.mortgagesurprise.qa.steps.SwitchPaymentTypeAndVerifyRecalculationStep
import com.surprise.mortgagesurprise.qa.steps.UpdateRateAndVerifyRecalculationStep
import com.surprise.mortgagesurprise.qa.steps.VerifyCalculateButtonCurrencyStep
import com.surprise.mortgagesurprise.qa.steps.VerifyMortgageResultStep
import com.surprise.mortgagesurprise.qa.util.BaseUiTest
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@Epic("Mortgage Calculator")
@Feature("UI Calculation")
class MortgageCalculatorUiTest : BaseUiTest() {

    @Test
    @DisplayName("UI: Calculate annuity mortgage with full parameters")
    fun shouldCalculateAnnuityMortgageOnUi() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "8000000",
                    downPayment = "1600000",
                    termYears = "20",
                    annualRate = "16.5",
                    paymentType = QaTestData.PAYMENT_TYPE_ANNUITY
                )
            )
            step(CalculateMortgageStep())
            step(
                VerifyMortgageResultStep(
                    expectedCurrency = QaTestData.CURRENCY_RUB,
                    expectedPaymentType = QaTestData.PAYMENT_TYPE_ANNUITY
                )
            )
        }.run()
    }

    @Test
    @DisplayName("UI: Calculate differentiated mortgage and show payment range")
    fun shouldCalculateDifferentiatedMortgageOnUi() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "9000000",
                    downPayment = "2000000",
                    termYears = "15",
                    annualRate = "18",
                    paymentType = QaTestData.PAYMENT_TYPE_DIFFERENTIATED
                )
            )
            step(CalculateMortgageStep())
            step(
                VerifyMortgageResultStep(
                    expectedCurrency = QaTestData.CURRENCY_RUB,
                    expectedPaymentType = QaTestData.PAYMENT_TYPE_DIFFERENTIATED
                )
            )
        }.run()
    }

    @Test
    @DisplayName("UI: Switch currency to USD and calculate mortgage")
    fun shouldSwitchCurrencyAndCalculateOnUi() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "250000",
                    downPayment = "50000",
                    termYears = "20",
                    annualRate = "7.5",
                    currency = QaTestData.CURRENCY_USD
                )
            )
            step(VerifyCalculateButtonCurrencyStep(QaTestData.USD_SYMBOL))
            step(CalculateMortgageStep())
            step(VerifyMortgageResultStep(expectedCurrency = QaTestData.CURRENCY_USD))
        }.run()
    }

    @Test
    @DisplayName("UI: Calculate mortgage using down payment percentage")
    fun shouldCalculateMortgageUsingDownPaymentPercent() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "10000000",
                    downPaymentPercent = "30",
                    termYears = "25",
                    annualRate = "15"
                )
            )
            step(CalculateMortgageStep())
            step(VerifyMortgageResultStep(expectedPaymentType = QaTestData.PAYMENT_TYPE_ANNUITY))
        }.run()
    }

    @Test
    @DisplayName("UI: Recalculate payment when switching between annuity and differentiated payment types")
    fun shouldRecalculatePaymentWhenSwitchingPaymentTypes() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "10000000",
                    downPaymentPercent = "30",
                    termYears = "25",
                    annualRate = "15",
                    paymentType = QaTestData.PAYMENT_TYPE_ANNUITY
                )
            )
            step(CalculateMortgageStep())
            step(VerifyMortgageResultStep(expectedPaymentType = QaTestData.PAYMENT_TYPE_ANNUITY))
            step(SwitchPaymentTypeAndVerifyRecalculationStep(QaTestData.PAYMENT_TYPE_DIFFERENTIATED))
            step(SwitchPaymentTypeAndVerifyRecalculationStep(QaTestData.PAYMENT_TYPE_ANNUITY))
        }.run()
    }

    @Test
    @DisplayName("UI: Recalculate monthly payment when interest rate changes")
    fun shouldRecalculateWhenInterestRateChanges() {
        scenario {
            step(OpenMortgageCalculatorStep())
            step(
                FillMortgageParametersStep(
                    propertyPrice = "6000000",
                    downPayment = "1200000",
                    termYears = "20",
                    annualRate = "12",
                    paymentType = QaTestData.PAYMENT_TYPE_ANNUITY
                )
            )
            step(CalculateMortgageStep())
            step(UpdateRateAndVerifyRecalculationStep("18"))
        }.run()
    }
}
