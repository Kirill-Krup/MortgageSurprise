## Introduction
---
Credit scoring service focusing on providing tools to efficently and flexibly compute credit scores. Under the hood domain logic is following patterns like "Chain of Responsobility", "Builder", "Factory" providing best experience in development for creating new logic without breaking all previouse code.

### Expandability
---
To create a new business rule for credit scroing you simply need to create new class that will extend [[Business rule|CreditBusinessRule]] abstract class and implement methods `handle` adding your business logic for scoring and `getOrder`

>[!Warning]
>Be careful when implementing new order, number either should not exist in chain or changed,
>if you try register in one chain 2 rules with same order it will throw exception.

Also for creating chains you can use codebase provides you [[Credit chain builder|Builder]] and [[Credit chain factory|Factory]] to create custom chains or use default one.
Rules of scoring could be changed that why [[Rule set|Rule sets]] where introduced, if something new adds than our system will automaticlly apply new rules in current chain.

### Idempotency
---
Chain is idempotent which means repeating it multiple times produces the same result as performing it once. Basically if chain and rules are not changing than with same inputs it is gonna respond with same results. Also chain does not require any additional info expect one in a contract [[Loan application request|Loan application]].