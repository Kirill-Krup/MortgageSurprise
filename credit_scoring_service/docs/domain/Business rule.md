Business rule is folder that contains CreditBusinessRule abstract class and his inheritors. They are representation of business rules applied to loan applications to calculate credit score implementing chain of responsobility pattern. As you may see in a code structure our business rules have same implementation of `link` and `handleNext` methods but each of them must implement `handle` methods on their own. Specifically in this implementation order matters, thats why each business rule must implement [[Ordered|Ordered]] interafce.

### CreditBusinessRule
---
```java
public abstract class CreditBusinessRule implements HandlerLink<Float, LoanApplicationRequest, CreditBusinessRule>,  
        Ordered {  
  
    protected CreditBusinessRule next;  
  
    @Override  
    public final CreditBusinessRule link(CreditBusinessRule first, CreditBusinessRule... chain) {  
        CreditBusinessRule head = first;  
        for (var nextInChain : chain) {  
            if (nextInChain != null && nextInChain != head) {  
                head.next = nextInChain;  
                head = nextInChain;  
            }  
        }  
        return first;  
    }  
  
    @Override  
    public final Float handleNext(LoanApplicationRequest loanApplicationRequest) {  
        if (next == null) {  
            return 0f;  
        }  
        return next.handle(loanApplicationRequest);  
    }  
}
```

### AgeBusinessRule
---
```java
@Slf4j  
@RequiredArgsConstructor  
public final class AgeBusinessRule extends CreditBusinessRule {  
  
    private final RuleProvider<AgeRuleSet> ageRuleSetRuleProvider;  
  
    @Override  
    public Float handle(LoanApplicationRequest application) {  
        if (application == null || application.age() == null) {  
            log.info("No age provided in application");  
            return handleNext(application);  
        }  
        int age = application.age();  
        Set<AgeRuleSet> ruleSet = ageRuleSetRuleProvider.getRules();  
        for (var rule : ruleSet) {  
            if (rule.apply(age)) {  
                float score = rule.creditScore() != null ? rule.creditScore() : 0f;  
                return score + handleNext(application);  
            }  
        }  
        log.info("No age rules matched");  
        return handleNext(application);  
    }  
  
    @Override  
    public int getOrder() {  
        return 1;  
    }  
}
```

### Also mentioned
---
[[Rule set|RuleProvider]], [[Rule set|RuleSet]].