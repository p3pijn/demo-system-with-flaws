# ShopFlow

ShopFlow is a small web shop back-office written in Java with Spring Boot. It covers customers, products, orders, invoices, shipments, payments, an admin area, and CSV reporting, backed by an in-memory H2 database seeded from `src/main/resources/data.sql`.

## Build

Requires JDK 11 or 17 and Maven 3.6+.

```
mvn clean verify
```

Run the application with `mvn spring-boot:run` (port 8080).
