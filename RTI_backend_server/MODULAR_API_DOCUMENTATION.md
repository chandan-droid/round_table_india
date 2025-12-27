# RTI Event Management System - Modular API Documentation

## 🔐 AUTHENTICATION MODULE (`/api/auth`)

### Features:
- User Registration with Email/Password
- Login with JWT Token
- Password Management
- Profile Management

---

### 1. Register New User
```http
POST /api/auth/register
```

**Request Body:**
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "phoneNumber": "9876543210",
  "password": "password123"
}
```

**Success Response (201):**
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "userId": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "role": "USER",
    "message": "Registration successful. Please login to continue."
  }
}
```

---

### 2. Login
```http
POST /api/auth/login
```

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Success Response (200):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "userId": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "role": "USER",
    "expiresIn": 86400
  }
}
```

**Store the token and use it in subsequent requests:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

### 3. Get Current User Profile
```http
GET /api/auth/profile
Headers: X-User-Id: 1
```

**Response:**
```json
{
  "success": true,
  "data": {
    "userId": 1,
    "username": "johndoe",
    "email": "john@example.com",
    "phoneNumber": "9876543210",
    "role": "USER",
    "status": "ACTIVE",
    "createdAt": "2025-12-19T10:00:00",
    "updatedAt": "2025-12-19T10:00:00"
  }
}
```

---

### 4. Update Profile
```http
PUT /api/auth/profile
Headers: X-User-Id: 1
```

**Request Body:**
```json
{
  "username": "johnupdated",
  "phoneNumber": "9999999999"
}
```

---

### 5. Change Password
```http
POST /api/auth/change-password
Headers: X-User-Id: 1
```

**Request Body:**
```json
{
  "currentPassword": "password123",
  "newPassword": "newpassword456"
}
```

---

### 6. Forgot Password
```http
POST /api/auth/forgot-password
```

**Request Body:**
```json
{
  "email": "john@example.com"
}
```

---

### 7. Logout
```http
POST /api/auth/logout
```
(Client-side removes the JWT token)

---

## 👤 USER MODULE

### Event Module (`/api/user/events`)
- `GET /upcoming` - Browse upcoming events
- `GET /` - All events
- `GET /{eventId}` - Event details

### Registration Module (`/api/user/registration`)
- `POST /register` - Register for event
- `GET /profile/{memberId}` - Get profile with QR
- `GET /my-registrations/{userId}` - All registrations

### Guest Module (`/api/user/guests`)
- `POST /add` - Add family member/guest
- `GET /{memberId}` - View all guests

### Payment Module (`/api/user/payment`)
- `POST /initiate` - Start payment
- `GET /{memberId}` - Payment status

### Notification Module (`/api/user/notifications`)
- `GET /{memberId}` - View notifications

---

## 👨‍💼 STAFF MODULE

### Check-In Module (`/api/staff/checkin`)
- `POST /scan` - QR scan for entry
- `GET /event/{eventId}` - Event check-ins
- `GET /count/{eventId}` - Live count

### Food Tracking Module (`/api/staff/food`)
- `POST /scan` - Scan at food counter
- `GET /member/{memberId}` - Member usage
- `GET /event/{eventId}` - Event tracking

---

## 🔴 ADMIN MODULE

### Dashboard Module (`/api/admin/dashboard`)
- `GET /stats` - Overall statistics
- `GET /event/{eventId}/stats` - Event statistics

### Event Management (`/api/admin/events`)
- `POST /` - Create event
- `PUT /{eventId}` - Update event
- `DELETE /{eventId}` - Delete event
- `GET /` - All events
- `GET /{eventId}` - Event details

### Member Management (`/api/admin/members`)
- `GET /event/{eventId}` - Event registrations (with filters)
- `GET /event/{eventId}/guests` - Guest count
- `GET /{memberId}/family-tree` - Family tree view

### Payment Management (`/api/admin/payments`)
- `GET /event/{eventId}` - Event payments
- `GET /event/{eventId}/revenue` - Revenue breakdown
- `PUT /{paymentId}/status` - Update payment status

### Check-In Monitoring (`/api/admin/checkins`)
- `GET /event/{eventId}/live` - Live check-in count
- `GET /event/{eventId}` - Check-in timeline

### Food Monitoring (`/api/admin/food`)
- `GET /event/{eventId}/stats` - Food consumption stats

### Notification Management (`/api/admin/notifications`)
- `POST /event/{eventId}/send` - Send bulk notification

---

## 📦 Complete Module Structure

```
controller/
├── auth/
│   └── AuthController.java (7 endpoints)
├── user/
│   ├── UserEventController.java (3 endpoints)
│   ├── UserRegistrationController.java (3 endpoints)
│   ├── UserGuestController.java (2 endpoints)
│   ├── UserPaymentController.java (2 endpoints)
│   └── UserNotificationController.java (1 endpoint)
├── staff/
│   ├── StaffCheckInController.java (3 endpoints)
│   └── StaffFoodTrackingController.java (3 endpoints)
└── admin/
    ├── AdminDashboardController.java (2 endpoints)
    ├── AdminEventController.java (5 endpoints)
    ├── AdminMemberController.java (3 endpoints)
    ├── AdminPaymentController.java (3 endpoints)
    ├── AdminCheckInController.java (2 endpoints)
    ├── AdminFoodController.java (1 endpoint)
    └── AdminNotificationController.java (1 endpoint)
```

**Total: 40 Endpoints across 14 Controllers**

---

## 🔐 Authentication Flow

1. **Register:** `POST /api/auth/register`
2. **Login:** `POST /api/auth/login` → Receive JWT Token
3. **Use Token:** Include in all subsequent requests
4. **Token Expires:** After 24 hours (configurable)

---

## 🎯 Quick Start Example

```bash
# 1. Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@example.com","password":"pass123","phoneNumber":"9876543210"}'

# 2. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@example.com","password":"pass123"}'

# Response includes JWT token - use it in subsequent requests

# 3. Browse Events
curl http://localhost:8080/api/user/events/upcoming

# 4. Register for Event
curl -X POST http://localhost:8080/api/user/registration/register \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"eventId":1,"memberType":"PRIMARY"}'
```

