# Spec: "ShopFlow", a deliberately flawed demo system for Sigrid and Axis

## 1. Purpose

Generate a small Java/Spring Boot code base that I use to **demonstrate Sigrid (code analysis) and Axis (automated fixing)**. The application functionality is irrelevant. The code must **compile, pass its tests, and look like a believable, slightly neglected enterprise application**. It does not have to run in production, but a best-effort `spring-boot:run` against in-memory H2 is nice to have.

The flaws listed in sections 5 to 10 are **deliberate**. Do not fix them, do not "improve" them while writing, and do not add suppressions (`@SuppressWarnings`, `NOSONAR`, etc.).

## 2. Hard constraints

| # | Constraint |
|---|---|
| H1 | **Total Java source (main + test, including blank lines and comments) ≤ 5,000 lines.** Target ~3,800 production + ~500 test. Verify at the end (see §12). |
| H2 | Java + Maven, Spring Boot. Single Maven module. |
| H3 | `mvn clean verify` must succeed on JDK 11 and JDK 17 with no manual steps. Tests must be green. |
| H4 | **Never reveal the flaws in the code.** No comments, names, or strings such as `vulnerable`, `insecure`, `bad`, `cycle`, `duplicate`, `FIXME`, `TODO fix`. Code should look like ordinary code written by a busy team. |
| H5 | Flaws must be **concentrated in hotspots**; the rest of the code must be reasonably clean (short methods, few parameters, sensible naming). The demo needs a mid-range overall rating with visible hotspots, not a uniformly terrible code base. |
| H6 | Avoid path or file names containing `stub`, `mock`, `migration`, `generated`, `gen`, `build`, `lib`, `vendor`, `3rdparty`, `dist` in **production** code. Sigrid's default excludes can silently drop such paths from the analysis. |
| H7 | Do not use Lombok, code generation, or annotation processors. Plain Java, so every line is analysable. |

## 3. Domain (invented)

ShopFlow is a small web shop back-office: customers, products, orders, invoices, shipments, payments, plus an admin area and CSV reporting. Use an in-memory H2 database with JPA entities, a small `schema.sql`/`data.sql`, and a few Spring Data repositories.

## 4. Project layout and line budget

Base package: `com.example.shopflow`. Use the typical layers, each as its own package:

| Package | Contents | Approx. LOC |
|---|---|---|
| `api` | REST controllers (`ProductController`, `CustomerController`, `OrderController`, `InvoiceController`, `AdminController`, `ReportController`), `ApiConstants`, `ApiError` | 450 |
| `service` | `ProductService`, `CustomerService`, `OrderService`, `PricingService`, `InvoiceService`, `ShipmentService`, `PaymentService`, `AdminService`, `TaxService` | 1,100 |
| `domain` | JPA entities `Customer`, `Product`, `Order`, `OrderLine`, `Invoice`, `Shipment`, `Payment`; enums `OrderStatus`, `CustomerTier`, `Country` | 600 |
| `repository` | Spring Data interfaces + `ProductSearchDao`, `CustomerSearchDao` (JdbcTemplate / EntityManager based) | 450 |
| `dto` | Request/response DTOs | 250 |
| `util` | `CommonUtils` (the "god" utility), `PriceCalculator`, `DateUtils`, `SpringContextHolder`, `ReportFormatter` | 450 |
| `integration` | `PaymentGatewayClient`, `ShippingProviderClient` (fake HTTP, no real network calls) | 350 |
| `reporting` | `OrderReportService`, `InvoiceReportService`, `CsvWriter` | 250 |
| `config` | Spring configuration, `application.properties` | 150 |
| `exception` | Custom exceptions + `@ControllerAdvice` | 100 |
| `src/test` | JUnit 5 tests, happy paths only (see §11) | 500 |

Use setter or `@Lazy` injection, or static access via `SpringContextHolder`, wherever a deliberate cycle (§5) would otherwise create a circular **bean** dependency at startup.

## 5. Deliberate flaw: cyclic dependencies (package level)

Create at least these cycles by placing code in the wrong package. Each must be a real compile-time `import`/usage dependency, not just a comment.

| ID | Cycle | How |
|---|---|---|
| C1 | `domain` ↔ `util` | `Order.recalculate()` calls `util.PriceCalculator.total(this)`; `PriceCalculator` takes `domain.Order` / `OrderLine` as parameters. |
| C2 | `domain` → `repository` → `domain` | `Customer.getOpenOrders()` fetches orders through `OrderRepository`, obtained via `util.SpringContextHolder`. |
| C3 | `repository` ↔ `service` | `ProductSearchDao` (repository) calls `service.PricingService.applyDiscount(...)` to price its results. `service` already depends on `repository`. |
| C4 | `util` ↔ `service` | `CommonUtils.describeCustomer(id)` calls `service.CustomerService`. `service` already uses `CommonUtils`. |
| C5 | `dto` ↔ `domain` | `Product.toDto()` imports `dto.ProductDto`; `ProductDto.toEntity()` imports `domain.Product`. |
| C6 | **3-way:** `service` → `integration` → `api` → `service` | `ShippingProviderClient` uses `api.ApiConstants` and `api.ApiError`; controllers use services as normal. |

Result: at least six cycles, including one that spans three packages.

## 6. Deliberate flaw: code duplication (verbatim copy-paste)

Each duplicated block must be **line-for-line identical** (same identifiers, same formatting) and **≥ 10 lines**. Write the block once, then paste it unchanged elsewhere, and make the surrounding code adapt to it (so variable names in the block look slightly generic).

| ID | Block | Copies | Lines |
|---|---|---|---|
| D1 | Address validation (null/blank checks on street, zip, city, country) | `CustomerService`, `ShipmentService`, `InvoiceService` | 12 |
| D2 | CSV export loop (header, rows, escaping, `StringBuilder`) | `OrderReportService`, `InvoiceReportService` | 16 |
| D3 | Date-range normalisation + default paging parameters | `OrderService`, `InvoiceService` | 10 |
| D4 | HTTP-call retry and error-handling block | `PaymentGatewayClient`, `ShippingProviderClient` | 20 |

Aim for roughly 5-10% of production lines being part of a duplicate.

## 7. Deliberate flaw: complexity, size, interfacing, coupling

Sigrid thresholds: McCabe 1-5 low, 6-10 moderate, **11-25 high, 26+ very high**; unit size >30 lines is high, >60 very high; ≥5 parameters is high, ≥7 very high. McCabe = decision points + 1. Count `if`, `else if`, `for`, `while`, `case`, `catch`, `&&`, `||`, `?:`.

| ID | Method | Requirement |
|---|---|---|
| X1 | `TaxService.determineTaxRate(...)` | **McCabe ≥ 28.** Country switch + product category + customer type + B2B/B2C + exemptions. 70+ lines. |
| X2 | `PricingService.calculateDiscount(...)` | McCabe ≥ 15 (tier, quantity bands, coupon, season, country). 45+ lines. |
| X3 | `OrderService.validateOrder(...)` | McCabe ≥ 14, nested ifs, early returns mixed with flags. |
| X4 | `ShipmentService.calculateShippingCost(...)` | McCabe ≥ 13 (weight bands, zone, express, fragile, free-shipping rules). |
| X5 | `OrderService.transition(Order, OrderStatus)` | McCabe ≥ 12 via a `switch` + nested conditions. |
| X6 | `reporting.CsvWriter.parseLine(...)` | McCabe ≥ 12 (quotes, escapes, delimiters, trimming). |
| U1 | One method of 80+ lines (e.g. `InvoiceService.buildInvoice`) | Does several things in a row. |
| P1 | Three methods with **7+ parameters** | e.g. `createShipment(...)`, `registerCustomer(...)`, `PriceCalculator.compute(...)`. |
| G1 | `util.CommonUtils` | 200+ lines, 20+ unrelated static helpers, **called from ≥ 25 places** across all packages (high fan-in). |

All other methods: ≤ 15 lines, McCabe ≤ 5, ≤ 3 parameters.

## 8. Deliberate flaw: outdated and vulnerable open source dependencies

Use **real, resolvable Maven Central coordinates**. Use `spring-boot-starter-parent` **2.5.6** as parent (old, with known issues in transitive Spring libraries) and `java.version` 11.

| Dependency | Version | Purpose / how to use it |
|---|---|---|
| `org.springframework.boot:spring-boot-starter-parent` | 2.5.6 | Parent POM |
| `spring-boot-starter-web`, `-data-jpa`, `-validation` | (managed) | Web, JPA, validation. **Exclude `spring-boot-starter-logging`** from each starter. |
| `org.springframework.boot:spring-boot-starter-log4j2` | (managed) | Logging backend. **Set `<log4j2.version>2.14.1</log4j2.version>` in `<properties>`** so `log4j-core` and `log4j-api` resolve to **2.14.1 (Log4Shell, CVE-2021-44228)**. |
| `com.h2database:h2` | (managed) | runtime |
| `org.apache.commons:commons-text` | 1.9 | `StringSubstitutor` (Text4Shell, CVE-2022-42889) |
| `commons-collections:commons-collections` | 3.2.1 | `CollectionUtils`/`MapUtils` in `util` (old, known deserialization gadget) |
| `commons-fileupload:commons-fileupload` | 1.3.1 | Upload endpoint in `AdminController` |
| `com.google.guava:guava` | 19.0 | `Joiner`, `Splitter`, `Preconditions` in `util` |
| `commons-lang:commons-lang` | 2.6 | Legacy `org.apache.commons.lang.StringUtils` in a few classes |
| `spring-boot-starter-test` | (managed, `test` scope) | **Exclude `spring-boot-starter-logging`** here too, so there is only one SLF4J binding. |

Rules:
- Every declared library must actually be **imported and called** in at least one production class (this matters for reachability analysis).
- **Log4Shell reachability:** a controller logs a user-controlled value with Log4j2, e.g. `LogManager.getLogger(...)` then `logger.info("Request from {}", request.getHeader("User-Agent"))` in a request filter or `AdminController`.
- **Text4Shell reachability:** `ReportController` runs a user-supplied template through `StringSubstitutor.createInterpolator().replace(template)`.
- After the build, run `mvn dependency:tree` and confirm `log4j-core:2.14.1` is present. If any coordinate does not resolve, pick the closest real old version and note it in `DEMO_FLAWS.md`.

## 9. Deliberate flaw: injection vulnerabilities (Sigrid security findings, fixable by Axis)

User input must flow **directly** from an HTTP parameter to the sink, in at most three hops (controller → service → DAO), with **no validation, escaping or sanitising** and no `@Valid` constraints on those parameters. Keep each vulnerable method small and self-contained so the fix is local to one method, with an unchanged signature.

**SQL injection (string concatenation instead of bind parameters):**

| ID | Where | Sink |
|---|---|---|
| S1 | `ProductSearchDao.search(String term)` via `ProductController` `?q=` | `JdbcTemplate.query("SELECT ... WHERE name LIKE '%" + term + "%'", ...)` |
| S2 | `CustomerSearchDao.findByEmail(String email)` via `CustomerController` `?email=` | `entityManager.createNativeQuery("SELECT * FROM customers WHERE email = '" + email + "'", Customer.class)` |
| S3 | `ProductSearchDao.listSorted(String sortColumn, String dir)` via `?sort=&dir=` | concatenated into `ORDER BY` |
| S4 | `AdminService.authenticate(String user, String password)` via `AdminController` | `"SELECT count(*) FROM admin_users WHERE name='" + user + "' AND pw='" + password + "'"` |

**OS command injection:**

| ID | Where | Sink |
|---|---|---|
| S5 | `AdminService.ping(String host)` via `AdminController` `?host=` | `Runtime.getRuntime().exec("ping -c 1 " + host)` |
| S6 | `AdminService.archiveExports(String name)` via `AdminController` | `new ProcessBuilder("sh", "-c", "tar -czf /tmp/" + name + ".tgz /var/shopflow/exports").start()` |
| S7 | `reporting.OrderReportService.convertToPdf(String fileName)` via `ReportController` | `Runtime.getRuntime().exec("wkhtmltopdf " + fileName + " out.pdf")` |

**Optional extras** (only if the line budget allows, max one line each in the catalog): path traversal in the upload handler (`new File(baseDir, request filename)`), a hard-coded admin password constant, MD5 password hashing.

## 10. Deliberate flaw: logic errors

Write each so it looks like a plausible slip, not an obvious plant.

| ID | Where | Defect |
|---|---|---|
| L1 | `CustomerService.getContactEmail(Customer c)` | `if (c == null) { return c.getEmail(); }` (inverted null check) |
| L2 | `OrderService.applyCoupon(Order o, String code)` | `if (code == null && code.isEmpty())` (should be `\|\|` / inverted; NPE when null) |
| L3 | `InvoiceService.buildInvoice(...)` | `for (int i = 0; i <= lines.size(); i++)` (off-by-one) |
| L4 | `ShipmentService.isExpress(Shipment s)` | Strings compared with `==` instead of `.equals` |
| L5 | `ProductService.findCheapest(...)` | `repository.findById(id).get()` without `isPresent()`, then a null check on the result *after* dereferencing it |
| L6 | `PaymentService.refund(Payment p)` | `if (p.getAmount() != null) { ... } else { log.info("refund {}", p.getAmount().toPlainString()); }` |

## 11. Tests

- JUnit 5, `src/test/java`, class names ending in `Test`. Do not use "mock" in file or package names (see H6); Mockito inside tests is fine.
- Roughly 500 lines. Cover happy paths of services and DAOs on H2.
- **Every vulnerable method (S1-S7) gets one test with a benign input** (a normal search term, a normal host name, etc.). These tests must pass both before and after a proper fix, so Axis can validate its changes against them.
- Do not write tests that expose L1-L6 or that fail. The build must stay green.

## 12. Optional extras (only if budget allows)

Typical code-level reliability risks, 3-5 instances total: an empty `catch` block, a stream or connection not closed (no try-with-resources), a hard-coded URL/port/path in a service, integer arithmetic on money values (`int cents = price * qty / 100`), an unused private method.

## 13. Build order for Claude Code

1. Create `pom.xml`, `.gitignore` (ignore `target/`), `application.properties`, `schema.sql`, `data.sql`, the main class, and the empty package structure.
2. Write domain, repository, dto, and service code **clean first**, with short methods.
3. Add the integration, reporting, and util packages.
4. Introduce the flaws in §5 to §10 (and §12 if there is budget), in the places given.
5. Write the tests (§11).
6. Run `mvn clean verify`. Fix compile or test problems **without** removing flaws.
7. Run `mvn dependency:tree` and check §8.
8. Count lines (`find src -name '*.java' | xargs wc -l`). If over 5,000, trim clean code, not flaws.
9. Write `docs/DEMO_FLAWS.md` (see §14) with real file and line numbers.
10. `git init`, commit everything as a single initial commit.

## 14. Deliverables

- The Maven project at the repository root.
- `README.md`: 10 lines, what the project is (in neutral terms, no mention of flaws), how to build it.
- `docs/DEMO_FLAWS.md`: a catalog **for me, the presenter**. One table per category, with columns: ID, `file:line`, one-sentence description, and what Sigrid should report. Include the final line count and the `mvn dependency:tree` lines proving Log4Shell and the other vulnerable versions.

## 15. Acceptance checklist

- [ ] `mvn clean verify` is green on JDK 11 and 17.
- [ ] Java source ≤ 5,000 lines in total.
- [ ] ≥ 6 package cycles (C1-C6), including one that spans 3 packages.
- [ ] ≥ 4 verbatim duplicate blocks of ≥ 10 lines (D1-D4), at least one with 3 copies.
- [ ] X1 has McCabe ≥ 26 and X2-X6 have McCabe ≥ 12 (counted and listed in `DEMO_FLAWS.md`).
- [ ] `log4j-core` 2.14.1 appears in the dependency tree and is called with user input.
- [ ] 4 SQL injection and 3 OS command injection sites, each with a passing benign-input test.
- [ ] 6 logic errors (L1-L6) present.
- [ ] No comment, name, or string in the source hints at a flaw.
- [ ] `docs/DEMO_FLAWS.md` exists and its line numbers are correct.
