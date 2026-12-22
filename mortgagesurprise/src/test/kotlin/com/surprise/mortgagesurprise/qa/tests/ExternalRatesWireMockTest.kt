package com.surprise.mortgagesurprise.qa.tests

import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import com.github.tomakehurst.wiremock.junit5.WireMockExtension
import com.surprise.mortgagesurprise.qa.api.ExternalRatesApi
import com.surprise.mortgagesurprise.qa.client.OkHttpClientProvider
import com.surprise.mortgagesurprise.qa.client.RetrofitProvider
import com.surprise.mortgagesurprise.qa.config.QaTestData
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@Epic("External Integrations")
@Feature("WireMock Rates Stub")
class ExternalRatesWireMockTest {

    @JvmField
    @RegisterExtension
    val wireMock: WireMockExtension = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort())
        .build()

    private lateinit var ratesApi: ExternalRatesApi

    @BeforeEach
    fun setUp() {
        val retrofit = RetrofitProvider.createRetrofit(
            okHttpClient = OkHttpClientProvider.createClient(),
            baseUrl = wireMock.baseUrl()
        )
        ratesApi = retrofit.create(ExternalRatesApi::class.java)
    }

    @Test
    @DisplayName("WireMock + Retrofit: Fetch rate from mocked external server")
    fun shouldFetchRateFromWireMockStub() {
        wireMock.stubFor(
            get(urlEqualTo("/external/rates/usd"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                            {
                                "currency": "${QaTestData.CURRENCY_USD}",
                                "rate": ${QaTestData.USD_RATE}
                            }
                            """.trimIndent()
                        )
                )
        )

        val response = ratesApi.getRate("usd").execute()

        assertThat(response.isSuccessful).isTrue()
        val body = response.body()
        assertThat(body).isNotNull
        assertThat(body!!.currency).isEqualTo(QaTestData.CURRENCY_USD)
        assertThat(body.rate).isEqualTo(QaTestData.USD_RATE)

        wireMock.verify(1, getRequestedFor(urlEqualTo("/external/rates/usd")))
    }
}
