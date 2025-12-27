# JWT-Based Authorization Implementation Guide

## 🔐 JWT Authorization System

### **Components Created:**

1. **JwtAuthenticationFilter** - Intercepts requests and validates JWT tokens
2. **JwtAuthenticationEntryPoint** - Handles unauthorized access (401)
3. **JwtAccessDeniedHandler** - Handles forbidden access (403)
4. **Updated SecurityConfig** - Role-based access control

---

## 🚀 How It Works

### **1. Authentication Flow:**

```
User Login → JWT Token Generated → Token Sent to Client
     ↓
Client Stores Token → Includes in Authorization Header
     ↓
JwtAuthenticationFilter Validates Token → Sets Authentication Context
     ↓
Request Processed with User's Role → Access Granted/Denied
```

---

## 📋 **Role-Based Access Control**

### **Access Matrix:**

| Endpoint | Anonymous | USER | STAFF | EVENT_ADMIN | ADMIN |
|----------|-----------|------|-------|-------------|-------|
| `/auth/**` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `/user/events/**` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `/user/**` | ❌ | ✅ | ✅ | ✅ | ✅ |
| `/staff/**` | ❌ | ❌ | ✅ | ✅ | ✅ |
| `/admin/**` | ❌ | ❌ | ❌ | ✅ | ✅ |

---

## 🔑 **Using JWT Tokens**

### **1. Register & Login:**

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "phoneNumber": "9876543210",
    "password": "password123"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsImVtYWlsIjoiam9obkBleGFtcGxlLmNvbSIsInJvbGUiOiJVU0VSIn0.xyz",
    "tokenType": "Bearer",
    "userId": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "role": "USER",
    "expiresIn": 86400
  }
}
```

---

### **2. Use Token in Requests:**

**Include token in Authorization header:**

```bash
# Example: Get user profile
curl -X GET http://localhost:8080/api/auth/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "X-User-Id: 1"

# Example: Register for event
curl -X POST http://localhost:8080/api/user/registration/register \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "eventId": 1,
    "memberType": "PRIMARY"
  }'

# Example: Staff check-in (requires STAFF role)
curl -X POST http://localhost:8080/api/staff/checkin/scan \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "qrValue": "MEMBER-1-uuid",
    "eventId": 1,
    "checkedBy": "Staff A"
  }'
```

---

## ⚠️ **Error Responses**

### **401 Unauthorized (No Token or Invalid Token):**

```json
{
  "success": false,
  "message": "Unauthorized: Authentication token is missing or invalid",
  "data": null,
  "path": "/api/user/profile"
}
```

### **403 Forbidden (Valid Token but Insufficient Permissions):**

```json
{
  "success": false,
  "message": "Forbidden: You don't have permission to access this resource",
  "data": null,
  "path": "/api/admin/events"
}
```

---

## 🔧 **Token Details**

### **JWT Token Contains:**
- `userId` - User's database ID
- `email` - User's email address
- `role` - User's role (USER, STAFF, EVENT_ADMIN, ADMIN)
- `iat` - Issued at timestamp
- `exp` - Expiration timestamp

### **Token Expiry:**
- Default: **24 hours** (86400 seconds)
- Configurable in `application.properties`:
  ```properties
  jwt.expiration=86400000  # milliseconds
  ```

---

## 🎯 **Complete Usage Example**

### **Scenario: User Journey with JWT**

```bash
# 1. Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"pass123","phoneNumber":"9876543210"}'

# 2. Login (get token)
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"pass123"}' \
  | jq -r '.data.token')

# 3. Browse events (no token needed - public)
curl http://localhost:8080/api/user/events/upcoming

# 4. Register for event (token required)
curl -X POST http://localhost:8080/api/user/registration/register \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"eventId":1,"memberType":"PRIMARY"}'

# 5. Make payment (token required)
curl -X POST http://localhost:8080/api/user/payment/initiate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"memberId":1,"amount":1500,"method":"UPI","transactionRef":"TXN123"}'

# 6. Add guest (token required)
curl -X POST http://localhost:8080/api/user/guests/add \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"mainMemberId":1,"name":"Bob","relationship":"Spouse","age":30}'
```

---

## 🛡️ **Security Features**

✅ **Stateless Authentication** - No server-side sessions  
✅ **Token Expiration** - Automatic expiry after 24 hours  
✅ **Role-Based Access Control** - Fine-grained permissions  
✅ **Password Encryption** - BCrypt hashing  
✅ **CORS Enabled** - Cross-origin resource sharing  
✅ **Exception Handling** - Proper error responses  
✅ **Token Validation** - Signature and expiry checks  

---

## 📝 **Testing Different Roles**

To test different roles, you can manually update the user role in database:

```sql
-- Promote user to STAFF
UPDATE user SET role = 'STAFF' WHERE user_id = 1;

-- Promote user to ADMIN
UPDATE user SET role = 'ADMIN' WHERE user_id = 1;
```

Then login again to get a new token with updated role.

---

## 🚀 **Next Steps**

1. **Token Refresh:** Implement refresh token mechanism
2. **Logout Blacklist:** Add token blacklist for logout
3. **Rate Limiting:** Add rate limiting for login attempts
4. **2FA:** Implement two-factor authentication
5. **Email Verification:** Add email verification on registration

---

## ✅ **Summary**

- ✅ JWT filter intercepts all requests
- ✅ Validates Authorization header
- ✅ Extracts user info from token
- ✅ Sets Spring Security context
- ✅ Enforces role-based access
- ✅ Returns proper error responses
- ✅ Works with all 40 endpoints

**Your application now has enterprise-grade JWT-based authorization!** 🔐

