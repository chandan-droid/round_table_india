# Admin Authentication System Documentation

## Overview
This document describes the secure admin authentication system with secret key verification implemented in the RTI Backend Server.

## Security Features
- **Secret Key Verification**: All admin registration and login requests require a secret key
- **Environment Variable**: Admin secret key is stored in `application.properties` (can be moved to environment variables)
- **Role-Based Access**: Only users with ADMIN, EVENT_ADMIN, or STAFF roles can login via admin endpoint
- **Separate Endpoints**: Admin auth is completely separate from regular user auth

## Environment Configuration

### application.properties
```properties
# Admin Secret Key Configuration
admin.secret.key=RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION
```

**IMPORTANT**: Change this key in production! You can also use environment variables:

### Using Environment Variables (Recommended for Production)
```properties
admin.secret.key=${ADMIN_SECRET_KEY:default_dev_key}
```

Then set the environment variable:
```bash
# Windows
set ADMIN_SECRET_KEY=your_secure_key_here

# Linux/Mac
export ADMIN_SECRET_KEY=your_secure_key_here
```

## API Endpoints

### 1. Admin Registration
**Endpoint**: `POST /api/auth/admin/register`

**Request Body**:
```json
{
  "username": "admin_user",
  "email": "admin@roundtableindia.com",
  "phoneNumber": "9876543210",
  "password": "SecureAdminPass123",
  "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION",
  "role": "ADMIN"
}
```

**Available Roles**:
- `ADMIN` - Full system administrator
- `EVENT_ADMIN` - Event management admin
- `STAFF` - Staff member

**Success Response** (201 Created):
```json
{
  "success": true,
  "message": "Admin registration successful",
  "data": {
    "userId": 1,
    "username": "admin_user",
    "email": "admin@roundtableindia.com",
    "role": "ADMIN",
    "message": "Admin registered successfully"
  },
  "timestamp": "2025-12-26T10:30:00"
}
```

**Error Response** (400 Bad Request):
```json
{
  "success": false,
  "message": "Invalid admin secret key",
  "data": null,
  "timestamp": "2025-12-26T10:30:00"
}
```

### 2. Admin Login
**Endpoint**: `POST /api/auth/admin/login`

**Request Body**:
```json
{
  "email": "admin@roundtableindia.com",
  "password": "SecureAdminPass123",
  "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION"
}
```

**Success Response** (200 OK):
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
  },
  "timestamp": "2025-12-26T10:30:00"
}
```

**Error Responses**:

Invalid Secret Key (400 Bad Request):
```json
{
  "success": false,
  "message": "Invalid admin secret key",
  "data": null,
  "timestamp": "2025-12-26T10:30:00"
}
```

Invalid Credentials (401 Unauthorized):
```json
{
  "success": false,
  "message": "Invalid email or password",
  "data": null,
  "timestamp": "2025-12-26T10:30:00"
}
```

Insufficient Privileges (401 Unauthorized):
```json
{
  "success": false,
  "message": "Access denied. Admin privileges required.",
  "data": null,
  "timestamp": "2025-12-26T10:30:00"
}
```

### 3. Admin Logout
**Endpoint**: `POST /api/auth/admin/logout`

**Headers**:
```
Authorization: Bearer <jwt_token>
```

**Success Response** (200 OK):
```json
{
  "success": true,
  "message": "Admin logout successful",
  "data": null,
  "timestamp": "2025-12-26T10:30:00"
}
```

## Regular User Authentication

Regular users continue to use the standard endpoints **without** secret key:

### User Registration
**Endpoint**: `POST /api/auth/register`

**Request Body**:
```json
{
  "username": "regular_user",
  "email": "user@example.com",
  "phoneNumber": "9876543210",
  "password": "UserPass123",
  "role": "USER"
}
```

### User Login
**Endpoint**: `POST /api/auth/login`

**Request Body**:
```json
{
  "email": "user@example.com",
  "password": "UserPass123"
}
```

## Security Best Practices

### 1. Secret Key Management
- **Development**: Use the default key in `application.properties`
- **Production**: 
  - Use environment variables
  - Never commit the actual production key to Git
  - Rotate keys periodically
  - Use a strong, randomly generated key (minimum 32 characters)

### 2. Generate Secure Secret Key
```bash
# Using OpenSSL
openssl rand -base64 32

# Using Python
python -c "import secrets; print(secrets.token_urlsafe(32))"
```

### 3. Role-Based Access Control
- Admin login endpoint verifies role before issuing token
- Only ADMIN, EVENT_ADMIN, and STAFF roles can login via admin endpoint
- Regular USERs must use standard login endpoint

### 4. Password Requirements
- Minimum 6 characters (enforce stronger requirements in production)
- Email validation enforced
- Phone number must be 10 digits

## Testing the Implementation

### Using cURL

**Register Admin**:
```bash
curl -X POST http://localhost:8080/api/auth/admin/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_test",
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

### Using Postman

1. **Create a new request**
2. **Set method**: POST
3. **Set URL**: `http://localhost:8080/api/auth/admin/register`
4. **Headers**: 
   - Content-Type: application/json
5. **Body** (raw JSON):
```json
{
  "username": "admin_test",
  "email": "admin@test.com",
  "phoneNumber": "9876543210",
  "password": "Admin123",
  "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION",
  "role": "ADMIN"
}
```

## Error Handling

All errors return consistent format:
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": "2025-12-26T10:30:00"
}
```

### Common Error Messages:
- `"Invalid admin secret key"` - Secret key doesn't match
- `"Email already registered"` - Email is already in use
- `"Username already taken"` - Username is already in use
- `"Invalid email or password"` - Wrong credentials
- `"Access denied. Admin privileges required."` - User doesn't have admin role
- `"Account is inactive. Please contact administrator."` - Account is disabled

## Migration from Old System

If you have existing admins in the database:

1. They can continue to use the regular `/api/auth/login` endpoint
2. To use the new admin endpoint, they need the secret key
3. No database changes required - the system uses existing User table

## Files Modified/Created

### Created Files:
1. `AdminRegisterRequestDTO.java` - DTO for admin registration
2. `AdminLoginRequestDTO.java` - DTO for admin login
3. `AdminAuthController.java` - Controller with admin auth endpoints

### Modified Files:
1. `application.properties` - Added admin.secret.key
2. `AuthService.java` - Added registerAdmin() and loginAdmin() methods

### No Changes Required:
- User entity (uses existing role field)
- JWT service (same token generation)
- Security configuration (same authentication flow)

## Production Deployment Checklist

- [ ] Change `admin.secret.key` to a strong, unique value
- [ ] Move secret key to environment variable
- [ ] Implement key rotation strategy
- [ ] Set up monitoring for failed admin login attempts
- [ ] Review and strengthen password requirements
- [ ] Enable HTTPS in production
- [ ] Set up rate limiting on auth endpoints
- [ ] Configure CORS properly (remove `origins = "*"`)
- [ ] Add logging for admin authentication events
- [ ] Implement account lockout after failed attempts

## Support

For issues or questions, contact the development team.

