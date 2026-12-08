It is some sort of utility class to provide good experience while configuring your [[Business rule|Business rule chains]], under the hood it link them and make sure that rulis will be unique as well as order will be consistent.

```java
public final class CreditChainBuilder {  
  
    private final SortedMap<Integer, CreditBusinessRule> businessRuleSortedMap = new TreeMap<>();  
  
    public static CreditChainBuilder builder() {  
        return new CreditChainBuilder();  
    }  
  
    public CreditChainBuilder addBusinessRule(CreditBusinessRule rule) {  
        if (businessRuleSortedMap.containsKey(rule.getOrder())) {  
            throw new NonUniqueOrderException("Business rule with this order already exists");  
        }  
        businessRuleSortedMap.put(rule.getOrder(), rule);  
        return this;  
    }  
  
    public CreditRuleChain build() {  
        var firstRule = businessRuleSortedMap.firstEntry().getValue();  
        firstRule.link(firstRule, businessRuleSortedMap.values()  
                .toArray(CreditBusinessRule[]::new));  
        return new CreditRuleChain(firstRule);  
    }  
  
    private CreditChainBuilder() {  
    }  
}
```

### Also mentioned
---
[[Handler Chain|CreditRuleChain]], [[Business rule|CreditBusinessRule]], [[Ordered]].