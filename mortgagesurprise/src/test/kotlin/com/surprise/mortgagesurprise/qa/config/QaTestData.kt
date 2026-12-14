package com.surprise.mortgagesurprise.qa.config

import com.surprise.mortgagesurprise.qa.dto.MortgageRequest
import java.math.BigDecimal

object QaTestData {

    const val AB_EXPERIMENT_NAME = "mortgage_calculate_button"
    const val CURRENCY_RUB = "RUB"
    const val CURRENCY_USD = "USD"
    const val USD_SYMBOL = "$"
    const val USD_RATE = 93.45

    const val PAYMENT_TYPE_ANNUITY = "ANNUITY"
    const val PAYMENT_TYPE_DIFFERENTIATED = "DIFFERENTIATED"

    fun createMortgageRequest(
        propertyPrice: BigDecimal = BigDecimal("5000000.00"),
        downPayment: BigDecimal = BigDecimal("1000000.00"),
        termMonths: Int = 240,
        annualInterestRate: BigDecimal = BigDecimal("12.00"),
        paymentType: String = PAYMENT_TYPE_ANNUITY,
        currency: String = CURRENCY_RUB
    ): MortgageRequest = MortgageRequest(
        propertyPrice = propertyPrice,
        downPayment = downPayment,
        termMonths = termMonths,
        annualInterestRate = annualInterestRate,
        paymentType = paymentType,
        currency = currency
    )
}
