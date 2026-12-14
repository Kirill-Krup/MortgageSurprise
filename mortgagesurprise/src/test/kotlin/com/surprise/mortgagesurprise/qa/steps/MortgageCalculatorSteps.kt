package com.surprise.mortgagesurprise.qa.steps

import com.surprise.mortgagesurprise.qa.config.QaTestData
import com.surprise.mortgagesurprise.qa.pages.MortgageCalculatorPage
import com.surprise.mortgagesurprise.qa.scenario.TestStep
import io.qameta.allure.Step

class OpenMortgageCalculatorStep(
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Open mortgage calculator page and verify form controls")
    override fun perform() {
        page.openPage().shouldHaveFormControlsVisible()
    }
}

class FillMortgageParametersStep(
    private val propertyPrice: String,
    private val downPayment: String? = null,
    private val downPaymentPercent: String? = null,
    private val termYears: String,
    private val annualRate: String,
    private val paymentType: String? = null,
    private val currency: String? = null,
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Fill mortgage calculator parameters")
    override fun perform() {
        currency?.let { page.selectCurrency(it) }
        page.enterPropertyPrice(propertyPrice)
        downPayment?.let { page.enterDownPayment(it) }
        downPaymentPercent?.let { page.enterDownPaymentPercent(it) }
        page.enterTermYears(termYears)
            .enterAnnualRate(annualRate)

        when (paymentType) {
            QaTestData.PAYMENT_TYPE_ANNUITY -> page.selectAnnuityPayment()
            QaTestData.PAYMENT_TYPE_DIFFERENTIATED -> page.selectDifferentiatedPayment()
        }
    }
}

class CalculateMortgageStep(
    private val expectError: Boolean = false,
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Submit mortgage calculation")
    override fun perform() {
        page.clickCalculate()
        if (expectError) {
            page.shouldSeeError()
        } else {
            page.shouldSeeResult()
        }
    }
}

class VerifyMortgageResultStep(
    private val expectedCurrency: String? = null,
    private val expectedPaymentType: String? = null,
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Verify mortgage calculation result")
    override fun perform() {
        page.shouldSeeResult()
        expectedCurrency?.let { page.shouldSeeResultCurrency(it) }
        when (expectedPaymentType) {
            QaTestData.PAYMENT_TYPE_ANNUITY -> page.shouldSeeSingleMonthlyPayment()
            QaTestData.PAYMENT_TYPE_DIFFERENTIATED -> page.shouldSeeDifferentiatedPaymentRange()
        }
    }
}

class VerifyCalculateButtonCurrencyStep(
    private val expectedSymbol: String,
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Verify calculate button currency symbol is {expectedSymbol}")
    override fun perform() {
        page.shouldSeeCalculateButtonCurrency(expectedSymbol)
    }
}

class SwitchPaymentTypeAndVerifyRecalculationStep(
    private val targetPaymentType: String,
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Switch payment type to {targetPaymentType} and verify recalculation")
    override fun perform() {
        val previousPayment = page.getMonthlyPaymentText()

        when (targetPaymentType) {
            QaTestData.PAYMENT_TYPE_ANNUITY -> page.selectAnnuityPayment()
            QaTestData.PAYMENT_TYPE_DIFFERENTIATED -> page.selectDifferentiatedPayment()
            else -> error("Unsupported payment type: $targetPaymentType")
        }

        page.clickCalculate()
            .shouldSeeResult()
            .shouldSeeMonthlyPaymentChangedFrom(previousPayment)

        when (targetPaymentType) {
            QaTestData.PAYMENT_TYPE_ANNUITY -> page.shouldSeeSingleMonthlyPayment()
            QaTestData.PAYMENT_TYPE_DIFFERENTIATED -> page.shouldSeeDifferentiatedPaymentRange()
        }
    }
}

class UpdateRateAndVerifyRecalculationStep(
    private val newAnnualRate: String,
    private val page: MortgageCalculatorPage = MortgageCalculatorPage()
) : TestStep {

    @Step("Update interest rate to {newAnnualRate} and verify payment changes")
    override fun perform() {
        val previousPayment = page.getMonthlyPaymentText()
        page.enterAnnualRate(newAnnualRate)
            .clickCalculate()
            .shouldSeeResult()
            .shouldSeeMonthlyPaymentChangedFrom(previousPayment)
    }
}
