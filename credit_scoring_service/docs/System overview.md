---
tags:
  - product/vision
  - product/api
---
## Product overview
---
Mortgage surprise is a financial platform for providing loans, microloans and mortgages. It mainly focuses on providing the best services for clients to win their trust. Microservice credit_scoring_service was designed to automate flow of administraitors. Now using this service it will calculate users credit score and return result of this calculation depending on which system will decide does it need to send application to admin or deny it automaticly.
## Microservice overview 
---
- **Core function**: Microservice is designed to provide flexiable and expandable architecture for credit scoring logic.
- **Tech stack**: 
	- **Language**: Java 25(Virtual threads, sealed interfaces and etc...).
	- **Framework**: Spring Boot 4.1.0.
	- **Databases**: PostgreSQL, Redis.
	- **Testing**: JUnit, Mockito, Testcontainers.
	- **Security**: Spring Security, JWT.
	- **Communication**: Spring WebMVC, *Kafka(Planned)*.
	- **Tools**: Lombok, Flyway, Gradle.
- **Methodologies**: 
	- **SOLID**.
	- **Layering Architecture**.
	- **DDD**.
	- **REST API**.
- **Domain overview**: [[Domain overview|For information about domain follow this link]].
- **Main usecases**: [[UseCase overview|For information about use cases follow this link]].
- **Api contracts:** [[Api overview|For information about api contracts follow this link]].
## Primary goals
---
- **Responsivness**: Cause core logic of this service works with loan application service must be reponsive in a way that it will respond either with a result or with exception.
- **Fault tolerance**: Also this logic is really important in a main flow so service must be fault tolerant.
- **Idempotency**: Service also must be idempotent to give back expected results.
- **Expandability**: Service logic must be expandable, to maintain this module in a dynamic highly changing environment. 