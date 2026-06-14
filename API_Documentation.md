# E-Complaint Box API Documentation

## Base URL
```
http://localhost:8080
```

## Authentication
The API uses JWT (JSON Web Token) for authentication. Include the token in the Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

## Environment Variables for Postman
- `base_url`: `http://localhost:8080`
- `jwt_token`: Your JWT token (set after login)
- `complaint_id`: Complaint ID for testing specific complaint operations

---

## 1. Authentication APIs

### 1.1 Login
**Endpoint:** `POST /api/auth/login`

**Description:** Authenticate user and get JWT token

**Request Body:**
```json
{
    "email": "student@example.com",
    "password": "password123"
}
```

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Login successful",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9...",
        "user": {
            "id": "user_id",
            "name": "John Doe",
            "email": "student@example.com",
            "role": "STUDENT",
            "department": null
        }
    }
}
```

**Response (Error - 400):**
```json
{
    "success": false,
    "message": "Invalid credentials"
}
```

---

## 2. Student APIs

### 2.1 Register Student
**Endpoint:** `POST /api/students/register`

**Description:** Register a new student

**Request Body:**
```json
{
    "name": "John Doe",
    "email": "student@example.com",
    "password": "password123",
    "role": "STUDENT"
}
```

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Student registered successfully",
    "data": {
        "id": "user_id",
        "name": "John Doe",
        "email": "student@example.com",
        "role": "STUDENT",
        "department": null
    }
}
```

### 2.2 Submit Complaint
**Endpoint:** `POST /api/students/complaints`

**Description:** Submit a new complaint (requires authentication)

**Headers:**
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**Request Body:**
```json
{
    "title": "Library Issue",
    "description": "The library computers are not working properly and need immediate attention.",
    "department": "IT",
    "isAnonymous": false
}
```

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Complaint submitted successfully",
    "data": {
        "id": "complaint_id",
        "title": "Library Issue",
        "description": "The library computers are not working properly and need immediate attention.",
        "department": "IT",
        "isAnonymous": false,
        "studentId": "user_id",
        "studentName": "John Doe",
        "studentEmail": "student@example.com",
        "status": "PENDING",
        "likeCount": 0,
        "likedBy": [],
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T10:30:00"
    }
}
```

### 2.3 Get All Complaints (Public)
**Endpoint:** `GET /api/students/complaints`

**Description:** Get all complaints (public view - no authentication required)

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Complaints retrieved successfully",
    "data": [
        {
            "id": "complaint_id_1",
            "title": "Library Issue",
            "description": "The library computers are not working properly.",
            "department": "IT",
            "isAnonymous": false,
            "studentName": "John Doe",
            "status": "PENDING",
            "likeCount": 5,
            "likedBy": ["user1", "user2"],
            "createdAt": "2024-01-15T10:30:00",
            "updatedAt": "2024-01-15T10:30:00"
        }
    ]
}
```

### 2.4 Get My Complaints
**Endpoint:** `GET /api/students/my-complaints`

**Description:** Get complaints submitted by the authenticated user

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Your complaints retrieved successfully",
    "data": [
        {
            "id": "complaint_id",
            "title": "Library Issue",
            "description": "The library computers are not working properly.",
            "department": "IT",
            "isAnonymous": false,
            "studentId": "user_id",
            "studentName": "John Doe",
            "studentEmail": "student@example.com",
            "status": "PENDING",
            "likeCount": 5,
            "likedBy": ["user1", "user2"],
            "createdAt": "2024-01-15T10:30:00",
            "updatedAt": "2024-01-15T10:30:00"
        }
    ]
}
```

### 2.5 Like/Unlike Complaint
**Endpoint:** `POST /api/students/complaints/{complaintId}/like`

**Description:** Like or unlike a complaint (requires authentication)

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**URL Parameters:**
- `complaintId`: The ID of the complaint to like/unlike

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Complaint liked/unliked successfully",
    "data": {
        "id": "complaint_id",
        "title": "Library Issue",
        "description": "The library computers are not working properly.",
        "department": "IT",
        "isAnonymous": false,
        "studentId": "user_id",
        "studentName": "John Doe",
        "studentEmail": "student@example.com",
        "status": "PENDING",
        "likeCount": 6,
        "likedBy": ["user1", "user2", "current_user_id"],
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T11:00:00"
    }
}
```

---

## 3. HOD APIs

### 3.1 Register HOD
**Endpoint:** `POST /api/hods/register`

**Description:** Register a new HOD (Head of Department)

**Request Body:**
```json
{
    "name": "Dr. Jane Smith",
    "email": "hod@example.com",
    "password": "password123",
    "role": "HOD",
    "department": "IT"
}
```

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "HOD registered successfully",
    "data": {
        "id": "hod_id",
        "name": "Dr. Jane Smith",
        "email": "hod@example.com",
        "role": "HOD",
        "department": "IT"
    }
}
```

### 3.2 Get Department Complaints
**Endpoint:** `GET /api/hods/complaints`

**Description:** Get complaints for HOD's department (requires HOD authentication)

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Department complaints retrieved successfully",
    "data": [
        {
            "id": "complaint_id",
            "title": "Library Issue",
            "description": "The library computers are not working properly.",
            "department": "IT",
            "isAnonymous": false,
            "studentName": "John Doe",
            "status": "PENDING",
            "likeCount": 5,
            "likedBy": ["user1", "user2"],
            "createdAt": "2024-01-15T10:30:00",
            "updatedAt": "2024-01-15T10:30:00"
        }
    ]
}
```

### 3.3 Resolve Complaint
**Endpoint:** `POST /api/hods/complaints/{complaintId}/resolve`

**Description:** Mark a complaint as resolved (requires HOD authentication)

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**URL Parameters:**
- `complaintId`: The ID of the complaint to resolve

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Complaint resolved successfully",
    "data": {
        "id": "complaint_id",
        "title": "Library Issue",
        "description": "The library computers are not working properly.",
        "department": "IT",
        "isAnonymous": false,
        "studentId": "user_id",
        "studentName": "John Doe",
        "studentEmail": "student@example.com",
        "status": "RESOLVED",
        "likeCount": 5,
        "likedBy": ["user1", "user2"],
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T12:00:00"
    }
}
```

### 3.4 Get Complaint Details
**Endpoint:** `GET /api/hods/complaints/{complaintId}`

**Description:** Get detailed information about a specific complaint (requires HOD authentication)

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**URL Parameters:**
- `complaintId`: The ID of the complaint to get details for

**Response (Success - 200):**
```json
{
    "success": true,
    "message": "Complaint details retrieved successfully",
    "data": {
        "id": "complaint_id",
        "title": "Library Issue",
        "description": "The library computers are not working properly and need immediate attention.",
        "department": "IT",
        "isAnonymous": false,
        "studentId": "user_id",
        "studentName": "John Doe",
        "studentEmail": "student@example.com",
        "status": "PENDING",
        "likeCount": 5,
        "likedBy": ["user1", "user2"],
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T10:30:00"
    }
}
```

---

## Error Responses

All endpoints may return error responses in the following format:

**400 Bad Request:**
```json
{
    "success": false,
    "message": "Error description"
}
```

**401 Unauthorized:**
```json
{
    "success": false,
    "message": "Unauthorized access"
}
```

**404 Not Found:**
```json
{
    "success": false,
    "message": "Resource not found"
}
```

---

## Testing Workflow

### 1. Setup
1. Import the Postman collection: `E-Complaint_Box_API_Collection.postman_collection.json`
2. Set the `base_url` variable to `http://localhost:8080`
3. Start your Spring Boot application

### 2. Test Student Flow
1. **Register Student**: Use `POST /api/students/register`
2. **Login**: Use `POST /api/auth/login` and copy the token to `jwt_token` variable
3. **Submit Complaint**: Use `POST /api/students/complaints`
4. **Get All Complaints**: Use `GET /api/students/complaints`
5. **Get My Complaints**: Use `GET /api/students/my-complaints`
6. **Like Complaint**: Use `POST /api/students/complaints/{complaintId}/like`

### 3. Test HOD Flow
1. **Register HOD**: Use `POST /api/hods/register`
2. **Login**: Use `POST /api/auth/login` and copy the token to `jwt_token` variable
3. **Get Department Complaints**: Use `GET /api/hods/complaints`
4. **Get Complaint Details**: Use `GET /api/hods/complaints/{complaintId}`
5. **Resolve Complaint**: Use `POST /api/hods/complaints/{complaintId}/resolve`

### 4. Test Anonymous Complaints
1. Submit a complaint with `isAnonymous: true`
2. Verify that `studentName` shows as "Anonymous" in public responses
3. Verify that personal details are not exposed in public views

---

## Data Models

### User Model
```json
{
    "id": "string",
    "name": "string (max 50 chars)",
    "email": "string (valid email)",
    "password": "string (min 6 chars)",
    "role": "STUDENT | HOD",
    "department": "string (required for HOD)"
}
```

### Complaint Model
```json
{
    "id": "string",
    "title": "string (max 200 chars)",
    "description": "string (max 1000 chars)",
    "department": "string",
    "isAnonymous": "boolean",
    "studentId": "string (null if anonymous)",
    "studentName": "string (null if anonymous)",
    "studentEmail": "string (null if anonymous)",
    "status": "PENDING | RESOLVED",
    "likeCount": "number",
    "likedBy": ["array of user IDs"],
    "createdAt": "datetime",
    "updatedAt": "datetime"
}
```

### Public Complaint Response Model
```json
{
    "id": "string",
    "title": "string",
    "description": "string",
    "department": "string",
    "isAnonymous": "boolean",
    "studentName": "string | 'Anonymous'",
    "status": "PENDING | RESOLVED",
    "likeCount": "number",
    "likedBy": ["array of user IDs"],
    "createdAt": "datetime",
    "updatedAt": "datetime"
}
```

---

## Validation Rules

### RegisterRequest
- `name`: Required, max 50 characters
- `email`: Required, valid email format
- `password`: Required, minimum 6 characters
- `role`: Required, must be "STUDENT" or "HOD"
- `department`: Required for HOD role

### LoginRequest
- `email`: Required
- `password`: Required

### ComplaintRequest
- `title`: Required, max 200 characters
- `description`: Required, max 1000 characters
- `department`: Required
- `isAnonymous`: Boolean (optional, defaults to false)

---

## Security Notes

1. **JWT Token**: Store the JWT token securely and include it in the Authorization header for protected endpoints
2. **Password**: Passwords are hashed before storage
3. **CORS**: The API allows cross-origin requests from `http://localhost:3000`
4. **Authentication**: Most endpoints require valid JWT authentication
5. **Role-based Access**: HOD endpoints are restricted to users with HOD role
6. **Department Isolation**: HODs can only see complaints from their department



