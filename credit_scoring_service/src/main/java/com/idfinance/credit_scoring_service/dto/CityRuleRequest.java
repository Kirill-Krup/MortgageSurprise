package com.idfinance.credit_scoring_service.dto;

import com.idfinance.credit_scoring_service.model.CityRule;
import com.idfinance.credit_scoring_service.model.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CityRuleRequest(
        @NotBlank String cityName,
        @NotNull RuleType ruleType,
        @NotNull Float creditScore
) {
    public static CityRule asEntity(CityRuleRequest cityRuleRequest) {
        return new CityRule(cityRuleRequest.cityName(), cityRuleRequest.ruleType(),
                cityRuleRequest.creditScore());
    }
}