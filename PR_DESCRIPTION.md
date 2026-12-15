## What changed
- Mavenized Sufra (Java 17, JUnit 5 in test scope) and fixed issue #1: free delivery now applies at exactly EGP 300.00 (`>` became `>=` in `DeliveryFeeCalculator`).
- Added 10 test methods (15 cases with the parameterized one): the 29_999 / 30_000 / 30_001 boundary trio, a `@ParameterizedTest` for the distance tiers, `assertThrows` with message checks, and an end-to-end Checkout test for Mona's order SF-1003.

## How to run
```
mvn test
```

## Screenshot
<!-- paste the green `mvn test` screenshot here -->

Fixes #1
