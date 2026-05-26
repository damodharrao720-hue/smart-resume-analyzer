# API Documentation

## Base URL

```
http://localhost:8080/api
```

## Authentication

All endpoints except `/auth/login` and `/auth/signup` require authentication using JWT Bearer token.

**Header Format:**

```
Authorization: Bearer {jwt_token}
```

---

## Authentication Endpoints

### 1. User Login

```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response (200 OK):**

```json
{
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "access_token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 86400000
}
```

**Errors:**

- 401 Unauthorized: Invalid credentials

---

### 2. User Signup

```http
POST /auth/signup
Content-Type: application/json

{
  "email": "newuser@example.com",
  "password": "secure_password",
  "firstName": "Jane",
  "lastName": "Smith"
}
```

**Response (201 Created):**

```json
{
  "userId": 2,
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "access_token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 86400000
}
```

**Errors:**

- 400 Bad Request: Email already registered or invalid data

---

### 3. Get Current User

```http
GET /auth/me
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**

```json
{
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Errors:**

- 401 Unauthorized: Invalid token
- 404 Not Found: User not found

---

### 4. Logout

```http
POST /auth/logout
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**

```json
{
  "message": "Logged out successfully"
}
```

---

## Resume Endpoints

### 1. Upload Resume

```http
POST /resumes/upload
Authorization: Bearer {jwt_token}
Content-Type: multipart/form-data

file: [PDF or DOCX file]
```

**Response (200 OK):**

```json
{
  "resumeId": 1,
  "fileName": "resume.pdf",
  "extractedName": "John Doe",
  "extractedInfo": {
    "name": "John Doe",
    "email": "john@example.com",
    "phone": "+1-555-0123",
    "skills": ["Java", "Spring Boot", "React", "SQL"],
    "educationSummary": ["Bachelor's degree in Computer Science"],
    "experienceSummary": [
      "Senior Software Engineer at Tech Corp (2020-Present)"
    ]
  },
  "message": "Resume uploaded and processed successfully"
}
```

**Errors:**

- 400 Bad Request: Unsupported file format or file is empty
- 429 Too Many Requests: Rate limit exceeded (100/minute)
- 500 Internal Server Error: File processing error

---

### 2. Analyze Resume

```http
POST /resumes/analyze
Authorization: Bearer {jwt_token}
Content-Type: application/json

{
  "resumeId": 1,
  "jobDescription": "We are looking for a Senior Java Developer with 5+ years of experience in Spring Boot..."
}
```

**Response (200 OK):**

```json
{
  "analysisId": 1,
  "resumeId": 1,
  "matchPercentage": 75,
  "atsScore": 82,
  "missingSkills": ["Kubernetes", "Docker", "AWS"],
  "matchedSkills": ["Java", "Spring Boot", "REST APIs"],
  "suggestions": [
    {
      "category": "skill",
      "suggestion": "Add Kubernetes to your skills section",
      "priority": 5,
      "impact": "High"
    },
    {
      "category": "keyword",
      "suggestion": "Add 'microservices' to improve relevance",
      "priority": 4,
      "impact": "Medium"
    },
    {
      "category": "formatting",
      "suggestion": "Improve resume structure with clear section headers",
      "priority": 4,
      "impact": "Medium"
    }
  ],
  "keywordAnalysis": {
    "totalKeywords": 45,
    "keywords": ["Java", "Spring Boot", "Microservices", "REST"],
    "matchedKeywords": ["Java", "Spring Boot"]
  }
}
```

**Errors:**

- 400 Bad Request: Invalid resume ID or job description
- 404 Not Found: Resume not found
- 429 Too Many Requests: Rate limit exceeded
- 403 Forbidden: Resume belongs to another user

---

### 3. Get Resume History

```http
GET /resumes/history
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**

```json
[
  {
    "resumeId": 2,
    "fileName": "resume_v2.pdf",
    "extractedName": "John Doe",
    "uploadedAt": "2024-01-15T10:30:00",
    "latestAtsScore": 85,
    "latestMatchPercentage": 80
  },
  {
    "resumeId": 1,
    "fileName": "resume.pdf",
    "extractedName": "John Doe",
    "uploadedAt": "2024-01-10T14:20:00",
    "latestAtsScore": 82,
    "latestMatchPercentage": 75
  }
]
```

**Errors:**

- 401 Unauthorized: Invalid token
- 500 Internal Server Error: Database error

---

### 4. Get Resume Details

```http
GET /resumes/{resumeId}
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**

```json
{
  "resumeId": 1,
  "fileName": "resume.pdf",
  "extractedName": "John Doe",
  "extractedInfo": {
    "name": "John Doe",
    "skills": ["Java", "Spring Boot", "React", "SQL"],
    "educationSummary": ["Bachelor's in Computer Science"],
    "experienceSummary": ["Senior Software Engineer at Tech Corp"]
  }
}
```

**Errors:**

- 404 Not Found: Resume not found
- 403 Forbidden: Resume belongs to another user

---

### 5. Check Rate Limit

```http
GET /resumes/rate-limit/remaining
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**

```json
{
  "remaining": 87
}
```

---

## Error Response Format

All error responses follow this format:

```json
{
  "error": "Error message",
  "status": 400,
  "timestamp": 1705326600000
}
```

---

## Rate Limiting

- **Limit**: 100 requests per user per minute
- **Header**: Check response header `X-RateLimit-Remaining`
- **Status Code**: 429 Too Many Requests when limit exceeded

---

## Status Codes

| Code | Meaning               |
| ---- | --------------------- |
| 200  | OK                    |
| 201  | Created               |
| 400  | Bad Request           |
| 401  | Unauthorized          |
| 403  | Forbidden             |
| 404  | Not Found             |
| 429  | Too Many Requests     |
| 500  | Internal Server Error |

---

## Example Workflows

### Workflow 1: Basic Analysis

```bash
# 1. Sign up
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email":"user@example.com",
    "password":"pass123",
    "firstName":"John",
    "lastName":"Doe"
  }'

# Store the access_token from response

# 2. Upload resume
curl -X POST http://localhost:8080/api/resumes/upload \
  -H "Authorization: Bearer {token}" \
  -F "file=@resume.pdf"

# Store resumeId from response

# 3. Analyze against job description
curl -X POST http://localhost:8080/api/resumes/analyze \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "resumeId":{resumeId},
    "jobDescription":"Looking for Java developer..."
  }'
```

---

## Testing with Postman

### Setup

1. Create a Postman Environment with variables:
   - `base_url`: http://localhost:8080/api
   - `token`: (to be set after login)

### Pre-request Script

```javascript
if (pm.environment.get("token")) {
  pm.request.headers.add({
    key: "Authorization",
    value: "Bearer " + pm.environment.get("token"),
  });
}
```

---

For more information, refer to the main README.md file.
