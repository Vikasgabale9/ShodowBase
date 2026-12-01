# ShadowBase authentication setup

## API flow

1. `POST /api/auth/register` with `{ "email": "you@example.com", "password": "at-least-8-characters" }` creates an unverified account and sends a 6-digit OTP.
2. `POST /api/auth/verify-email` with `{ "email": "you@example.com", "otp": "123456" }` verifies the email and returns an access token.
3. `POST /api/auth/login` with `{ "email": "you@example.com", "password": "..." }` returns a JWT for verified accounts.
4. `POST /api/auth/forgot-password` with `{ "email": "you@example.com" }` sends a reset OTP when the account exists (the response intentionally does not disclose account existence).
5. `POST /api/auth/reset-password` with `{ "email": "you@example.com", "otp": "123456", "newPassword": "new-password" }` changes the password.
6. `POST /api/auth/resend-otp?email=you@example.com` resends a registration OTP.

Protected API requests must include `Authorization: Bearer <accessToken>`. Tokens currently expire after 24 hours by default; there is no refresh-token endpoint in this version.

## Backend environment

Set these environment variables in the backend Run Configuration. Do not commit real credentials.

- `JWT_SECRET`: random secret of at least 32 bytes. Generate one in PowerShell with: `[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))` (use the generated value as the secret).
- `JWT_EXPIRATION_MS`: defaults to `86400000` (24 hours).
- `MAIL_HOST`, `MAIL_PORT` (usually 587), `MAIL_USERNAME`, `MAIL_PASSWORD`.
- `MAIL_SMTP_AUTH=true`, `MAIL_SMTP_STARTTLS=true`.

Example for a normal authenticated SMTP account: host `smtp.gmail.com`, port `587`, username your mailbox address, password an app password (not your normal mailbox password). Ensure the sender address is permitted by the SMTP provider.

The local fallback JWT secret is for development only. Replace it before deployment. OTP values are stored as SHA-256 hashes, expire after five minutes, are single-use, and are limited to five verification attempts.

## Important current limitations

- Authentication middleware requires a valid Bearer JWT for `/api/**` except `/api/auth/**`; however, fine-grained per-user ownership checks across every sandbox/data-source/metrics endpoint have not yet been completed. Do not expose this build as a multi-tenant production service until those checks are implemented and tested.
- SMTP delivery and the complete auth flow require real SMTP credentials and have not been runtime-tested in this environment.
- The existing Replayer's event model is not yet compatible with Debezium's CDC envelope. It also does not yet safely map a sandbox ID to an isolated database. Do not connect it to a real database until that adapter and sandbox routing are implemented.
