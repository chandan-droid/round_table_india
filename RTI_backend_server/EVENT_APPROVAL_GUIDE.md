# Event Approval Endpoint - Request Body Examples

## ✅ Event Approval Endpoint (Recommended)

### **POST** `/api/admin/events/{eventId}/approve`

This is the **dedicated approval endpoint** that simply flips the event status to APPROVED.

---

## 📋 Request Details

### Headers:
```
Authorization: Bearer <admin_jwt_token>
Content-Type: application/json
```

### Request Body:
**No request body required!** Just send an empty POST request.

The `userId` is automatically extracted from the JWT token by the authentication filter.

---

## 🔥 Example Requests

### Using cURL:
```bash
curl -X POST http://localhost:8080/api/admin/events/1/approve \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json"
```

### Using Postman:
1. **Method**: POST
2. **URL**: `http://localhost:8080/api/admin/events/1/approve`
3. **Headers**:
   - Authorization: `Bearer <your_admin_token>`
   - Content-Type: `application/json`
4. **Body**: Leave empty or select "none"

### Using JavaScript (Fetch API):
```javascript
const eventId = 1;
const token = localStorage.getItem('adminToken');

fetch(`http://localhost:8080/api/admin/events/${eventId}/approve`, {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
.then(response => response.json())
.then(data => console.log('Event approved:', data))
.catch(error => console.error('Error:', error));
```

---

## ✅ Success Response (200 OK):

```json
{
  "success": true,
  "message": "Event approved successfully",
  "data": {
    "eventId": 1,
    "eventName": "Round Table Annual Conference 2026",
    "description": "Annual conference with workshops",
    "venue": "Grand Hotel, Mumbai",
    "startDatetime": "2026-03-15T09:00:00",
    "endDatetime": "2026-03-17T18:00:00",
    "maxAttendees": 500,
    "status": "APPROVED",
    "createdById": 5,
    "createdByName": "event_admin_user",
    "approvedById": 1,
    "approvedByName": "admin_user",
    "approvedAt": "2025-12-26T14:30:00",
    "createdAt": "2025-12-20T10:00:00",
    "updatedAt": "2025-12-26T14:30:00"
  },
  "timestamp": "2025-12-26T14:30:00"
}
```

---

## ❌ Error Responses:

### Event Not Found (400 Bad Request):
```json
{
  "success": false,
  "message": "Event not found",
  "data": null,
  "timestamp": "2025-12-26T14:30:00"
}
```

### Unauthorized (401 Unauthorized):
```json
{
  "success": false,
  "message": "Unauthorized - Invalid or missing token",
  "data": null,
  "timestamp": "2025-12-26T14:30:00"
}
```

### Insufficient Permissions (403 Forbidden):
```json
{
  "success": false,
  "message": "Access denied - Admin privileges required",
  "data": null,
  "timestamp": "2025-12-26T14:30:00"
}
```

---

## 🔴 Event Rejection Endpoint

### **POST** `/api/admin/events/{eventId}/reject`

Works exactly the same as approval, but sets status to REJECTED.

### Using cURL:
```bash
curl -X POST http://localhost:8080/api/admin/events/1/reject \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json"
```

### Success Response:
```json
{
  "success": true,
  "message": "Event rejected successfully",
  "data": {
    "eventId": 1,
    "eventName": "Round Table Annual Conference 2026",
    "status": "REJECTED",
    "approvedById": 1,
    "approvedByName": "admin_user",
    "approvedAt": "2025-12-26T14:30:00"
  }
}
```

---

## 📝 Alternative: Update Event Endpoint

If you want to update event details along with approval (though NOT recommended for approval):

### **PUT** `/api/admin/events/{eventId}`

### Request Body (All fields from EventCreateDTO):
```json
{
  "eventName": "Round Table Annual Conference 2026",
  "description": "Updated description",
  "venue": "Grand Hotel, Mumbai",
  "startDatetime": "2026-03-15T09:00:00",
  "endDatetime": "2026-03-17T18:00:00",
  "maxAttendees": 500
}
```

**Note**: This endpoint updates event details but does NOT change the approval status. Use the dedicated `/approve` endpoint for approval.

---

## 🔄 Complete Workflow Example

### Step 1: Admin Login
```bash
curl -X POST http://localhost:8080/api/auth/admin/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@roundtableindia.com",
    "password": "AdminPass123",
    "adminSecretKey": "RTI_ADMIN_SECRET_2024_SECURE_KEY_CHANGE_IN_PRODUCTION"
  }'
```

**Response**:
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwicm9sZSI6IkFETUlOIn0...",
    "userId": 1,
    "username": "admin_user",
    "role": "ADMIN"
  }
}
```

### Step 2: Get All Events (to find eventId)
```bash
curl -X GET http://localhost:8080/api/admin/events \
  -H "Authorization: Bearer <token_from_step_1>"
```

### Step 3: Approve Event
```bash
curl -X POST http://localhost:8080/api/admin/events/1/approve \
  -H "Authorization: Bearer <token_from_step_1>"
```

---

## 🎯 Key Benefits of Dedicated Approval Endpoint

✅ **Clear Intent**: Approval is an explicit action, not just an update  
✅ **Audit Trail**: Records who approved and when  
✅ **No Data Required**: Simple POST request, no body needed  
✅ **Status Safety**: Directly sets APPROVED status without other changes  
✅ **RESTful**: Follows REST best practices for state transitions  

---

## 📊 Event Status Flow

```
DRAFT → PENDING_APPROVAL → APPROVED ✅
                         ↘ REJECTED ❌

APPROVED → LIVE → COMPLETED
        ↘ CANCELLED
```

---

## 🔒 Security Notes

1. **Authentication Required**: Must have valid JWT token
2. **Role-Based Access**: Only ADMIN users can approve events
3. **Audit Logging**: Approval records admin ID and timestamp
4. **Idempotent**: Can safely call multiple times (status remains APPROVED)

---

## 🧪 Testing Checklist

- [ ] Admin can approve event with DRAFT status
- [ ] Admin can approve event with PENDING_APPROVAL status
- [ ] Approval records admin user ID
- [ ] Approval records timestamp
- [ ] Non-admin users cannot approve (403)
- [ ] Invalid event ID returns 404
- [ ] Missing/invalid token returns 401

---

## 📚 Related Endpoints

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/admin/events` | GET | List all events |
| `/api/admin/events/{id}` | GET | Get event details |
| `/api/admin/events/{id}` | PUT | Update event details |
| `/api/admin/events/{id}/approve` | POST | **Approve event** ✅ |
| `/api/admin/events/{id}/reject` | POST | Reject event ❌ |
| `/api/admin/events/{id}` | DELETE | Delete event |

---

## 💡 Pro Tips

1. **Use the dedicated endpoint**: Don't try to approve via PUT update
2. **Check status first**: GET the event to see current status before approving
3. **Handle errors**: Always check response for error messages
4. **Store token securely**: Never expose admin tokens in client code
5. **Log approvals**: Keep audit logs of all approval actions

---

For complete API documentation, see the main API documentation files.

