package com.idfinance.credit_scoring_service.dto;

import com.idfinance.credit_scoring_service.model.CountryRule;
import com.idfinance.credit_scoring_service.model.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CountryRuleRequest(
        @NotBlank @Size(min = 2, max = 3) String countryCode,
        @NotNull RuleType ruleType,
        @NotNull Float creditScore
) {
    public static CountryRule asEntity(CountryRuleRequest countryRuleRequest) {
        return new CountryRule(countryRuleRequest.countryCode, countryRuleRequest.ruleType,
                countryRuleRequest.creditScore);
    }
}
