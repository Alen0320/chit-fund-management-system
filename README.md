# Chit Fund Management System

Spring Boot (backend) + React (frontend) + MySQL.

## 1. Database
```sql
CREATE DATABASE chitfund_db;
```
Tables are created automatically by Hibernate (`ddl-auto=update`).
Change the username/password in `backend/src/main/resources/application.properties`.

## 2. Backend (port 8080)
```bash
cd backend
mvn spring-boot:run
```

## 3. Frontend (port 5173)
```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 and log in with **admin / admin123**.

## REST endpoints
| Module | Base URL | Search |
|---|---|---|
| Login | `POST /api/auth/login` | - |
| Chit Groups | `/api/groups` | `?name=` |
| Members | `/api/members` | `?keyword=` |
| Enrollment | `/api/enrollments` | `?keyword=` |
| Auctions | `/api/auctions` | `?keyword=` |
| Collections | `/api/collections` | `?keyword=` |
| Dashboard | `GET /api/dashboard` | - |

Each CRUD module supports GET (list), GET /{id}, POST, PUT /{id}, DELETE /{id}.
