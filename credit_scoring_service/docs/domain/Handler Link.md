Handler link is an interfaces that represents a "link of a chain". It's an abstraction existing for future extensions of implemented chain of responsobility pattern.

```java
public interface HandlerLink<T, E, R extends HandlerLink<T, E, R>> {  
    R link(R first, R... chain);  
  
    T handle(E loanApplication);  
  
    T handleNext(E loanApplication);  
}
```

Currently only implementation is [[Business rule|CreditBusinessRule]] abstract class and his inheritors. 