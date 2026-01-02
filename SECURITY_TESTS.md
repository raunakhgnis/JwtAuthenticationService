# Security Verification Tests

This document provides step-by-step tests to verify the security implementation.

## Pre-requisites

1. All services running (use `start-all.bat` or `start-all.sh`)
2. curl or Postman for API testing

---

## Test 1: Successful Login Flow

### 1.1 Admin Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@app.com","password":"admin123"}'
```

**Expected:** JWT token with `role: "ADMIN"`

### 1.2 Student Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"student@app.com","password":"student123"}'
```

**Expected:** JWT token with `role: "STUDENT"`

### 1.3 Faculty Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"faculty@app.com","password":"faculty123"}'
```

**Expected:** JWT token with `role: "FACULTY"`

---

## Test 2: Invalid Credentials (401)

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@app.com","password":"wrongpassword"}'
```

**Expected:** `401 Unauthorized` with error message

---

## Test 3: Role-Based Access Control

### 3.1 Admin accessing Admin Dashboard ✅
```bash
# Replace TOKEN with actual JWT from admin login
curl -X GET http://localhost:8080/admin/dashboard \
  -H "Authorization: Bearer TOKEN"
```

**Expected:** `200 OK` with admin dashboard data

### 3.2 Student trying Admin Dashboard ❌
```bash
# Replace TOKEN with JWT from student login
curl -X GET http://localhost:8080/admin/dashboard \
  -H "Authorization: Bearer TOKEN"
```

**Expected:** `403 Forbidden`

### 3.3 Faculty trying Student Dashboard ❌
```bash
# Replace TOKEN with JWT from faculty login
curl -X GET http://localhost:8080/student/dashboard \
  -H "Authorization: Bearer TOKEN"
```

**Expected:** `403 Forbidden`

---

## Test 4: Missing/Invalid JWT (401)

### 4.1 No Authorization Header
```bash
curl -X GET http://localhost:8080/admin/dashboard
```

**Expected:** `401 Unauthorized`

### 4.2 Invalid Token
```bash
curl -X GET http://localhost:8080/admin/dashboard \
  -H "Authorization: Bearer invalid.token.here"
```

**Expected:** `401 Unauthorized`

### 4.3 Tampered Token
```bash
# Take a valid token and modify a character
curl -X GET http://localhost:8080/admin/dashboard \
  -H "Authorization: Bearer eyJhbGciOiJSUzI1NiJ9.TAMPERED.signature"
```

**Expected:** `401 Unauthorized`

---

## Test 5: Token Expiry

1. Login and get a token
2. Wait for token to expire (default 1 hour)
3. Try to access dashboard with expired token

**Expected:** `401 Unauthorized` and frontend auto-logout

---

## Test 6: Frontend Verification

### 6.1 Login Flow
1. Open http://localhost:5173
2. Login with `admin@app.com` / `admin123`
3. Verify redirect to Admin Dashboard
4. Verify welcome message: "Welcome ADMIN – System Control Panel"

### 6.2 Role-Based Routing
1. Login as `student@app.com` / `student123`
2. Verify redirect to Student Dashboard
3. Try navigating to `/admin/dashboard` manually
4. Verify redirect to Unauthorized page

### 6.3 Logout
1. Click Logout button
2. Verify redirect to Login page
3. Try accessing dashboard URL directly
4. Verify redirect to Login page

---

## Test 7: JWT Claims Verification

Decode a JWT token at https://jwt.io and verify:

```json
{
  "sub": "user-001",
  "role": "ADMIN",
  "scope": "ui api",
  "email": "admin@app.com",
  "iat": 1234567890,
  "exp": 1234571490
}
```

**Check:**
- ✅ Algorithm is RS256 (RSA)
- ✅ Role claim present
- ✅ Expiration set correctly
- ✅ Subject is user ID

---

## Test 8: mTLS Verification (Production Mode)

### Enable mTLS
1. Generate certificates: `cd certs && generate-certs.bat`
2. Start services without `-dev` profile
3. Verify HTTPS connections

### Test without valid certificate
```bash
curl -k https://localhost:8080/auth/health
```

**Expected:** Connection refused or SSL handshake failure

### Test with valid certificate
```bash
curl --cert gateway.crt --key gateway.key \
     --cacert ca.crt \
     https://localhost:8080/auth/health
```

**Expected:** `200 OK`

---

## Security Checklist

| Security Requirement | Status | Notes |
|---------------------|--------|-------|
| JWT signed with RSA-256 | ✅ | Private key in Auth Service only |
| Role claim in JWT | ✅ | ADMIN, STUDENT, FACULTY |
| Token in memory only | ✅ | React Context, not localStorage |
| No cookies for JWT | ✅ | Authorization header only |
| Role enforcement at Gateway | ✅ | JwtAuthenticationFilter |
| Role enforcement at Service | ✅ | @PreAuthorize annotations |
| mTLS between services | ✅ | Separate keystores per service |
| Token expiry handling | ✅ | Auto-logout on expiry |
| Invalid token rejection | ✅ | 401 response |
| Wrong role rejection | ✅ | 403 response |

---

## Threat Model Summary

| Threat | Mitigation |
|--------|------------|
| Token theft from browser | Memory-only storage, short expiry |
| Token replay | Expiration, scope limitation |
| Token tampering | RSA signature verification |
| Service impersonation | mTLS with unique certificates |
| Privilege escalation | Role check at Gateway + Service |
| Man-in-the-middle | TLS/mTLS encryption |
