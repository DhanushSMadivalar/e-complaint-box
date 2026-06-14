# E-Complaint Box - Setup Test Guide

## Prerequisites Check

Before running the application, ensure you have:

1. **Java 17+** installed
   ```bash
   java -version
   ```

2. **Node.js 16+** installed
   ```bash
   node -v
   npm -v
   ```

3. **MongoDB** running on localhost:27017
   ```bash
   mongod --version
   ```

## Backend Testing

### 1. Start MongoDB
```bash
# Start MongoDB service
mongod
```

### 2. Run Spring Boot Application
```bash
# In the project root directory
mvn clean install
mvn spring-boot:run
```

### 3. Test Backend APIs

#### Test Student Registration
```bash
curl -X POST http://localhost:8080/api/students/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "role": "STUDENT"
  }'
```

#### Test HOD Registration
```bash
curl -X POST http://localhost:8080/api/hods/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dr. Smith",
    "email": "hod@example.com",
    "password": "password123",
    "role": "HOD",
    "department": "Computer Science"
  }'
```

#### Test Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

## Frontend Testing

### 1. Install Dependencies
```bash
cd frontend
npm install
```

### 2. Start React Application
```bash
npm start
```

### 3. Test Frontend Features

1. **Student Registration & Login**
   - Visit `http://localhost:3000/student/register`
   - Create a new student account
   - Login with the created account

2. **HOD Registration & Login**
   - Visit `http://localhost:3000/hod/register`
   - Create a new HOD account
   - Login with the created account

3. **Submit Complaints**
   - As a student, submit both anonymous and identified complaints
   - Test different departments

4. **Like System**
   - Like/unlike complaints
   - Verify like counts update

5. **HOD Dashboard**
   - As HOD, view department complaints
   - Resolve complaints
   - Check statistics

## Expected Behavior

### Student Flow
1. Register → Login → Dashboard
2. Submit complaint (anonymous/identified)
3. View all complaints sorted by likes
4. Like/unlike complaints
5. Track personal complaint status

### HOD Flow
1. Register → Login → Dashboard
2. View department complaints
3. See complaints sorted by likes
4. Resolve complaints
5. Monitor statistics

## Troubleshooting

### Common Issues

1. **MongoDB Connection Error**
   - Ensure MongoDB is running
   - Check if port 27017 is available

2. **CORS Issues**
   - Verify backend CORS configuration
   - Check if frontend is running on port 3000

3. **JWT Token Issues**
   - Check if token is being stored in localStorage
   - Verify token expiration settings

4. **Build Errors**
   - Run `mvn clean install` for backend
   - Run `npm install` for frontend

## Success Criteria

✅ Backend starts without errors
✅ Frontend loads successfully
✅ Student registration/login works
✅ HOD registration/login works
✅ Complaint submission works
✅ Like system functions
✅ HOD can resolve complaints
✅ Anonymous complaints work
✅ Status tracking works
✅ Responsive design works

## Next Steps

After successful testing:
1. Deploy to production environment
2. Set up proper database security
3. Configure production CORS settings
4. Add comprehensive error handling
5. Implement logging and monitoring







