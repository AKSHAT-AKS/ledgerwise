# Public Spring Boot demo

The demo profile starts the original application with an isolated in-memory H2 database and fictional records for six months. It disables the H2 console and denies every HTTP method other than GET/HEAD, and all paths except an explicit read-only allowlist. It is not an authenticated production finance application. Do not put personal information into the demo. Its database is reset on restart.

Run locally: mvn spring-boot:run -Dspring-boot.run.profiles=demo

Container: Dockerfile.vercel runs Maven verify before building the Java 21 runtime. The default public profile is demo. Use the normal application profile only on a private local machine.

Learning guide: examine DemoConfiguration, FinanceService, JPA repositories, MVC controllers and Thymeleaf templates. Compare BigDecimal calculations with the separately deployed browser sandbox. Discuss why serverless instances cannot reliably retain a shared H2 file, why a method allowlist is not full authentication, and what would be required for real users.

Verify /health, dashboard, reports, filtered CSV, and rejection of POST requests. The editable browser sandbox remains separate at https://ledgerwise-aks.vercel.app.
