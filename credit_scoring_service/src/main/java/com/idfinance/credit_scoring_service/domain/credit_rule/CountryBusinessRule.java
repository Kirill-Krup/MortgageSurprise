package com.idfinance.credit_scoring_service.domain.credit_rule;

import com.idfinance.credit_scoring_service.domain.rule_set.CountryRuleSet;
import com.idfinance.credit_scoring_service.dto.LoanApplicationRequest;
import com.idfinance.credit_scoring_service.provider.RuleProvider;

public final class CountryBusinessRule extends AbstractRuleBusinessRule<CountryRuleSet, String> {

    public CountryBusinessRule(RuleProvider<CountryRuleSet> countryRuleSetRuleProvider) {
        super(countryRuleSetRuleProvider);
    }

    @Override
    protected String extractValue(LoanApplicationRequest application) {
        return application.country();
    }

    @Override
    protected String ruleCategory() {
        return "country";
    }

    @Override
    public int getOrder() {
        return 3;
    }
}
