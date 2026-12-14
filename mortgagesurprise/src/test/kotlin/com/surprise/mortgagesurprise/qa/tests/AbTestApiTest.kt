package com.surprise.mortgagesurprise.qa.tests

import com.surprise.mortgagesurprise.integration.BaseIntegrationTest
import com.surprise.mortgagesurprise.qa.config.QaTestData
import com.surprise.mortgagesurprise.qa.service.AbTestApiService
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.boot.test.web.server.LocalServerPort

@Epic("A/B Experiments")
@Feature("Variant assignment API")
class AbTestApiTest : BaseIntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    private lateinit var abTestService: AbTestApiService

    @BeforeEach
    fun setUp() {
        abTestService = AbTestApiService("http://localhost:$port")
    }

    @Test
    @DisplayName("API: Assign variant for mortgage calculate button experiment")
    fun shouldReturnAssignedVariantColor() {
        val response = abTestService.getVariant(QaTestData.AB_EXPERIMENT_NAME)

        assertThat(response.isSuccessful).isTrue()
        val body = response.body()
        assertThat(body).isNotNull
        assertThat(body!!.experimentName).isEqualTo(QaTestData.AB_EXPERIMENT_NAME)
        assertThat(body.color).isNotBlank()
    }
}
