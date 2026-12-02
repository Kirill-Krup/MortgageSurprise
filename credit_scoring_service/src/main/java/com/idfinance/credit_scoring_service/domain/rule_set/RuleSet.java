package com.idfinance.credit_scoring_service.domain.rule_set;

import com.idfinance.credit_scoring_service.model.RuleType;

public sealed interface RuleSet<T> permits AgeRuleSet, CityRuleSet,
        CountryRuleSet, GenderRuleSet {
    boolean apply(T t);

    RuleType ruleType();

    Float creditScore();
}