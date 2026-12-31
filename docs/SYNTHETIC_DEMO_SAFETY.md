# Synthetic demo safety contract

LedgerWise is a local-first finance tracker. Its current application does not implement authentication or per-user data isolation, so the normal application must not be exposed as a shared public finance service.

This contract defines the minimum boundary for any portfolio-only hosted demonstration. It is a set of requirements, not a claim that the current application already enforces them.

## Data boundary

- Use generated, obviously fictional names, descriptions, dates, amounts, and categories only.
- Never import bank exports, real statements, contact details, credentials, or copied personal records.
- Label the interface and exported files as synthetic demonstration data.
- Do not imply that balances or reports represent a real account.

## Read-only boundary

- Public demo routes should expose only a fixed, pre-seeded synthetic dataset.
- Reject all state-changing HTTP methods at the server boundary; hiding form controls is not access control.
- Do not provide registration, login, profile editing, transaction creation, update, or deletion in the public demo.
- Verify rejection for each write route with integration tests, including direct requests that bypass the browser UI.

## Browser and response protections

- Apply security headers to successful responses and error responses alike.
- Disable shared caching for any response that could contain user-specific or demo state.
- Keep CSRF protection enabled if any browser-accessible state-changing route exists; a read-only demo should not need to exempt write routes.
- Test unknown routes and unsupported methods, not just the happy-path dashboard.
- Do not persist profile, transaction, or report data in browser cookies, local storage, or session storage; the demo must remain a fixed synthetic view rather than becoming a client-side personal-data store.
- Do not register service-worker or offline caches for demo responses unless their contents, invalidation, and lifetime are explicitly reviewed; stale cached reports must not survive a demo reset.

## Deployment gate

A hosted demo is not ready until all of the following are true:

1. The demo profile is explicitly selected and cannot silently fall back to the normal writable application.
2. The dataset is generated and immutable for the lifetime of the demo instance.
3. Server-side tests prove writes are rejected and reads return only synthetic data.
4. Browser smoke tests verify the visible demo label, reports, and CSV export.
5. Browser tests confirm no profile or report data is persisted in cookies, local storage, or session storage.
6. The deployed commit SHA is recorded and the public runtime is checked after deployment.
7. No production secrets or real financial records are present in repository files, build logs, or deployment configuration.

If any item is unmet, keep the application local/private rather than presenting it as a safe public finance demo.
