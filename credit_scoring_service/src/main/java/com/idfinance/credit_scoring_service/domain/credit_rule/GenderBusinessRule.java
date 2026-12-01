package com.idfinance.credit_scoring_service.domain.credit_rule;

import com.idfinance.credit_scoring_service.domain.rule_set.GenderRuleSet;
import com.idfinance.credit_scoring_service.dto.LoanApplicationRequest;
import com.idfinance.credit_scoring_service.provider.RuleProvider;

public final class GenderBusinessRule extends AbstractRuleBusinessRule<GenderRuleSet, String> {

    public GenderBusinessRule(RuleProvider<GenderRuleSet> genderRuleSetRuleProvider) {
        super(genderRuleSetRuleProvider);
    }

    @Override
    protected String extractValue(LoanApplicationRequest application) {
        return application.gender();
    }

    @Override
    protected String ruleCategory() {
        return "gender";
    }

    @Override
    public int getOrder() {
        return 2;
    }
}
