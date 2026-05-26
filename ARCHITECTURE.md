# Architecture & Design Document

## System Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         User Browser                             │
├─────────────────────────────────────────────────────────────────┤
│                      React Frontend App                          │
│  (Vite, React Router, Tailwind CSS, Axios)                      │
├─────────────────────────────────────────────────────────────────┤
│                    HTTP/S REST API Layer                         │
│              (JSON Request/Response Protocol)                    │
├─────────────────────────────────────────────────────────────────┤
│                Spring Boot Backend (Port 8080)                   │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                REST Controllers                          │   │
│  │  - AuthController                                        │   │
│  │  - ResumeController                                      │   │
│  └──────────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                Services Layer                            │   │
│  │  - AuthService → JWT + Password Management              │   │
│  │  - ResumeAnalysisService → Orchestration                │   │
│  └──────────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              Utility/Analysis Layer                      │   │
│  │  - FileExtractionUtil → PDF/DOCX Processing             │   │
│  │  - TextProcessingUtil → NLP Text Analysis               │   │
│  │  - SkillExtractionUtil → Skill Database Matching        │   │
│  │  - ATSScoreCalculator → ATS Algorithm                   │   │
│  └──────────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │             Data Access Layer (JPA/Hibernate)           │   │
│  │  - UserRepository                                        │   │
│  │  - ResumeRepository                                      │   │
│  │  - ResumeAnalysisRepository                              │   │
│  │  - SkillRepository                                       │   │
│  └──────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│                   MySQL Database (Port 3306)                     │
│  - Users Table (Authentication)                                 │
│  - Resumes Table (Resume Storage)                               │
│  - ResumeAnalyses Table (Analysis Results)                       │
│  - SkillDatabase Table (Predefined Skills)                       │
└─────────────────────────────────────────────────────────────────┘
```

## Component Architecture

### Frontend Architecture (Client-Side)

```
src/
├── pages/
│   ├── Login.jsx          → Login page
│   ├── Signup.jsx         → Registration page
│   └── Dashboard.jsx      → Main application dashboard
│
├── components/
│   ├── ResumeUpload.jsx   → File upload component
│   ├── ResumeHistory.jsx  → Resume list & history
│   └── ResumeAnalysis.jsx → Analysis display
│
├── context/
│   └── AuthContext.jsx    → Global auth state
│
├── services/
│   └── api.js            → Axios HTTP client + endpoints
│
├── utils/
│   └── testConfig.js     → Test configuration
│
├── styles/
│   └── index.css         → Global Tailwind styles
│
├── App.jsx               → Main app component with routing
└── main.jsx              → React DOM entry point
```

### Backend Architecture (Server-Side)

```
com.smartresume/
├── controller/
│   ├── AuthController.java         → /api/auth endpoints
│   └── ResumeController.java        → /api/resumes endpoints
│
├── service/
│   ├── AuthService.java            → Authentication logic
│   └── ResumeAnalysisService.java   → Analysis orchestration
│
├── entity/
│   ├── User.java                   → User model
│   ├── Resume.java                 → Resume model
│   ├── ResumeAnalysis.java         → Analysis result model
│   └── Skill.java                  → Skill database model
│
├── repository/
│   ├── UserRepository.java
│   ├── ResumeRepository.java
│   ├── ResumeAnalysisRepository.java
│   └── SkillRepository.java
│
├── dto/
│   ├── AuthDto.java               → Auth request/response
│   └── ResumeDto.java             → Resume request/response
│
├── util/
│   ├── FileExtractionUtil.java    → PDF/DOCX extraction
│   ├── TextProcessingUtil.java    → NLP text analysis
│   ├── SkillExtractionUtil.java   → Skill matching
│   ├── ATSScoreCalculator.java    → ATS algorithm
│   └── ErrorResponseBuilder.java  → Error formatting
│
├── security/
│   ├── JwtTokenProvider.java      → JWT token generation
│   └── RateLimitService.java      → Rate limiting
│
├── config/
│   ├── CorsConfig.java
│   ├── SecurityConfig.java
│   └── JacksonConfig.java
│
└── exception/
    └── GlobalExceptionHandler.java → Global error handling
```

## Data Flow Diagrams

### Resume Upload Flow

```
User
  ↓
[Upload File UI]
  ↓
POST /resumes/upload
  ↓
FileExtractionUtil.extractText()
  ↓
TextProcessingUtil.extract*() [name, email, phone, etc]
  ↓
SkillExtractionUtil.extractSkills()
  ↓
Save to Database
  ↓
Return: ResumeUploadResponse
  ↓
Display: Basic Info + Extracted Details
```

### Resume Analysis Flow

```
User
  ↓
[Enter Job Description]
  ↓
POST /resumes/analyze
  ↓
Retrieve Resume Text
  ↓
SkillExtractionUtil
  ├→ Extract resume skills
  ├→ Extract job skills
  └→ Calculate match %
  ↓
ATSScoreCalculator
  ├→ Calculate keyword score
  ├→ Calculate formatting score
  ├→ Calculate structure score
  └→ Calculate relevance score
  ↓
Generate Suggestions
  ├→ Missing skills
  ├→ Keyword improvements
  └→ Formatting tips
  ↓
Save Analysis to DB
  ↓
Return: AnalysisResponse
  ↓
Display: Results Dashboard
```

## Design Patterns

### 1. MVC Pattern

- **Model**: JPA Entities (User, Resume, etc)
- **View**: React Components + JSX
- **Controller**: Spring @RestController classes

### 2. Repository Pattern

- Database access abstraction
- Spring Data JPA repositories
- Automatic CRUD operations

### 3. Service Layer Pattern

- Business logic encapsulation
- Transaction management
- Separation of concerns

### 4. Utility/Helper Pattern

- Reusable processing logic
- File extraction
- NLP analysis
- Score calculation

### 5. Context API Pattern

- Global state management
- Authentication context
- Shared user data

### 6. Factory Pattern

- Error response building
- DTO creation

## Security Architecture

### Authentication Flow

```
User Credentials
      ↓
AuthService.login()
      ↓
PasswordEncoder.matches() ← BCrypt
      ↓
JwtTokenProvider.generateToken()
      ↓
Return: JWT Token (expires in 24h)
      ↓
Store in localStorage
      ↓
Include in: Authorization: Bearer {token}
```

### Rate Limiting Flow

```
HTTP Request
      ↓
Check: RateLimitService.allowRequest(userId)
      ↓
Bucket4j: Bandwidth(100 req/min)
      ↓
├→ Allow: Continue processing
└→ Deny: Return 429 Too Many Requests
```

## Database Schema

### ER Diagram

```
┌─────────────┐
│    Users    │
├─────────────┤
│ id (PK)     │
│ email       │ ← UNIQUE
│ password    │
│ firstName   │
│ lastName    │
│ role        │
│ active      │
│ createdAt   │
│ updatedAt   │
└─────┬───────┘
      │ 1:N
      │
      ↓
┌─────────────────┐
│    Resumes      │
├─────────────────┤
│ id (PK)         │
│ user_id (FK)    │
│ fileName        │
│ fileType        │ ← PDF/DOCX
│ rawText         │
│ name            │
│ skills (JSON)   │
│ education (JSON)│
│ experience (JSON)
│ contact (JSON)  │
│ uploadedAt      │
│ updatedAt       │
└────────┬────────┘
         │ 1:N
         │
         ↓
┌──────────────────────┐
│  ResumeAnalyses      │
├──────────────────────┤
│ id (PK)              │
│ resume_id (FK)       │
│ jobDescription       │
│ matchPercentage      │
│ atsScore             │
│ suggestions (JSON)   │
│ extractedKeywords    │
│ analyzedAt           │
│ updatedAt            │
└──────────────────────┘

┌──────────────────┐
│  SkillDatabase   │
├──────────────────┤
│ id (PK)          │
│ skillName        │ ← UNIQUE
│ category         │
│ description      │
│ proficiencyLevel │
└──────────────────┘
```

## Performance Considerations

### Optimization Strategies

1. **Database**
   - Indexes on frequently queried columns
   - Pagination for history queries
   - Connection pooling

2. **File Processing**
   - Async processing for large files
   - Streaming for memory efficiency
   - Caching of NLP models

3. **Frontend**
   - Code splitting with React Router
   - Lazy loading components
   - Image optimization
   - Minification with Vite

4. **Backend**
   - Jackson JSON caching
   - Connection pooling (HikariCP)
   - Skill database in-memory cache
   - Rate limiting to prevent abuse

## Scalability Considerations

### Horizontal Scaling

1. **Stateless Backend**
   - JWT-based auth (no sessions)
   - Can run multiple instances
   - Load balancer (Nginx)

2. **Database**
   - Read replicas for analysis
   - Master-slave replication
   - Connection pooling

3. **Frontend**
   - CDN for static assets
   - Distributed hosting

### Vertical Scaling

1. **Hardware**
   - Increase JVM heap size
   - More CPU cores for processing
   - Faster storage (SSD)

2. **Optimization**
   - Profile and optimize hot spots
   - Cache frequently used data
   - Batch processing

## Deployment Architecture

### Development

```
Local Machine
├── Backend (port 8080)
├── Frontend (port 3000)
└── MySQL (port 3306)
```

### Production

```
Docker Registry
      ↓
Docker Compose / Kubernetes
      ├── Backend Container
      ├── Frontend Container (Nginx)
      └── MySQL Container
      ↓
Cloud Provider (AWS/Azure/GCP)
      ├── Container Orchestration
      ├── Load Balancer
      ├── Persistent Volume (DB)
      └── CDN
```

## Future Architecture Enhancements

1. **Microservices**
   - Separate analysis service
   - Independent scaling

2. **Message Queue**
   - Async processing with RabbitMQ
   - Background job workers

3. **Caching**
   - Redis for session storage
   - Distributed cache for skills

4. **Machine Learning**
   - TensorFlow for advanced NLP
   - Model serving (TF Serving)

5. **Real-time Features**
   - WebSocket for live updates
   - Server-sent events

---

For implementation details, refer to the specific module documentation.
