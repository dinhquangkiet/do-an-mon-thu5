# Runtime configuration

App reads email/AI secrets from `local.properties` (preferred for local dev) or environment variables.

Add these keys:

```properties
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SENDER_EMAIL=your_sender_email@gmail.com
SENDER_PASSWORD=your_app_password
SENDER_NAME=Travel App

OPENROUTER_API_KEY=sk-or-v1-xxxxxxxx
OPENROUTER_MODEL=google/gemini-2.0-flash-exp:free
```

Notes:
- For Gmail, use App Password (not account password).
- Keep `local.properties` private and never commit real secrets.
- If `OPENROUTER_MODEL` is empty, app uses `google/gemini-2.0-flash-exp:free`.
