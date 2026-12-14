package com.idfinance.credit_scoring_service.dto;

import com.idfinance.credit_scoring_service.model.GenderRule;
import com.idfinance.credit_scoring_service.model.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GenderRuleRequest(
        @NotBlank String name,
        @NotNull RuleType ruleType,
        @NotNull Float creditScore
) {
    public static GenderRule asEntity(GenderRuleRequest genderRuleRequest) {
        return new GenderRule(genderRuleRequest.name, genderRuleRequest.ruleType,
                genderRuleRequest.creditScore);
    }
}