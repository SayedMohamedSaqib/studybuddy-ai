# StudyBuddy AI

An AI-powered learning companion for school students: an AI tutor that explains instead of just answering, timed mock tests, study materials and homework, with separate student, teacher and admin views.

## Tech stack

| Part | Tech |
| --- | --- |
| Backend | Java 25, Spring Boot 4.1, Spring Security (JWT), Spring Data JPA, Flyway, Spring AI |
| Database | PostgreSQL (Docker locally, Supabase in production) |
| Frontend | React, Vite, TypeScript, Tailwind CSS, shadcn/ui, TanStack Query |
| Hosting | Render (API), Netlify (web), Supabase (database + file storage) |
| CI | GitHub Actions |

## Repository layout

```
backend/    Spring Boot API (Maven)
frontend/   React web app (Vite)
docs/       HLD, LLD, decision records
.github/    CI workflows
docker-compose.yml   local Postgres
```

## Run locally (Windows 11 / macOS / Linux)

Prerequisites: Java 25, Node 24 LTS, Docker Desktop (WSL 2 backend on Windows), Git.

```bash
# 1. Database
docker compose up -d

# 2. API  -> http://localhost:8080/actuator/health
cd backend
./mvnw spring-boot:run          # Windows PowerShell: .\mvnw.cmd spring-boot:run

# 3. Web  -> http://localhost:5173
cd frontend
npm install
npm run dev
```

Copy `.env.example` to `.env` and fill in values as features need them (JWT secret, AI key).

## Development workflow

- `main` is always deployable; work happens on short branches (`feat/...`, `fix/...`, `chore/...`).
- Commits follow [Conventional Commits](https://www.conventionalcommits.org): `feat(homework): teacher can grade submissions`.
- Every change goes through a pull request; CI must be green before merging.
- Database changes only through new Flyway files in `backend/src/main/resources/db/migration`.

## Documentation

- High-level design: see `docs/`
- Low-level design: see `docs/`
