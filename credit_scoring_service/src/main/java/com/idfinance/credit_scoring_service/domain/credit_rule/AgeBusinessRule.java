package com.idfinance.credit_scoring_service.domain.credit_rule;

import com.idfinance.credit_scoring_service.domain.rule_set.AgeRuleSet;
import com.idfinance.credit_scoring_service.dto.LoanApplicationRequest;
import com.idfinance.credit_scoring_service.provider.RuleProvider;

public final class AgeBusinessRule extends AbstractRuleBusinessRule<AgeRuleSet, Integer> {

    public AgeBusinessRule(RuleProvider<AgeRuleSet> ageRuleSetRuleProvider) {
        super(ageRuleSetRuleProvider);
    }

    @Override
    protected Integer extractValue(LoanApplicationRequest application) {
        return application.age();
    }

    @Override
    protected String ruleCategory() {
        return "age";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
