# Test Data for E-Complaint Box API

## Sample Test Users

### Student Registration
```json
{
    "name": "John Doe",
    "email": "john.doe@student.com",
    "password": "password123",
    "role": "STUDENT"
}
```

### HOD Registration
```json
{
    "name": "Dr. Jane Smith",
    "email": "jane.smith@hod.com",
    "password": "password123",
    "role": "HOD",
    "department": "Computer Science"
}
```

### Another HOD Registration
```json
{
    "name": "Prof. Michael Johnson",
    "email": "michael.johnson@hod.com",
    "password": "password123",
    "role": "HOD",
    "department": "Electrical Engineering"
}
```

## Sample Complaints

### IT Department Complaint
```json
{
    "title": "Library Computer Issues",
    "description": "The computers in the library are running very slowly and many of them are not working at all. Students are unable to complete their assignments.",
    "department": "Computer Science",
    "isAnonymous": false
}
```

### Anonymous Complaint
```json
{
    "title": "Cafeteria Food Quality",
    "description": "The food quality in the cafeteria has deteriorated significantly. Many students are complaining about stale food and poor hygiene.",
    "department": "Administration",
    "isAnonymous": true
}
```

### Electrical Engineering Complaint
```json
{
    "title": "Lab Equipment Malfunction",
    "description": "Several oscilloscopes in the electronics lab are not functioning properly. This is affecting our practical sessions.",
    "department": "Electrical Engineering",
    "isAnonymous": false
}
```

### Infrastructure Complaint
```json
{
    "title": "WiFi Connectivity Issues",
    "description": "The WiFi connection in the library and computer labs is very unstable. Students are unable to access online resources.",
    "department": "Computer Science",
    "isAnonymous": false
}
```

### Maintenance Complaint
```json
{
    "title": "Broken Chairs in Lecture Hall",
    "description": "Many chairs in Lecture Hall A are broken and need immediate repair. This is causing inconvenience during classes.",
    "department": "Administration",
    "isAnonymous": true
}
```

## Test Scenarios

### Scenario 1: Complete Student Workflow
1. Register a student
2. Login with student credentials
3. Submit a complaint
4. View all complaints (public)
5. View own complaints
6. Like a complaint

### Scenario 2: Complete HOD Workflow
1. Register a HOD
2. Login with HOD credentials
3. View department complaints
4. Get complaint details
5. Resolve a complaint

### Scenario 3: Cross-Department Testing
1. Register HODs for different departments
2. Submit complaints for different departments
3. Verify HODs can only see their department's complaints

### Scenario 4: Anonymous Complaint Testing
1. Submit anonymous complaints
2. Verify anonymity is maintained in public views
3. Test that personal details are not exposed

### Scenario 5: Like/Unlike Functionality
1. Submit a complaint
2. Like the complaint from different users
3. Verify like count updates correctly
4. Test unlike functionality

## Expected Test Results

### Successful Registration Response
```json
{
    "success": true,
    "message": "Student registered successfully",
    "data": {
        "id": "generated_user_id",
        "name": "John Doe",
        "email": "john.doe@student.com",
        "role": "STUDENT",
        "department": null
    }
}
```

### Successful Login Response
```json
{
    "success": true,
    "message": "Login successful",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9...",
        "user": {
            "id": "user_id",
            "name": "John Doe",
            "email": "john.doe@student.com",
            "role": "STUDENT",
            "department": null
        }
    }
}
```

### Successful Complaint Submission Response
```json
{
    "success": true,
    "message": "Complaint submitted successfully",
    "data": {
        "id": "generated_complaint_id",
        "title": "Library Computer Issues",
        "description": "The computers in the library are running very slowly...",
        "department": "Computer Science",
        "isAnonymous": false,
        "studentId": "user_id",
        "studentName": "John Doe",
        "studentEmail": "john.doe@student.com",
        "status": "PENDING",
        "likeCount": 0,
        "likedBy": [],
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T10:30:00"
    }
}
```

## Error Test Cases

### Invalid Registration (Missing Department for HOD)
```json
{
    "name": "Dr. Jane Smith",
    "email": "jane.smith@hod.com",
    "password": "password123",
    "role": "HOD"
}
```
**Expected Response:** 400 Bad Request with message "Department is required for HOD registration"

### Invalid Login (Wrong Credentials)
```json
{
    "email": "john.doe@student.com",
    "password": "wrongpassword"
}
```
**Expected Response:** 400 Bad Request with message "Invalid credentials"

### Unauthorized Access (Missing Token)
**Request:** GET `/api/students/my-complaints` without Authorization header
**Expected Response:** 401 Unauthorized

### Invalid Complaint (Missing Required Fields)
```json
{
    "title": "Test Complaint",
    "description": "This is a test complaint"
}
```
**Expected Response:** 400 Bad Request with validation errors

## Performance Testing

### Load Testing Scenarios
1. **Multiple Users Registering Simultaneously**
2. **Multiple Complaints Being Submitted**
3. **Concurrent Like Operations**
4. **HOD Resolving Multiple Complaints**

### Database State Verification
After running tests, verify:
1. Users are properly stored in MongoDB
2. Complaints are correctly associated with users
3. Like counts are accurate
4. Department filtering works correctly
5. Anonymous complaints maintain privacy

## Environment Setup

### Prerequisites
1. MongoDB running on `localhost:27017`
2. Spring Boot application running on `localhost:8080`
3. Postman or similar API testing tool

### Database Cleanup
After testing, you may want to clean up test data:
```javascript
// MongoDB cleanup commands
db.users.deleteMany({email: /@student\.com$/})
db.users.deleteMany({email: /@hod\.com$/})
db.complaints.deleteMany({title: /Test|Sample/})
```

## Troubleshooting

### Common Issues
1. **Connection Refused**: Ensure Spring Boot app is running on port 8080
2. **MongoDB Connection Error**: Verify MongoDB is running on port 27017
3. **JWT Token Expired**: Re-login to get a fresh token
4. **CORS Issues**: Ensure frontend is running on `http://localhost:3000`

### Debug Tips
1. Check application logs for detailed error messages
2. Verify request headers include proper Content-Type
3. Ensure JWT token is valid and not expired
4. Check MongoDB connection and database name



