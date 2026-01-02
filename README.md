# 🔐 Role-Based Authentication System with JWT + mTLS

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              SECURITY MODEL                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│  JWT (WHO) - User Identity          │  mTLS (WHAT) - Service Identity       │
│  • Issued by Auth Service           │  • Each service has unique cert       │
│  • RSA-256 signed                   │  • Internal CA trust chain            │
│  • Contains role claim              │  • Gateway ↔ Services only            │
│  • Stored in memory (React state)   │  • Mutual authentication              │
└─────────────────────────────────────────────────────────────────────────────┘

                                    ┌──────────────┐
                                    │   React UI   │
                                    │  (Vite)      │
                                    └──────┬───────┘
                                           │ JWT in Header
                                           ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                           API GATEWAY (Port 8080)                            │
│  • Validates JWT                    • Extracts user role                     │
│  • Routes to services               • Blocks unauthorized roles              │
└─────────────────┬────────────────────────────┬───────────────────────────────┘
                  │ mTLS                       │ mTLS
                  ▼                            ▼
    ┌─────────────────────┐      ┌─────────────────────────┐
    │   AUTH SERVICE      │      │   DASHBOARD SERVICE     │
    │   (Port 8081)       │      │   (Port 8082)           │
    │                     │      │                         │
    │ • /auth/login       │      │ • /admin/dashboard      │
    │ • Issues JWT        │      │ • /student/dashboard    │
    │ • RSA signing       │      │ • /faculty/dashboard    │
    └──────────┬──────────┘      └────────────┬────────────┘
               │                              │
               └──────────────┬───────────────┘
                              ▼
                    ┌──────────────────┐
                    │ SERVICE DISCOVERY│
                    │ EUREKA (8761)    │
                    └──────────────────┘

## Roles & Sample Users

| Email              | Password  | Role    | Dashboard Access            |
|--------------------|-----------|---------|------------------------------|
| admin@app.com      | admin123  | ADMIN   | System Control Panel         |
| student@app.com    | student123| STUDENT | Course Overview              |
| faculty@app.com    | faculty123| FACULTY | Teaching Dashboard           |

## Authentication Flow

1. User submits credentials via React Login
2. Auth Service validates → Issues JWT with role claim
3. Frontend stores JWT in React Context (memory only)
4. Frontend decodes JWT → Routes to correct dashboard
5. API Gateway validates JWT on each request
6. Gateway forwards request to Dashboard Service via mTLS
7. Dashboard Service enforces role-based access
8. User sees their role-specific dashboard

## Quick Start

### 1. Generate Certificates (Run once)
```bash
cd certs
./generate-certs.sh   # Linux/Mac
generate-certs.bat    # Windows
```

### 2. Start Services (In order)
```bash
# Terminal 1 - Service Discovery
cd discovery-service && mvn spring-boot:run

# Terminal 2 - Auth Service
cd auth-service && mvn spring-boot:run

# Terminal 3 - Dashboard Service
cd dashboard-service && mvn spring-boot:run

# Terminal 4 - API Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 5 - Frontend
cd frontend && npm install && npm run dev
```

### 3. Test the System
- Open http://localhost:5173
- Login with any sample user
- Verify correct dashboard loads
- Try accessing wrong dashboard → 403

## Security Proof Points

| Test Case                          | Expected Result                    |
|------------------------------------|------------------------------------|
| Login as admin@app.com             | Redirects to Admin Dashboard       |
| Login as student@app.com           | Redirects to Student Dashboard     |
| STUDENT tries /admin/dashboard     | 403 Forbidden                      |
| Expired JWT                        | Auto logout                        |
| Service without valid cert         | Connection refused                 |
| Tampered JWT                       | 401 Unauthorized                   |

## Project Structure

```
loginWithJWTAuthentication/
├── discovery-service/     # Eureka Server
├── auth-service/          # JWT issuance
├── dashboard-service/     # Role-protected endpoints
├── api-gateway/           # JWT validation + mTLS routing
├── frontend/              # React + Vite
├── certs/                 # SSL certificates
└── README.md
```
