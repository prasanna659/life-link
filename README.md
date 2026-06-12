# LifeLink — Blood Donor Platform

Full-stack web application connecting blood donors with recipients and hospitals in India, with multi-layer encryption for sensitive medical data.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React, Tailwind CSS, Vite, Axios, React Hook Form, Recharts |
| Backend | Java 17, Spring Boot 3, Spring Security, JWT (RS256) |
| Database | MySQL 8 (H2 for local dev) |
| Encryption | AES-256-GCM (field-level), BCrypt (passwords), RSA-2048 (JWT) |

## Project Structure

```
blood-donor/
├── backend/          # Spring Boot API
├── frontend/         # React SPA
├── database/         # MySQL schema SQL
└── README.md
```

## Quick Start (Local Development)

### Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+

### Backend

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile uses:
- H2 in-memory database (auto-creates tables)
- Auto-generated RSA keys
- Pre-configured AES dev key
- Auto-verified registrations
- Default admin: `admin@lifelink.in` / `Admin@12345`

API runs at `http://localhost:8080`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

App runs at `http://localhost:5173` (proxies `/api` to backend)

## Environment Variables (Production)

| Variable | Description |
|----------|-------------|
| `DB_HOST` | MySQL host |
| `DB_PORT` | MySQL port (3306) |
| `DB_NAME` | Database name |
| `DB_USERNAME` | App DB user (SELECT/INSERT/UPDATE/DELETE only) |
| `DB_PASSWORD` | DB password |
| `JWT_PRIVATE_KEY` | RSA private key PEM |
| `JWT_PUBLIC_KEY` | RSA public key PEM |
| `AES_ENCRYPTION_KEY` | Base64-encoded 32-byte AES key |
| `MAIL_HOST` | SMTP host |
| `MAIL_PORT` | SMTP port |
| `MAIL_USERNAME` | SMTP username |
| `MAIL_PASSWORD` | SMTP password |
| `FRONTEND_URL` | Frontend origin for CORS |
| `SERVER_PORT` | Backend port (default 8080) |

Activate production profile: `SPRING_PROFILES_ACTIVE=prod`

## Database Setup (MySQL)

```bash
mysql -u root -p < database/schema.sql
```

Create application user with limited permissions:

```sql
CREATE USER 'lifelink_app'@'%' IDENTIFIED BY 'secure_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON lifelink.* TO 'lifelink_app'@'%';
FLUSH PRIVILEGES;
```

## Security Architecture

1. **BCrypt** — Passwords hashed (strength 12), never returned in API
2. **AES-256-GCM** — Phone, age, medical notes, notification messages encrypted at rest
3. **JWT RS256** — 15-min access tokens; refresh tokens in HttpOnly cookies (7 days)
4. **Data Masking** — Phone masked in responses; medical notes hidden from admin
5. **Audit Logs** — All sensitive actions logged with IP and timestamp
6. **Account Lockout** — 5 failed logins → 15-minute lock + email alert

## API Endpoints

See project specification for full endpoint list. Base path: `/api`

## Deployment

- **Frontend**: Vercel (`frontend/`, set `VITE_API_URL`)
- **Backend**: Railway/Render with `prod` profile and all env vars
- **Database**: Railway MySQL or PlanetScale

## User Roles

- **Donor** — Register, manage profile, respond to requests, view donation history
- **Recipient** — Post blood requests, track status
- **Admin** — Dashboard, manage donors/requests/inventory, view audit logs (no medical notes)

## License

MIT
