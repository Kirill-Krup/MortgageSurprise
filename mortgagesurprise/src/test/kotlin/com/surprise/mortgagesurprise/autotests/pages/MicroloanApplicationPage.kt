package com.surprise.mortgagesurprise.autotests.pages

import com.codeborne.selenide.Selectors.byText
import org.openqa.selenium.By

class MicroloanApplicationPage {
    val nameInput: By = By.cssSelector("input[placeholder='ИВАНОВ ИВАН ИВАНОВИЧ']")
    val ageInput: By = By.cssSelector("input[placeholder='28']")
    val countryInput: By = By.cssSelector("input[placeholder='Россия']")
    val cityInput: By = By.cssSelector("input[placeholder='Москва']")
    val passportInput: By = By.cssSelector("input[placeholder='4515 123456']")
    val nextButton: By = byText("Далее")
    val passportDateInput: By = By.cssSelector("input[type='date']")
    val codeInput: By = By.cssSelector("input[placeholder='770-001']")
    val organizationInput: By = By.cssSelector("input[placeholder='ГУ МВД России по г. Москве']")
    val loginButton: By = byText("Подтвердить и отправить заявку")


}