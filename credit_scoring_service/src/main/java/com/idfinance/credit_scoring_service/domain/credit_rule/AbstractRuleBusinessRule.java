package com.idfinance.credit_scoring_service.domain.credit_rule;

import com.idfinance.credit_scoring_service.domain.rule_set.RuleSet;
import com.idfinance.credit_scoring_service.dto.LoanApplicationRequest;
import com.idfinance.credit_scoring_service.exception.ChainInterruptedException;
import com.idfinance.credit_scoring_service.model.RuleType;
import com.idfinance.credit_scoring_service.provider.RuleProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public abstract class AbstractRuleBusinessRule<R extends RuleSet<V>, V> extends CreditBusinessRule {

    private final RuleProvider<R> ruleProvider;

    protected abstract V extractValue(LoanApplicationRequest application);

    protected abstract String ruleCategory();

    @Override
    public Float handle(LoanApplicationRequest application) {
        V value = application != null ? extractValue(application) : null;
        if (value == null) {
            log.info("No {} provided in application", ruleCategory());
            return handleNext(application);
        }

        Set<R> rules = ruleProvider.getRules();

        for (R rule : rules) {
            if (rule.ruleType() == RuleType.EXCLUSIVE && rule.apply(value)) {
                throw new ChainInterruptedException("Application rejected by exclusive " + ruleCategory() + " rule");
            }
        }

        for (R rule : rules) {
            if (rule.ruleType() == RuleType.INCLUSIVE && rule.apply(value)) {
                float score = rule.creditScore() != null ? rule.creditScore() : 0f;
                return score + handleNext(application);
            }
        }

        log.info("No {} rules matched", ruleCategory());
        return handleNext(application);
    }
}
