package com.surprise.mortgagesurprise.qa.pages

import com.codeborne.selenide.Condition.enabled
import com.codeborne.selenide.Condition.exactText
import com.codeborne.selenide.Condition.matchText
import com.codeborne.selenide.Condition.text
import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.Selenide.open
import com.codeborne.selenide.SelenideElement
import com.surprise.mortgagesurprise.qa.config.TestConfig
import io.qameta.allure.Step
import org.openqa.selenium.Keys

class MortgageCalculatorPage {

    private val propertyPriceInput = `$`("[data-testid='property-price-input']")
    private val downPaymentInput = `$`("[data-testid='down-payment-input']")
    private val downPaymentPercentInput = `$`("[data-testid='down-payment-percent-input']")
    private val termYearsInput = `$`("[data-testid='term-years-input']")
    private val annualRateInput = `$`("[data-testid='annual-rate-input']")
    private val annuityButton = `$`("[data-testid='payment-type-annuity']")
    private val differentiatedButton = `$`("[data-testid='payment-type-differentiated']")
    private val calculateButton = `$`("[data-testid='calculate-button']")
    private val calculationResult = `$`("[data-testid='calculation-result']")
    private val resultCurrencyBadge = `$`("[data-testid='result-currency-badge']")
    private val monthlyPaymentValue = `$`("[data-testid='monthly-payment-value']")
    private val calculationError = `$`("[data-testid='calculation-error']")

    @Step("Open mortgage calculator page")
    fun openPage(): MortgageCalculatorPage {
        open(TestConfig.uiBaseUrl)
        return this
    }

    @Step("Select currency: {currencyCode}")
    fun selectCurrency(currencyCode: String): MortgageCalculatorPage {
        `$`("[data-testid='currency-btn-$currencyCode']").shouldBe(visible).click()
        return this
    }

    @Step("Enter property price: {amount}")
    fun enterPropertyPrice(amount: String): MortgageCalculatorPage {
        setInputValue(propertyPriceInput, amount)
        return this
    }

    @Step("Enter down payment: {amount}")
    fun enterDownPayment(amount: String): MortgageCalculatorPage {
        setInputValue(downPaymentInput, amount)
        return this
    }

    @Step("Enter down payment percent: {percent}")
    fun enterDownPaymentPercent(percent: String): MortgageCalculatorPage {
        setInputValue(downPaymentPercentInput, percent)
        return this
    }

    @Step("Enter loan term in years: {years}")
    fun enterTermYears(years: String): MortgageCalculatorPage {
        setInputValue(termYearsInput, years)
        return this
    }

    @Step("Enter annual interest rate: {rate}")
    fun enterAnnualRate(rate: String): MortgageCalculatorPage {
        setInputValue(annualRateInput, rate)
        return this
    }

    @Step("Select annuity payment type")
    fun selectAnnuityPayment(): MortgageCalculatorPage {
        annuityButton.shouldBe(visible).click()
        return this
    }

    @Step("Select differentiated payment type")
    fun selectDifferentiatedPayment(): MortgageCalculatorPage {
        differentiatedButton.shouldBe(visible).click()
        return this
    }

    @Step("Click calculate button")
    fun clickCalculate(): MortgageCalculatorPage {
        calculateButton.shouldBe(visible, enabled).click()
        return this
    }

    fun getMonthlyPaymentText(): String =
        monthlyPaymentValue.shouldBe(visible).text

    @Step("Verify monthly payment updated from {previousPayment}")
    fun shouldSeeMonthlyPaymentChangedFrom(previousPayment: String): MortgageCalculatorPage {
        calculationResult.shouldBe(visible)
        monthlyPaymentValue.shouldBe(visible).shouldNotHave(exactText(previousPayment))
        return this
    }

    @Step("Verify calculation result is displayed")
    fun shouldSeeResult(): MortgageCalculatorPage {
        calculationResult.shouldBe(visible)
        monthlyPaymentValue.shouldBe(visible).shouldHave(matchText(".*\\d+.*"))
        return this
    }

    @Step("Verify result currency badge is {currencyCode}")
    fun shouldSeeResultCurrency(currencyCode: String): MortgageCalculatorPage {
        resultCurrencyBadge.shouldBe(visible).shouldHave(exactText(currencyCode))
        return this
    }

    @Step("Verify annuity single monthly payment is displayed")
    fun shouldSeeSingleMonthlyPayment(): MortgageCalculatorPage {
        monthlyPaymentValue.shouldBe(visible).shouldNotHave(text("..."))
        return this
    }

    @Step("Verify differentiated monthly payment range is displayed")
    fun shouldSeeDifferentiatedPaymentRange(): MortgageCalculatorPage {
        monthlyPaymentValue.shouldBe(visible).shouldHave(text("..."))
        return this
    }

    @Step("Verify calculate button shows currency symbol {symbol}")
    fun shouldSeeCalculateButtonCurrency(symbol: String): MortgageCalculatorPage {
        calculateButton.shouldBe(visible).shouldHave(text(symbol))
        return this
    }

    @Step("Verify calculation error is displayed")
    fun shouldSeeError(): MortgageCalculatorPage {
        calculationError.shouldBe(visible)
        return this
    }

    @Step("Verify calculation result is not displayed")
    fun shouldNotSeeResult(): MortgageCalculatorPage {
        calculationResult.shouldNotBe(visible)
        return this
    }

    @Step("Verify calculate button is visible")
    fun shouldHaveCalculateButtonVisible(): MortgageCalculatorPage {
        calculateButton.shouldBe(visible)
        return this
    }

    @Step("Verify all calculator form controls are visible")
    fun shouldHaveFormControlsVisible(): MortgageCalculatorPage {
        propertyPriceInput.shouldBe(visible)
        downPaymentInput.shouldBe(visible)
        downPaymentPercentInput.shouldBe(visible)
        termYearsInput.shouldBe(visible)
        annualRateInput.shouldBe(visible)
        annuityButton.shouldBe(visible)
        differentiatedButton.shouldBe(visible)
        calculateButton.shouldBe(visible)
        return this
    }

    private fun setInputValue(element: SelenideElement, value: String) {
        element.shouldBe(visible)
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), value)
    }
}
