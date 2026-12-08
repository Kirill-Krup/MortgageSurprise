As well as [[Credit chain builder|CreditChainBuilder]], CreditChainFactory is sort of abstarction to provide good experience while configuring your [[Business rule|Business rule chains]], under the hood it uses [[Credit chain builder|CreditChainBuilder]] and give you to methods, `create` for a default chain and `createCustom` for builder aquireing and creating you custom chains.

```java
public interface HandlerChainFactory<T> {  
    T create();  
}

@RequiredArgsConstructor  
public class CreditChainFactory implements HandlerChainFactory<CreditRuleChain> {  
  
    private final RuleProvider<AgeRuleSet> ageRuleSetRuleProvider;  
    private final RuleProvider<GenderRuleSet> genderRuleSetRuleProvider;  
    private final RuleProvider<CountryRuleSet> countryRuleSetRuleProvider;  
    private final RuleProvider<CityRuleSet> cityRuleSetRuleProvider;  
  
    @Override  
    public CreditRuleChain create() {  
        return CreditChainBuilder.builder()  
                .addBusinessRule(new AgeBusinessRule(ageRuleSetRuleProvider))  
                .addBusinessRule(new GenderBusinessRule(genderRuleSetRuleProvider))  
                .addBusinessRule(new CountryBusinessRule(countryRuleSetRuleProvider))  
                .addBusinessRule(new CityBusinessRule(cityRuleSetRuleProvider))  
                .build();  
    }  
  
    public CreditChainBuilder createCustom() {  
        return CreditChainBuilder.builder();  
    }  
}
```

### Also mentioned
---
[[Rule set]].