# FinBridge — Spring Boot Backend

## Stack
- Spring Boot 3.2.5
- Spring Data JPA + Hibernate
- Spring Security (stateless JWT)
- Supabase PostgreSQL
- Supabase Auth (JWT verification)
- Flyway (auto schema migration on startup)

## Setup

### 1. Fill in your Supabase credentials in `src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:postgresql://db.YOUR_PROJECT_REF.supabase.co:5432/postgres
    username: postgres
    password: YOUR_DB_PASSWORD

supabase:
  url: https://YOUR_PROJECT_REF.supabase.co
  anon-key: YOUR_ANON_KEY
  jwt-secret: YOUR_JWT_SECRET   # Supabase Dashboard → Settings → API → JWT Secret
```

### 2. Run
```bash
./mvnw spring-boot:run
```
Runs on: http://localhost:5000

## Auth Flow
```
React → Supabase Auth login → JWT token
     → Spring Boot API (Authorization: Bearer <token>)
     → JwtAuthFilter verifies token using Supabase JWT secret
     → Loads user from DB by supabase_id
     → Request proceeds
```

## API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | /api/health | Health check (public) |
| GET | /api/auth/me | Current user |
| POST | /api/auth/register | Register user after Supabase signup |
| GET | /api/auth/consultants | List consultants |
| GET | /api/auth/users | All users (admin only) |
| POST | /api/leads/capture | Public lead capture form |
| GET | /api/leads | All leads |
| POST | /api/leads | Create lead |
| PATCH | /api/leads/:id | Update lead |
| POST | /api/leads/:id/notes | Add note to lead |
| POST | /api/leads/:id/convert | Convert lead to client |
| GET | /api/leads/stats | Pipeline stats |
| GET | /api/proposals | Get proposals |
| POST | /api/proposals | Create proposal |
| PATCH | /api/proposals/:id | Update proposal |
| PATCH | /api/proposals/:id/decision | Client approve/reject |
| GET | /api/loans | Get loans |
| POST | /api/loans | Create loan |
| PATCH | /api/loans/:id | Update loan |
| DELETE | /api/loans/:id | Soft delete loan |
| GET | /api/investments | Get investments |
| POST | /api/investments | Create investment |
| PATCH | /api/investments/:id | Update investment |
| DELETE | /api/investments/:id | Soft delete investment |
| GET | /api/consultations | Get consultations |
| POST | /api/consultations | Book consultation |
| PATCH | /api/consultations/:id | Update consultation |
| GET | /api/notifications | Get notifications |
| GET | /api/notifications/unread-count | Unread count |
| PATCH | /api/notifications/:id/read | Mark one read |
| PATCH | /api/notifications/read-all | Mark all read |
| GET | /api/financial-profile | Get financial profile |
| POST | /api/financial-profile | Create/update profile |
| GET | /api/dashboard | Dashboard stats |
