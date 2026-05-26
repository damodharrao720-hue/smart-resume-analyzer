# Setup and Installation Guide

## Prerequisites Checklist

- [ ] Java 17 or higher installed
- [ ] MySQL 8.0 installed and running
- [ ] Node.js 18+ installed
- [ ] npm or yarn package manager
- [ ] Git (for version control)

## Step-by-Step Installation

### Step 1: Backend Setup

#### 1.1 Navigate to Backend Directory

```bash
cd backend
```

#### 1.2 Configure MySQL Database

```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE resume_analyzer CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create application user (optional but recommended)
CREATE USER 'resume_user'@'localhost' IDENTIFIED BY 'secure_password';
GRANT ALL PRIVILEGES ON resume_analyzer.* TO 'resume_user'@'localhost';
FLUSH PRIVILEGES;
```

#### 1.3 Update Application Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/resume_analyzer
    username: resume_user # or root
    password: secure_password # your password
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto:
        create-drop # First run only
        # Then change to: update
```

#### 1.4 Build Backend

```bash
mvn clean install
```

**Expected Output**: BUILD SUCCESS

#### 1.5 Run Backend

```bash
mvn spring-boot:run
```

**Expected Output**:

```
Started ResumeAnalyzerApplication in X seconds
Tomcat started on port(s): 8080 with context path: '/api'
```

### Step 2: Frontend Setup

#### 2.1 Navigate to Frontend Directory

```bash
cd ../frontend
```

#### 2.2 Install Dependencies

```bash
npm install
```

**Expected Output**: Latest packages installed

#### 2.3 Start Development Server

```bash
npm run dev
```

**Expected Output**:

```
  VITE v5.x ready in XXX ms

  ➜  Local:   http://localhost:3000/
  ➜  press h to show help
```

## Verification

### Backend Verification

```bash
# Check if backend is running
curl http://localhost:8080/api/auth/login

# Should return 405 (Method Not Allowed) or similar REST error
# This means the server is responding
```

### Frontend Verification

- Open browser and go to `http://localhost:3000`
- You should see the login page
- Try creating a new account

## Common Issues and Solutions

### Issue 1: MySQL Connection Error

```
ERROR: Unknown server host 'localhost'
```

**Solution**:

```bash
# Check if MySQL is running
mysql -u root -p

# If not running, start MySQL service
# On Windows
net start MySQL80

# On Mac
brew services start mysql

# On Linux
sudo service mysql start
```

### Issue 2: Port Already in Use

```
ERROR 2003 (HY000): Can't connect to MySQL server on 'localhost'
```

**Solution**:

```bash
# Change port in application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/resume_analyzer
```

### Issue 3: Maven Build Failure

```
[ERROR] COMPILATION ERROR
```

**Solution**:

```bash
# Clean and rebuild
mvn clean
mvn install -DskipTests

# If still failing, check Java version
java -version  # Should be 17+
```

### Issue 4: React Port Already in Use

```
Error: port 3000 is already in use
```

**Solution**:

```bash
# In frontend directory, modify vite.config.js
export default defineConfig({
  server: {
    port: 3001,  // Change to different port
    ...
  },
});
```

## First Time User Guide

### 1. Create Account

1. Go to `http://localhost:3000`
2. Click "Sign up"
3. Fill in your details
4. Click "Sign Up"

### 2. Upload Resume

1. Log in with your credentials
2. Go to "Upload Resume" tab
3. Drag and drop or select a PDF/DOCX file
4. Click "Upload Resume"

### 3. Analyze Resume

1. After uploading, you'll be in the Analysis tab
2. Paste a job description
3. Click "Analyze Resume"
4. View results: Match %, ATS Score, Suggestions

### 4. View History

1. Click "History" tab
2. See all uploaded resumes
3. Click any resume to re-analyze

## Production Build

### Backend

```bash
cd backend
mvn clean package -DskipTests
java -jar target/resume-analyzer-1.0.0.jar
```

### Frontend

```bash
cd frontend
npm run build
# Deploy the 'dist' folder to web server
```

## Docker Deployment (Optional)

### Backend Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/resume-analyzer-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Frontend Dockerfile

```dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

## Performance Tuning

### Backend

```yaml
# In application.yml for production
spring:
  jpa:
    properties:
      hibernate:
        jdbc:
          batch_size: 20
        fetch_size: 50
        use_sql_comments: true
```

### Database

```sql
-- Add indexes for better performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_resume_user ON resumes(user_id);
CREATE INDEX idx_analysis_resume ON resume_analyses(resume_id);
```

## Monitoring

### Backend Logs

```bash
# View real-time logs
tail -f logs/application.log
```

### Database Usage

```sql
-- Check database size
SELECT table_name, ROUND(((data_length + index_length) / 1024 / 1024), 2) AS Size_MB
FROM information_schema.TABLES
WHERE table_schema = 'resume_analyzer';
```

## Rollback Procedure

If anything goes wrong:

```bash
# Backend - restore database
mysql -u root -p resume_analyzer < backup.sql

# Frontend - revert node_modules
rm -rf node_modules
npm install
```

---

For more help, refer to README.md or check the component documentation.
