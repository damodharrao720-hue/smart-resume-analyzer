# Smart Resume Analyzer

A comprehensive web application for intelligent resume analysis and ATS (Applicant Tracking System) optimization.

## Features

### Core Features

- ✅ Resume Upload (PDF/DOCX)
- ✅ Automatic Text Extraction
- ✅ Section Identification (Name, Skills, Education, Experience, Contact)
- ✅ NLP-based Skill Extraction
- ✅ Job Description Matching
- ✅ ATS Score Calculation
- ✅ Actionable Suggestions
- ✅ Clean Dashboard

### Bonus Features

- ✅ Authentication (Login/Signup)
- ✅ Rate Limiting
- ✅ Resume History
- ✅ Custom Keyword Tracking

## Project Structure

```
smart-resume-analyzer/
├── backend/                          # Java Spring Boot Backend
│   ├── src/
│   │   └── main/
│   │       ├── java/com/smartresume/
│   │       │   ├── controller/      # REST Controllers
│   │       │   ├── service/         # Business Logic
│   │       │   ├── entity/          # JPA Entities
│   │       │   ├── repository/      # Data Access Layer
│   │       │   ├── dto/             # Data Transfer Objects
│   │       │   ├── util/            # Utility Classes
│   │       │   ├── security/        # Security Config
│   │       │   └── config/          # Spring Configuration
│   │       └── resources/
│   │           └── application.yml  # Config File
│   └── pom.xml                      # Maven Config
│
└── frontend/                         # React Frontend
    ├── src/
    │   ├── components/              # React Components
    │   ├── pages/                   # Page Components
    │   ├── services/                # API Services
    │   ├── context/                 # Context API
    │   ├── utils/                   # Utilities
    │   ├── styles/                  # CSS/Tailwind
    │   ├── App.jsx
    │   └── main.jsx
    ├── public/                      # Static Assets
    ├── vite.config.js
    ├── index.html
    └── package.json
```

## Tech Stack

### Backend

- **Framework**: Spring Boot 3.2
- **Language**: Java 17
- **Database**: MySQL 8.0
- **APIs**: REST
- **Authentication**: JWT + Spring Security
- **File Processing**: Apache PDFBox, Apache POI
- **NLP**: Stanford CoreNLP, OpenNLP
- **Rate Limiting**: Bucket4j

### Frontend

- **Framework**: React 18.2
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **HTTP Client**: Axios
- **Routing**: React Router v6
- **Icons**: Lucide React

## Setup Instructions

### Prerequisites

- Java 17+
- MySQL 8.0
- Node.js 18+
- npm or yarn

### Backend Setup

1. **Clone and navigate to backend**

   ```bash
   cd backend
   ```

2. **Install dependencies**

   ```bash
   mvn clean install
   ```

3. **Configure Database**
   Update `src/main/resources/application.yml`:

   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/resume_analyzer
       username: root
       password: your_password
   ```

4. **Create Database**

   ```sql
   CREATE DATABASE resume_analyzer;
   ```

5. **Run the application**

   ```bash
   mvn spring-boot:run
   ```

   Server will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend**

   ```bash
   cd frontend
   ```

2. **Install dependencies**

   ```bash
   npm install
   ```

3. **Start development server**

   ```bash
   npm run dev
   ```

   Application will be available on `http://localhost:3000`

## API Endpoints

### Authentication

- `POST /api/auth/login` - User login
- `POST /api/auth/signup` - User registration
- `GET /api/auth/me` - Get current user
- `POST /api/auth/logout` - User logout

### Resume Operations

- `POST /api/resumes/upload` - Upload resume
- `POST /api/resumes/analyze` - Analyze resume against job description
- `GET /api/resumes/history` - Get user's resume history
- `GET /api/resumes/{resumeId}` - Get resume details
- `GET /api/resumes/rate-limit/remaining` - Check rate limit

## Database Schema

### Users Table

```sql
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  role VARCHAR(50) DEFAULT 'USER',
  active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP
);
```

### Resumes Table

```sql
CREATE TABLE resumes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_type VARCHAR(10) NOT NULL,
  raw_text LONGTEXT NOT NULL,
  name VARCHAR(255) NOT NULL,
  skills LONGTEXT,
  education LONGTEXT,
  experience LONGTEXT,
  contact LONGTEXT,
  uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Resume Analysis Table

```sql
CREATE TABLE resume_analyses (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  resume_id BIGINT NOT NULL,
  job_description LONGTEXT,
  match_percentage INT,
  ats_score INT,
  suggestions LONGTEXT,
  extracted_keywords LONGTEXT,
  analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (resume_id) REFERENCES resumes(id)
);
```

## Key Components

### Backend Services

**AuthService**: Handles user authentication and JWT tokenization
**ResumeAnalysisService**: Orchestrates resume parsing and analysis
**FileExtractionUtil**: Extracts text from PDF and DOCX files
**TextProcessingUtil**: Performs NLP-based text processing
**SkillExtractionUtil**: Identifies and extracts skills
**ATSScoreCalculator**: Calculates ATS scores and suggestions
**JwtTokenProvider**: Manages JWT tokens
**RateLimitService**: Implements rate limiting

### Frontend Components

**AuthContext**: Global authentication state management
**Login/Signup**: Authentication pages
**Dashboard**: Main application interface
**ResumeUpload**: File upload component
**ResumeHistory**: Resume history management
**ResumeAnalysis**: Analysis results display

## Features in Detail

### 1. Resume Upload

- Supports PDF and DOCX formats
- File size limit: 10MB
- Automatic text extraction
- Error handling for corrupted files

### 2. Text Extraction

- Email and phone extraction
- Section identification (education, experience, skills)
- Name extraction from header
- URL extraction

### 3. Skill Extraction

- Predefined skill database (100+ skills)
- Categories: Languages, Frameworks, Tools, Databases, Cloud
- Case-insensitive matching
- Fuzzy matching for variations

### 4. Job Matching

- Skill-based matching algorithm
- Keyword frequency analysis
- Missing skills identification
- Match percentage calculation

### 5. ATS Score

- Keyword optimization (40 points)
- Formatting assessment (20 points)
- Structure/content analysis (30 points)
- Relevance scoring (10 points)
- Total: 0-100 scale

### 6. Suggestions

- Skill recommendations
- Keyword suggestions for ATS
- Formatting improvements
- Content enhancement tips
- Priority-based ranking

### 7. Rate Limiting

- 100 requests per user per minute
- Bucket4j implementation
- Graceful error handling

## Performance Optimization

- Lazy loading for resume history
- Caching for skill database
- Async analysis processing
- Optimized NLP model loading
- Database indexing on key columns

## Security Features

- JWT-based authentication
- Password hashing with BCrypt
- CORS configuration
- SQL injection prevention
- File type validation
- Input sanitization
- Rate limiting

## Future Enhancements

- [ ] Multiple language support
- [ ] Advanced NLP with transformers
- [ ] Resume template suggestions
- [ ] Interview preparation module
- [ ] Salary prediction
- [ ] Company insights
- [ ] Real-time collaboration
- [ ] Export functionality (PDF, DOCX)
- [ ] Email integration
- [ ] Mobile app

## Troubleshooting

### Common Issues

**Database Connection Error**

- Ensure MySQL is running
- Check credentials in application.yml
- Verify database exists

**CORS Errors**

- Check frontend URL in CorsConfig
- Ensure backend is running on 8080

**File Upload Issues**

- Verify file format (PDF/DOCX only)
- Check file size (max 10MB)
- Ensure proper permissions

## License

MIT License

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## Support

For issues or questions, please open an issue on GitHub or contact the development team.

---

**Smart Resume Analyzer** - Making resume optimization intelligent and accessible.
