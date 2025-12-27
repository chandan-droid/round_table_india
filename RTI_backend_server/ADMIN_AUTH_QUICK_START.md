# Quick Start Guide - Admin Authentication

## Setup

### 1. Admin Secret Key (Already Configured)
The secret key is set in `application.properties`:
```properties
admin.secret.key=RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION
```

**⚠️ IMPORTANT**: Change this key before deploying to production!

---

## API Endpoints

### 🔐 Admin Registration
**POST** `/api/auth/admin/register`

```json
{
  "username": "admin_user",
  "email": "admin@roundtableindia.com",
  "phoneNumber": "9876543210",
  "password": "SecurePass123",
  "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION",
  "role": "ADMIN"
}
```

**Available Roles**: `ADMIN`, `EVENT_ADMIN`, `STAFF`

---

### 🔑 Admin Login
**POST** `/api/auth/admin/login`

```json
{
  "email": "admin@roundtableindia.com",
  "password": "SecurePass123",
  "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION"
}
```

**Response**:
```json
{
  "success": true,
  "message": "Admin login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "admin_user",
    "email": "admin@roundtableindia.com",
    "role": "ADMIN",
    "expiresIn": 86400000
  }
}
```

---

## Regular User Endpoints (No Secret Key Required)

### 👤 User Registration
**POST** `/api/auth/register`

```json
{
  "username": "regular_user",
  "email": "user@example.com",
  "phoneNumber": "9876543210",
  "password": "UserPass123",
  "role": "USER"
}
```

### 🔓 User Login
**POST** `/api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "UserPass123"
}
```

---

## Key Differences

| Feature | Admin Auth | Regular User Auth |
|---------|-----------|-------------------|
| **Endpoint** | `/api/auth/admin/*` | `/api/auth/*` |
| **Secret Key** | ✅ Required | ❌ Not Required |
| **Allowed Roles** | ADMIN, EVENT_ADMIN, STAFF | USER (default) |
| **Verification** | Secret key + credentials + role check | Credentials only |

---

## Security Features ✨

1. **Secret Key Verification**: Admin endpoints require matching secret key
2. **Role Validation**: Only admin roles (ADMIN, EVENT_ADMIN, STAFF) can login via admin endpoint
3. **Separate Authentication Flow**: Complete isolation from regular user auth
4. **Environment Variable Support**: Secret key can be moved to environment variables

---

## Testing with cURL

**Register Admin**:
```bash
curl -X POST http://localhost:8080/api/auth/admin/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test_admin",
    "email": "admin@test.com",
    "phoneNumber": "9876543210",
    "password": "Admin123",
    "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION",
    "role": "ADMIN"
  }'
```

**Admin Login**:
```bash
curl -X POST http://localhost:8080/api/auth/admin/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "Admin123",
    "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION"
  }'
```

---

## Common Error Messages

- ❌ `"Invalid admin secret key"` → Secret key doesn't match
- ❌ `"Email already registered"` → Email is already in use
- ❌ `"Access denied. Admin privileges required."` → User doesn't have admin role
- ❌ `"Invalid email or password"` → Wrong credentials

---

## Production Checklist ✅

Before deploying:
- [ ] Change `admin.secret.key` to a unique, strong value
- [ ] Use environment variables instead of hardcoding
- [ ] Enable HTTPS
- [ ] Configure proper CORS (remove `origins = "*"`)
- [ ] Add rate limiting on auth endpoints
- [ ] Set up monitoring for failed login attempts

---

## Files Created/Modified

### ✅ New Files:
1. `AdminRegisterRequestDTO.java` - Admin registration DTO
2. `AdminLoginRequestDTO.java` - Admin login DTO
3. `AdminAuthController.java` - Admin auth endpoints
4. `ADMIN_AUTH_DOCUMENTATION.md` - Full documentation

### 🔧 Modified Files:
1. `application.properties` - Added admin secret key
2. `AuthService.java` - Added admin auth methods

---

For complete documentation, see `ADMIN_AUTH_DOCUMENTATION.md`

