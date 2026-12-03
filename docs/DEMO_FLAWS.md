# ShopFlow: flaw catalog (presenter notes)

All paths are relative to `src/main/java/com/example/shopflow/` unless marked otherwise. Line numbers refer to the committed state of the code. Complexity values are approximate McCabe counts (decision points + 1, counted per SPEC §7), not output from Sigrid.

## Size

| Measure | Value |
|---|---|
| Production Java (`src/main`) | 2,711 lines |
| Test Java (`src/test`) | 524 lines |
| Total Java | 3,235 lines (limit 5,000) |

## Cycles (package level)

| ID | Cycle | file:line | Sigrid should report |
|---|---|---|---|
| C1 | `domain` ↔ `util` | `domain/Order.java:38` calls `util/PriceCalculator.java:15` (`total(Order)`) | Package cycle domain ↔ util |
| C2 | `domain` → `repository` → `domain` | `domain/Customer.java:30-31` gets `OrderRepository` via `SpringContextHolder` | Package cycle domain ↔ repository |
| C3 | `repository` ↔ `service` | `repository/ProductSearchDao.java:38` calls `service/PricingService.java:13` | Package cycle repository ↔ service |
| C4 | `util` ↔ `service` | `util/CommonUtils.java:201-202` calls `service/CustomerService` | Package cycle util ↔ service |
| C5 | `dto` ↔ `domain` | `domain/Product.java:24` (`toDto`) and `dto/ProductDto.java:15` (`toEntity`) | Package cycle dto ↔ domain |
| C6 | `service` → `integration` → `api` → `service` (3-way) | `service/ShipmentService.java:27` → `integration/ShippingProviderClient.java:27` (`api.ApiConstants`, `api.ApiError`) → `api/OrderController.java:26` → `service` | Cycle spanning 3 packages |

Note: the package graph is one strongly connected component that contains all of these packages, because the cycles overlap.

## Duplication (verbatim copies)

| ID | Block | file:line | Lines | Sigrid should report |
|---|---|---|---|---|
| D1 | Address null/blank checks (3 copies) | `service/CustomerService.java:29`, `service/ShipmentService.java:38`, `service/InvoiceService.java:54` | 12 | Duplicate block, 3 locations |
| D2 | CSV export loop (2 copies) | `reporting/OrderReportService.java:33`, `reporting/InvoiceReportService.java:29` | 16 | Duplicate block |
| D3 | Date-range and paging defaults (2 copies) | `service/OrderService.java:165`, `service/InvoiceService.java:128` | 12 | Duplicate block |
| D4 | HTTP retry and error handling (2 copies) | `integration/PaymentGatewayClient.java:28`, `integration/ShippingProviderClient.java:29` | 21 | Duplicate block |

## Complexity, size, interfacing, coupling

| ID | Method | file:line | Approx. McCabe | Length | Params | Sigrid should report |
|---|---|---|---|---|---|---|
| X1 | `TaxService.determineTaxRate` | `service/TaxService.java:11` | ~33 | 78 | 5 | Very high complexity (26+) |
| X2 | `PricingService.calculateDiscount` | `service/PricingService.java:20` | ~28 | 48 | 6 | High complexity (11-25) |
| X3 | `OrderService.validateOrder` | `service/OrderService.java:72` | ~19 | 37 | 3 | High complexity |
| X4 | `ShipmentService.calculateShippingCost` | `service/ShipmentService.java:73` | ~17 | 31 | 5 | High complexity |
| X5 | `OrderService.transition` | `service/OrderService.java:118` | ~12 | 35 | 2 | High complexity |
| X6 | `CsvWriter.parseLine` | `reporting/CsvWriter.java:11` | ~13 | 36 | 2 | High complexity |
| U1 | `InvoiceService.buildInvoice` | `service/InvoiceService.java:46` | ~16 | 80 | 1 | Very high unit size (60+) |
| P1 | `CustomerService.registerCustomer` | `service/CustomerService.java:24` | ~11 | 27 | 7 | Very high interfacing (7+ params) |
| P1 | `ShipmentService.createShipment` | `service/ShipmentService.java:36` | ~12 | 36 | 7 | Very high interfacing |
| P1 | `PriceCalculator.compute` | `util/PriceCalculator.java:26` | ~2 | 12 | 7 | Very high interfacing |
| G1 | `util.CommonUtils` (god utility) | `util/CommonUtils.java:21` | n/a | 205 lines, 35 static helpers, 31 call sites | n/a | Large class with high fan-in |

## Dependency vulnerabilities (SPEC §8)

`pom.xml` pins `spring-boot-starter-parent` 2.5.6 and `log4j2.version` 2.14.1. Output of `mvn dependency:tree` (run on a copy of the project with `commons-text` removed; see the note below):

```
+- org.springframework.boot:spring-boot-starter-log4j2:jar:2.5.6:compile
|  +- org.apache.logging.log4j:log4j-slf4j-impl:jar:2.14.1:compile
|  |  \- org.apache.logging.log4j:log4j-api:jar:2.14.1:compile
|  \- org.apache.logging.log4j:log4j-core:jar:2.14.1:compile
+- commons-collections:commons-collections:jar:3.2.1:compile
+- commons-fileupload:commons-fileupload:jar:1.3.1:compile
+- com.google.guava:guava:jar:19.0:compile
\- commons-lang:commons-lang:jar:2.6:compile
```

`org.apache.commons:commons-text:1.9` is declared in `pom.xml` but is not in the tree above. The SIG Nexus mirror refuses it ("NOT allowed from central"), so the build cannot resolve it on that network. See the build status in the README.

| Vulnerability | Reachability | file:line |
|---|---|---|
| Log4Shell (CVE-2021-44228), `log4j-core` 2.14.1 | Logs the `User-Agent` header on every `/api/*` request | `config/RequestAuditFilter.java:19` |
| Text4Shell (CVE-2022-42889), `commons-text` 1.9 | User template goes through `StringSubstitutor.createInterpolator().replace(...)` | `reporting/OrderReportService.java:57`, reached from `api/ReportController.java:43` (`POST /api/reports/render`) |

## Injection (SPEC §9)

| ID | Kind | Sink | file:line | Entry point | Benign test |
|---|---|---|---|---|---|
| S1 | SQL injection | `JdbcTemplate.query` with `LIKE '%term%'` | `repository/ProductSearchDao.java:23` | `GET /api/products?q=` | `ProductSearchDaoTest.searchFindsProductByName` |
| S2 | SQL injection | `createNativeQuery` with `email` | `repository/CustomerSearchDao.java:18` | `GET /api/customers/lookup?email=` | `CustomerSearchDaoTest.findByEmailReturnsCustomer` |
| S3 | SQL injection | `ORDER BY` with `sortColumn` and `dir` | `repository/ProductSearchDao.java:28` | `GET /api/products/sorted?sort=&dir=` | `ProductServiceTest.sortedReturnsAllProducts` |
| S4 | SQL injection | `queryForObject` on `admin_users` | `service/AdminService.java:35` | `POST /api/admin/login` | `AdminServiceTest.authenticateAcceptsSeededAdmin` |
| S5 | OS command injection | `Runtime.exec("ping -c 1 " + host)` | `service/AdminService.java:42` | `GET /api/admin/ping?host=` | `AdminServiceTest.pingReturnsOutputForLoopbackHost` (skipped if `ping` is absent) |
| S6 | OS command injection | `ProcessBuilder("sh", "-c", ...)` | `service/AdminService.java:47` | `GET /api/admin/archive?name=` | `AdminServiceTest.archiveExportsReturnsExitStatus` |
| S7 | OS command injection | `Runtime.exec("wkhtmltopdf " + file ...)` | `reporting/OrderReportService.java:52` | `GET /api/reports/pdf?file=` | `OrderReportServiceTest.convertToPdfRunsConverter` (skipped if `wkhtmltopdf` is absent) |

## Logic errors (SPEC §10)

No test exercises these paths, so the build stays green.

| ID | Location | file:line | Defect |
|---|---|---|---|
| L1 | `CustomerService.getContactEmail` | `service/CustomerService.java:67` | Null check inverted: dereferences `customer` when it is null |
| L2 | `OrderService.applyCoupon` | `service/OrderService.java:111` | `code == null && code.isEmpty()` should be `\|\|`: NPE when `code` is null |
| L3 | `InvoiceService.buildInvoice` | `service/InvoiceService.java:68` | `i <= lines.size()` is off by one: `lines.get` throws for every order |
| L4 | `ShipmentService.isExpress` | `service/ShipmentService.java:106` | Compares `String` with `==` instead of `.equals` |
| L5 | `ProductService.findCheapest` | `service/ProductService.java:53` | `findById(...).get()` without `isPresent()`, then a null check after dereferencing |
| L6 | `PaymentService.refund` | `service/PaymentService.java:44-48` | Null branch calls `getAmount().toPlainString()`, which NPEs when the amount is null |

## Reliability extras (SPEC §12 and §9 optional)

| Item | file:line | Description |
|---|---|---|
| Empty `catch` | `util/ReportFormatter.java:34` | `parseQuietly` swallows `NumberFormatException` |
| Integer money arithmetic | `util/PriceCalculator.java:39` | `unitCents * quantity / 100` in `lineCents` (used by `buildInvoice`) |
| Stream not closed | `service/AdminService.java:57` | `BufferedReader` in `readExport` is never closed |
| Hard-coded path | `service/AdminService.java:20` | `ARCHIVE_ROOT = "/var/shopflow/exports"` |
| Path traversal (optional, §9) | `service/AdminService.java:53` | `Paths.get(uploadDir, fileName)` with the client-supplied file name; reached from `api/AdminController.java:51` (`POST /api/admin/upload`) |

## Known deviations from SPEC

- Production LOC is about 2,700, below the ~3,800 target. The budget was not spent.
- Several non-hotspot methods (for example `OrderService.create`, about 31 lines) are longer than the 15-line guideline in §7. They are all still on the clean side of the hotspots.
- `OrderService.list` and `InvoiceService.listInvoices` take four parameters, because the D3 block needs `from`, `to`, `page`, and `size`.
- The `commons-text` dependency cannot be resolved from the SIG Nexus mirror. The build fails at dependency resolution until the mirror allows it.
