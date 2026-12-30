# Demo security boundaries

The public demo uses synthetic data only. It is read-only: transaction writes are rejected, and unknown routes are denied. Rejected responses must retain `Cache-Control: no-store`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, and `Referrer-Policy: no-referrer` so error paths do not weaken browser protections.

Do not place credentials, real customer records, or production financial data in the demo. Any profile examples must be clearly synthetic and must not be interpreted as account statements.