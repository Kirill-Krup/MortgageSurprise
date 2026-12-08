Orderd is an interface that exists only to provide order to our [[Business rule|CreditBusinessRule]] inheritors because in our current specification some rules can override others. To exclude this possibility all inheritors must implement Ordered interface.

```java
public interface Ordered {  
    int getOrder();  
}
```

Used by [[Credit chain builder|CreditChainBuilder]] class to provide oreder in chain.