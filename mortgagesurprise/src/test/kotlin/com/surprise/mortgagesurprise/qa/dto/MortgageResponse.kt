package com.surprise.mortgagesurprise.qa.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.math.BigDecimal

@JsonIgnoreProperties(ignoreUnknown = true)
data class MortgageResponse(
    val scheduleId: String? = null,
    val propertyPrice: BigDecimal? = null,
    val downPayment: BigDecimal? = null,
    val loanAmount: BigDecimal? = null,
    val termMonths: Int? = null,
    val actualTermMonths: Int? = null,
    val annualInterestRate: BigDecimal? = null,
    val paymentType: String? = null,
    val currency: String? = null,
    val monthlyPayment: BigDecimal? = null,
    val minMonthlyPayment: BigDecimal? = null,
    val maxMonthlyPayment: BigDecimal? = null,
    val totalInterest: BigDecimal? = null,
    val totalPayment: BigDecimal? = null
)
