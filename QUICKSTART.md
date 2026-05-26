# Quick Start Guide

Get up and running with Smart Resume Analyzer in 10 minutes!

## Prerequisites

Before you start, ensure you have:

- **Java 17+**: [Download](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- **MySQL 8.0**: [Download](https://dev.mysql.com/downloads/mysql/)
- **Node.js 18+**: [Download](https://nodejs.org/)
- **Git**: [Download](https://git-scm.com/)

## Quick Start (5 mins)

### 1. Clone/Setup Repository

```bash
cd c:\Users\Damodhar\OneDrive\Desktop\Projects\New\ folder\smart-resume-analyzer
```

### 2. Setup Database (1 min)

```bash
# Start MySQL
mysql -u root -p

# In MySQL console
CREATE DATABASE resume_analyzer;
EXIT;
```

### 3. Start Backend (2 mins)

```bash
cd backend

# Build (first time only - takes 2-3 mins)
mvn clean install

# Run
mvn spring-boot:run
```

**Wait for:**

```
Started ResumeAnalyzerApplication in X seconds
Tomcat started on port(s): 8080 with context path: '/api'
```

### 4. Start Frontend (2 mins)

```bash
# In new terminal
cd frontend

# Install dependencies (first time only)
npm install

# Run development server
npm run dev
```

**You should see:**

```
➜  Local:   http://localhost:3000/
```

## Test It Out (1 min)

1. **Open Browser**: `http://localhost:3000`
2. **Sign Up**: Create a test account
3. **Upload Resume**: Try uploading a PDF or DOCX file
4. **Analyze**: Paste a job description and click analyze
5. **View Results**: See match %, ATS score, and suggestions

---

## Common Quick Fixes

### Backend won't start?

```bash
# Check if MySQL is running
mysql -u root

# Check ports
lsof -i :8080

# Try killing existing process
kill -9 $(lsof -t -i:8080)
```

### Frontend won't start?

```bash
# Clear cache and reinstall
rm -rf node_modules
npm install
npm run dev

# Try different port
# Edit vite.config.js → port: 3001
```

### Can't connect to MySQL?

```bash
# Verify MySQL is running
# Windows:
net start MySQL80

# Mac:
brew services start mysql

# Linux:
sudo service mysql start
```

---

## Project Structure

```
smart-resume-analyzer/
├── backend/              ← Spring Boot App (Java)
├── frontend/             ← React App (JavaScript)
├── README.md            ← Full documentation
├── SETUP.md             ← Detailed setup
├── API_DOCUMENTATION.md ← API reference
└── ARCHITECTURE.md      ← Technical design
```

---

## Important Files to Know

### Backend

- **Config**: `backend/src/main/resources/application.yml`
- **Java Code**: `backend/src/main/java/com/smartresume/`
- **Build**: `backend/pom.xml`

### Frontend

- **Config**: `frontend/vite.config.js`
- **React Components**: `frontend/src/components/`
- **API Client**: `frontend/src/services/api.js`
- **Styling**: `frontend/index.html` (Tailwind CSS)

---

## Default Credentials

Create a test account:

- **Email**: test@example.com
- **Password**: Test@12345
- **Name**: Test User

---

## Next Steps

1. ✅ **Explore Features**: Upload a resume, analyze against job descriptions
2. 📖 **Read Docs**: Check `README.md` for full feature list
3. 🔧 **Customize**: Modify skill database in `SkillExtractionUtil.java`
4. 🚀 **Deploy**: See `SETUP.md` for production deployment

---

## API Endpoints Quick Reference

### Authentication

- `POST /auth/signup` - Create account
- `POST /auth/login` - Login
- `GET /auth/me` - Current user

### Resumes

- `POST /resumes/upload` - Upload resume
- `POST /resumes/analyze` - Analyze with job description
- `GET /resumes/history` - View resume history

**Base URL**: `http://localhost:8080/api`
**Auth Header**: `Authorization: Bearer {token}`

---

## Tips & Tricks

### Tip 1: Using Postman

1. Import API endpoints to Postman
2. Set `access_token` variable from login response
3. Use `{{access_token}}` in Authorization header

### Tip 2: Database Inspection

```sql
-- View all uploaded resumes
SELECT id, file_name, name FROM resumes;

-- View analysis results
SELECT * FROM resume_analyses;

-- Check database size
SELECT table_name, ROUND(((data_length + index_length) / 1024 / 1024), 2) AS Size_MB
FROM information_schema.TABLES
WHERE table_schema = 'resume_analyzer';
```

### Tip 3: Viewing Logs

```bash
# Backend logs
# They print to console in dev mode
# Look for ERROR, WARN, INFO messages

# Frontend errors
# Press F12 in browser for developer console
```

---

## Troubleshooting Checklist

- [ ] Java 17 installed? `java -version`
- [ ] MySQL running? Connect with `mysql -u root -p`
- [ ] Database created? `USE resume_analyzer;`
- [ ] Port 8080 free? `lsof -i :8080`
- [ ] Port 3000 free? `lsof -i :3000`
- [ ] Backend running? `http://localhost:8080/api/auth/login` (should respond)
- [ ] Frontend running? `http://localhost:3000` (should load)

---

## Performance Baseline

### Typical Performance

- **Resume Upload**: < 2 seconds
- **Resume Analysis**: < 3 seconds
- **History Load**: < 1 second
- **Page Load**: < 2 seconds

### If Slow?

1. Check MySQL connections
2. Check available RAM (NLP models use memory)
3. Check disk space
4. Monitor CPU usage during analysis

---

## Getting Help

**Error in Backend Logs?**
→ Check SETUP.md for common issues

**Need API Help?**
→ See API_DOCUMENTATION.md for endpoint details

**Architecture Questions?**
→ Read ARCHITECTURE.md for design patterns

**Still Stuck?**
→ Check stack traces and search error codes

---

## What's Next?

After quick start, explore:

1. Custom skill database modifications
2. Integration with job sites
3. Resume template suggestions
4. Interview preparation features
5. Hosting on cloud (AWS, Azure, GCP)

---

**Happy Resume Analyzing!** 🚀

For detailed documentation, see README.md
