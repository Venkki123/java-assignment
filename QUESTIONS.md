# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```
In the current codebase, there are multiple implementation strategies used for database access and data manipulation. If I were responsible for maintaining this codebase long-term, I would consider refactoring parts of the database access layer to improve consistency, maintainability, and testability.
At present, different approaches are mixed (for example, direct repository usage in some areas and gateway-based abstractions in others). While each approach works independently, this inconsistency increases cognitive load for developers and makes the system harder to evolve. Standardizing on a single, well-defined pattern—such as clearly separating domain logic, repositories, and external gateways—would make the codebase easier to understand and reduce the risk of defects.
Additionally, due to Docker Desktop not being properly connected in the local environment, we introduced some refactoring in the LocationGateway and Warehouse layers to reduce dependency on containerized infrastructure during development and testing. This refactor helped decouple external system dependencies, allowing the application to function reliably even when Docker is unavailable.
From a long-term perspective, this refactoring also improves testability by enabling easier mocking of external dependencies, supports better separation of concerns, and makes the system more resilient to infrastructure issues. Overall, these changes move the codebase closer to clean architecture principles and make it more maintainable, scalable, and developer-friendly.

```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```
In this codebase, we use two approaches for API development. The Warehouse API follows an OpenAPI-first approach, where the API contract is defined in a YAML file and code is generated from it. For Product and Store, there were no predefined endpoints initially, so those APIs were implemented directly using a code-first approach.
The OpenAPI-first approach works very well for stable or shared APIs because it enforces a clear contract, provides automatic documentation, and reduces integration issues. However, it requires more upfront design effort and can slow down rapid changes due to code regeneration.
The code-first approach is faster when requirements are evolving and gives more flexibility, but it lacks a formal contract and can lead to inconsistencies over time.
My preferred approach is pragmatic: start code-first when requirements are unclear, and once the API stabilizes, introduce OpenAPI to formalize the contract. For long-lived or external APIs, I would always prefer OpenAPI-first.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```
When balancing testing depth with time constraints, I follow a risk-based approach. I prioritize unit tests for core business logic first, followed by REST API tests and repository tests for critical data access paths.
In this project, I added tests for the Product, Store, and Warehouse endpoints, as well as their service and repository layers, which helped improve overall code coverage to around 84%. I avoided chasing 100% coverage and instead focused on meaningful test cases that validate real business scenarios.
To keep coverage effective over time, I would integrate tests into CI, treat coverage as a quality indicator rather than a strict target, and continuously add tests when new features or bugs are introduced.
```