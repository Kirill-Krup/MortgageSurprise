package com.surprise.mortgagesurprise.qa.dto

import java.math.BigDecimal

data class MortgageRequest(
    val propertyPrice: BigDecimal,
    val downPayment: BigDecimal,
    val termMonths: Int,
    val annualInterestRate: BigDecimal,
    val paymentType: String = "ANNUITY",
    val currency: String = "RUB"
)
