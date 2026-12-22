package com.idfinance.credit_scoring_service.domain.credit_rule;

import com.idfinance.credit_scoring_service.domain.rule_set.CityRuleSet;
import com.idfinance.credit_scoring_service.dto.LoanApplicationRequest;
import com.idfinance.credit_scoring_service.provider.RuleProvider;

public final class CityBusinessRule extends AbstractRuleBusinessRule<CityRuleSet, String> {

    public CityBusinessRule(RuleProvider<CityRuleSet> cityRuleSetRuleProvider) {
        super(cityRuleSetRuleProvider);
    }

    @Override
    protected String extractValue(LoanApplicationRequest application) {
        return application.city();
    }

    @Override
    protected String ruleCategory() {
        return "city";
    }

    @Override
    public int getOrder() {
        return 4;
    }
}
