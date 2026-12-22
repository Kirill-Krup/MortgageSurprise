package com.surprise.mortgagesurprise.qa.tests

import com.surprise.mortgagesurprise.integration.BaseIntegrationTest
import com.surprise.mortgagesurprise.qa.config.QaTestData
import com.surprise.mortgagesurprise.qa.service.CalculatorApiService
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.boot.test.web.server.LocalServerPort
import java.math.BigDecimal

@Epic("Mortgage calculator")
@Feature("Calculate mortgage API")
class MortgageCalculationApiTest : BaseIntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    private lateinit var calculatorService: CalculatorApiService

    @BeforeEach
    fun setUp() {
        calculatorService = CalculatorApiService("http://localhost:$port")
    }

    @Test
    @DisplayName("API: Calculate annuity mortgage and verify loan amount and totals")
    fun shouldCalculateAnnuityMortgage() {
        val request = QaTestData.createMortgageRequest(
            propertyPrice = BigDecimal("5000000.00"),
            downPayment = BigDecimal("1000000.00"),
            termMonths = 240,
            annualInterestRate = BigDecimal("12.00"),
            paymentType = QaTestData.PAYMENT_TYPE_ANNUITY
        )

        val response = calculatorService.calculate(request)

        assertThat(response.isSuccessful).isTrue()
        val result = response.body()
        assertThat(result).isNotNull
        assertThat(result!!.loanAmount).isEqualByComparingTo("4000000.00")
        assertThat(result.termMonths).isEqualTo(240)
        assertThat(result.paymentType).isEqualTo(QaTestData.PAYMENT_TYPE_ANNUITY)
        assertThat(result.currency).isEqualTo(QaTestData.CURRENCY_RUB)
        assertThat(result.monthlyPayment).isPositive()
        assertThat(result.totalInterest).isPositive()
        assertThat(result.totalPayment)
            .isEqualByComparingTo(result.loanAmount!!.add(result.totalInterest))
    }

    @Test
    @DisplayName("API: Calculate differentiated mortgage where first payment exceeds last payment")
    fun shouldCalculateDifferentiatedMortgage() {
        val request = QaTestData.createMortgageRequest(
            propertyPrice = BigDecimal("6000000.00"),
            downPayment = BigDecimal("1500000.00"),
            termMonths = 180,
            annualInterestRate = BigDecimal("14.00"),
            paymentType = QaTestData.PAYMENT_TYPE_DIFFERENTIATED
        )

        val response = calculatorService.calculate(request)

        assertThat(response.isSuccessful).isTrue()
        val result = response.body()
        assertThat(result).isNotNull
        assertThat(result!!.paymentType).isEqualTo(QaTestData.PAYMENT_TYPE_DIFFERENTIATED)
        assertThat(result.maxMonthlyPayment).isGreaterThan(result.minMonthlyPayment)
        assertThat(result.totalInterest).isPositive()
    }

    @Test
    @DisplayName("API: Return 400 when down payment exceeds property price")
    fun shouldReturnBadRequestWhenDownPaymentExceedsPropertyPrice() {
        val request = QaTestData.createMortgageRequest(
            propertyPrice = BigDecimal("5000000.00"),
            downPayment = BigDecimal("6000000.00")
        )

        val response = calculatorService.calculate(request)

        assertThat(response.code()).isEqualTo(400)
    }

    @Test
    @DisplayName("API: Return 400 when loan term is zero")
    fun shouldReturnBadRequestWhenTermIsZero() {
        val request = QaTestData.createMortgageRequest(termMonths = 0)

        val response = calculatorService.calculate(request)

        assertThat(response.code()).isEqualTo(400)
    }
}
