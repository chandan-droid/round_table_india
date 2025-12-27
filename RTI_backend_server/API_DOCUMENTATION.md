# RTI Event Registration & Monitoring API Documentation

## Base URL
```
http://localhost:8080/api
```

---

## 🔵 PUBLIC/USER ENDPOINTS
**Base Path:** `/api/user`  
**Accessible by:** End users (Members/Guests)

### 1. Member Registration (Step 1)

#### Register for Event
```http
POST /api/user/register
```
**Request Body:**
```json
{
  "userId": 1,
  "eventId": 1,
  "memberType": "PRIMARY",
  "paymentStatus": "PENDING"
}
```

---

### 2. Payment Processing (Step 2)

#### Initiate Payment
```http
POST /api/user/payment/initiate
```
**Request Body:**
```json
{
  "memberId": 1,
  "amount": 1500.00,
  "method": "UPI",
  "transactionRef": "TXN123456789"
}
```

#### Get Payment Status
```http
GET /api/user/payment/{memberId}
```

---

### 3. View Profile & QR Code (Step 3)

#### Get Member Profile with QR Code
```http
GET /api/user/profile/{memberId}
```

#### Get All My Registrations
```http
GET /api/user/my-registrations/{userId}
```

#### Get Notifications
```http
GET /api/user/notifications/{memberId}
```

---

### 4. Add Family/Guest Members (Step 7)

#### Add Guest
```http
POST /api/user/guest/add
```
**Request Body:**
```json
{
  "mainMemberId": 1,
  "name": "John Doe",
  "relationship": "Spouse",
  "age": 35,
  "allowedMeals": 2
}
```

#### Get All Guests
```http
GET /api/user/guests/{memberId}
```

---

### 5. Event Browsing

#### Get Upcoming Events
```http
GET /api/user/events/upcoming
```

#### Get Event Details
```http
GET /api/user/events/{eventId}
```

---

## 🟢 STAFF ENDPOINTS
**Base Path:** `/api/staff`  
**Accessible by:** Event Staff (QR Scanner Operators)

### 1. Event Entry & QR Code Verification (Step 4)

#### Perform Check-In
```http
POST /api/staff/checkin
```
**Request Body:**
```json
{
  "qrValue": "MEMBER-1-uuid-here",
  "eventId": 1,
  "checkedBy": "Staff Name"
}
```

**Success Response:**
```json
{
  "success": true,
  "message": "Check-in successful",
  "data": {
    "checkinId": 1,
    "memberName": "Jane Doe",
    "checkinTime": "2025-12-19T10:30:00"
  }
}
```

**Error Response (Already Checked In):**
```json
{
  "success": false,
  "message": "Already checked in",
  "data": null
}
```

#### Get Event Check-Ins
```http
GET /api/staff/checkin/event/{eventId}
```

#### Get Live Check-In Count
```http
GET /api/staff/checkin/count/{eventId}
```

---

### 2. Food & Beverage Tracking (Step 5 & 8)

#### Scan for Food/Beverage
```http
POST /api/staff/food/scan
```
**Request Body:**
```json
{
  "qrValue": "MEMBER-1-uuid-here",
  "eventId": 1,
  "itemTypeId": 1
}
```

**Success Response:**
```json
{
  "success": true,
  "message": "Item dispensed. Consumed: 1/2",
  "data": {
    "trackingId": 1,
    "memberName": "Jane Doe",
    "itemTypeName": "Main Course",
    "allowedCount": 2,
    "consumedCount": 1
  }
}
```

**Error Response (Quota Exceeded):**
```json
{
  "success": false,
  "message": "Quota limit reached for this item",
  "data": null
}
```

#### Get Member Food Tracking
```http
GET /api/staff/food/member/{memberId}
```

#### Get Event Food Tracking (Live)
```http
GET /api/staff/food/event/{eventId}
```

---

## 🔴 ADMIN ENDPOINTS
**Base Path:** `/api/admin`  
**Accessible by:** Event Organizers & Administrators

### 1. Dashboard Statistics (Step 6)

#### Get Dashboard Overview
```http
GET /api/admin/dashboard/stats
```
**Response:**
```json
{
  "success": true,
  "data": {
    "totalEvents": 10,
    "totalMembers": 500,
    "totalCheckIns": 350,
    "totalRevenue": 750000,
    "activeEvents": 2,
    "pendingPayments": 50
  }
}
```

#### Get Event Statistics
```http
GET /api/admin/dashboard/event/{eventId}/stats
```
**Response:**
```json
{
  "success": true,
  "data": {
    "eventId": 1,
    "eventName": "Annual Gala 2025",
    "totalRegistrations": 200,
    "totalCheckIns": 150,
    "totalGuests": 80,
    "totalRevenue": 300000,
    "checkInPercentage": 75
  }
}
```

---

### 2. Event Management

#### Create Event
```http
POST /api/admin/events
```
**Request Body:**
```json
{
  "eventName": "Annual Gala 2025",
  "description": "Annual charity gala event",
  "venue": "Grand Hotel Ballroom",
  "startDatetime": "2025-12-25T18:00:00",
  "endDatetime": "2025-12-25T23:00:00",
  "maxAttendees": 500
}
```

#### Update Event
```http
PUT /api/admin/events/{eventId}
```

#### Delete Event
```http
DELETE /api/admin/events/{eventId}
```

#### Get All Events
```http
GET /api/admin/events
```

---

### 3. Member Management

#### Get Event Registrations (with filters)
```http
GET /api/admin/events/{eventId}/registrations?paymentStatus=SUCCESS&memberType=PRIMARY&checkedIn=true
```

**Query Parameters:**
- `paymentStatus`: PENDING, SUCCESS, FAILED
- `memberType`: PRIMARY, GUEST, CHILD, VIP
- `checkedIn`: true, false

#### Get Event Guests Count
```http
GET /api/admin/events/{eventId}/guests
```

#### Get Family Tree (Main + Guests)
```http
GET /api/admin/members/{memberId}/family-tree
```
**Response:**
```json
{
  "success": true,
  "data": {
    "mainMember": { /* member details */ },
    "guests": [ /* array of guests */ ],
    "totalHeadcount": 4
  }
}
```

---

### 4. Payment Monitoring

#### Get Event Payments
```http
GET /api/admin/events/{eventId}/payments?status=SUCCESS
```

#### Get Revenue Breakdown
```http
GET /api/admin/events/{eventId}/revenue
```
**Response:**
```json
{
  "success": true,
  "data": {
    "totalRevenue": 300000.00,
    "pendingPayments": 15,
    "eventId": 1
  }
}
```

#### Manual Payment Status Update
```http
PUT /api/admin/payments/{paymentId}/status?status=SUCCESS&transactionRef=TXN123
```

---

### 5. Check-In Monitoring

#### Get Live Check-In Count
```http
GET /api/admin/events/{eventId}/checkins/live
```
**Response:**
```json
{
  "success": true,
  "data": {
    "memberCheckIns": 120,
    "guestCheckIns": 60,
    "totalCheckIns": 180,
    "timestamp": "2025-12-19T15:30:00"
  }
}
```

#### Get Check-In Timeline
```http
GET /api/admin/events/{eventId}/checkins
```

---

### 6. Food & Beverage Monitoring

#### Get Food Consumption Statistics
```http
GET /api/admin/events/{eventId}/food/stats
```

---

### 7. Bulk Notifications

#### Send Notification to All Event Members
```http
POST /api/admin/events/{eventId}/notify?title=Event Update&message=Event starts at 6 PM
```

---

## 📊 Complete Event Flow

### User Journey:
1. **Browse Events** → `GET /api/user/events/upcoming`
2. **Register** → `POST /api/user/register`
3. **Make Payment** → `POST /api/user/payment/initiate`
4. **Receive QR Code** → `GET /api/user/profile/{memberId}`
5. **Add Guests** → `POST /api/user/guest/add`
6. **Arrive at Event** → Staff scans QR: `POST /api/staff/checkin`
7. **Get Food** → Staff scans QR: `POST /api/staff/food/scan`

### Admin Journey:
1. **Create Event** → `POST /api/admin/events`
2. **Monitor Registrations** → `GET /api/admin/events/{eventId}/registrations`
3. **Track Payments** → `GET /api/admin/events/{eventId}/revenue`
4. **Live Monitoring** → `GET /api/admin/dashboard/event/{eventId}/stats`
5. **Send Notifications** → `POST /api/admin/events/{eventId}/notify`

---

## Error Handling

All endpoints return standardized error responses:
```json
{
  "success": false,
  "message": "Error description here",
  "data": null
}
```

Common HTTP Status Codes:
- `200 OK` - Success
- `201 Created` - Resource created
- `400 Bad Request` - Validation error
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Security Notes

- **Public Endpoints** (`/api/user/**`): No authentication required
- **Staff Endpoints** (`/api/staff/**`): Requires STAFF, EVENT_ADMIN, or ADMIN role
- **Admin Endpoints** (`/api/admin/**`): Requires EVENT_ADMIN or ADMIN role

---

## Database Configuration

Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rti_db
spring.datasource.username=root
spring.datasource.password=your_password
```

---

## Running the Application

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

Application will start on: `http://localhost:8080`
package com.devdroid.rti_backend_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - accessible to all
                .requestMatchers("/api/user/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                
                // Staff endpoints - requires STAFF, EVENT_ADMIN, or ADMIN role
                .requestMatchers("/api/staff/**").hasAnyRole("STAFF", "EVENT_ADMIN", "ADMIN")
                
                // Admin endpoints - requires EVENT_ADMIN or ADMIN role
                .requestMatchers("/api/admin/**").hasAnyRole("EVENT_ADMIN", "ADMIN")
                
                // All other requests need authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

