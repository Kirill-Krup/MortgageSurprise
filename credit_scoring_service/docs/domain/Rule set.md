This is what makes our rules customizable and flexiable. Firstly all rules implement interface RuleSet.

```java
public sealed interface RuleSet<T> permits AgeRuleSet, CityRuleSet,  
        CountryRuleSet, GenderRuleSet {  
    boolean apply(T t);  
}
```

>[!Warning]
>As you see RuleSet is sealed interface so when you try to implement new rule set
>make sure to permit it here firstly.

Also rule sets currently available implement Identifiable to keep perfomance high using Caffeine cache

```java
public record AgeRuleSet(Integer id, Integer minAge, Integer maxAge, RuleType ruleType,  
                         Float creditScore) implements RuleSet<Integer>, Identifiable<Integer> {  
  
    @Override  
    public boolean apply(Integer integer) {  
        if (integer == null || minAge == null || maxAge == null || ruleType == null) {  
            return false;  
        }  
        return switch (ruleType) {  
            case INCLUSIVE -> minAge <= integer && integer <= maxAge;  
            case EXCLUSIVE -> integer < minAge || integer > maxAge;  
        };  
    }  
  
    public static AgeRuleSet from(AgeRule ageRule) {  
        return new AgeRuleSet(ageRule.getId(), ageRule.getMinAge(), ageRule.getMaxAge(),  
                ageRule.getRuleType(), ageRule.getCreditScore());  
    }  
  
    @Override  
    public Integer getId() {  
        return id;  
    }  
}

public record CityRuleSet(Long id, String cityName, RuleType ruleType, Float creditScore)  
        implements RuleSet<String>, Identifiable<Long> {  
    @Override  
    public boolean apply(String s) {  
        if (s == null || cityName == null || ruleType == null) {  
            return false;  
        }  
        return switch (ruleType) {  
            case INCLUSIVE -> s.trim().equalsIgnoreCase(cityName.trim());  
            case EXCLUSIVE -> !s.trim().equalsIgnoreCase(cityName.trim());  
        };  
    }  
  
    public static CityRuleSet from(CityRule cityRule) {  
        return new CityRuleSet(cityRule.getId(), cityRule.getCityName(), cityRule.getRuleType(),  
                cityRule.getCreditScore());  
    }  
  
    @Override  
    public Long getId() {  
        return id;  
    }  
}
```

This rules used by [[Business rule|CreditBusinessRule]] inheritors to calculate credit score.