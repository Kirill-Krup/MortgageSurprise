package com.idfinance.credit_scoring_service.dto;

import com.idfinance.credit_scoring_service.model.AgeRule;
import com.idfinance.credit_scoring_service.model.RuleType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AgeRuleRequest(
        @NotNull @Min(0) @Max(150) Integer minAge,
        @NotNull @Min(0) @Max(150) Integer maxAge,
        @NotNull RuleType ruleType,
        @NotNull Float creditScore
) {
    @AssertTrue(message = "minAge must be less than or equal to maxAge")
    public boolean isAgeRangeValid() {
        return minAge == null || maxAge == null || minAge <= maxAge;
    }

    public static AgeRule asEntity(AgeRuleRequest ageRuleRequest) {
        return new AgeRule(ageRuleRequest.minAge(), ageRuleRequest.maxAge(),
                ageRuleRequest.ruleType(), ageRuleRequest.creditScore());
    }
}