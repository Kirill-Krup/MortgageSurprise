Handler chain is an interfaces that represents a "Chain of responsobility" executor.

```java
public interface HandlerChain<T, E> {  
    T executeChain(E e);  
}
```

### CreditRuleChain
---
Currently only implementation is Credit Rule Chain. It aquires first link of chain and starts it returning execution result.

```java
@RequiredArgsConstructor  
public final class CreditRuleChain implements HandlerChain<CreditDecisionResponse, LoanApplicationRequest> {  
  
    private final CreditBusinessRule ruleChain;  
  
    @Override  
    public CreditDecisionResponse executeChain(LoanApplicationRequest application) {  
        float resultScore;  
        try {  
            resultScore = ruleChain.handle(application);  
        } catch (ChainInterruptedException e) {  
            return CreditDecisionResponse.rejected(e.getMessage());  
        }  
        return isPassed(resultScore) ? CreditDecisionResponse.approved(resultScore)  
                : CreditDecisionResponse.rejected("Your credit score is too low");  
    }  
  
    private boolean isPassed(float resultScore) {  
        return resultScore >= 0.5f;  
    }  
}
```

### Also mentioned
---
[[Loan application request|LoanApplicationRequest]], [[Credit decision response|CreditDecisionResponse]], [[Business rule|CreditBusinessRule]].