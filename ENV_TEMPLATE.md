# Environment Variables Template

## Backend Configuration (.env or application.yml)

### Database

```properties
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/resume_analyzer
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_password
SPRING_DATASOURCE_DRIVER_CLASS_NAME=com.mysql.cj.jdbc.Driver
```

### JPA/Hibernate

```properties
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT=org.hibernate.dialect.MySQL8Dialect
SPRING_JPA_SHOW_SQL=false
```

### JWT Configuration

```properties
JWT_SECRET=your_super_secret_key_here_make_it_long_and_strong_for_production_environment
JWT_EXPIRATION=86400000
```

### File Upload

```properties
SPRING_SERVLET_MULTIPART_MAX_FILE_SIZE=10MB
SPRING_SERVLET_MULTIPART_MAX_REQUEST_SIZE=10MB
```

### Server

```properties
SERVER_PORT=8080
SERVER_SERVLET_CONTEXT_PATH=/api
```

### Logging

```properties
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_SMARTRESUME=DEBUG
```

---

## Frontend Configuration (.env.local or .env)

### API Configuration

```
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_NAME=Smart Resume Analyzer
VITE_APP_VERSION=1.0.0
```

### Feature Flags

```
VITE_ENABLE_ANALYTICS=false
VITE_ENABLE_DEBUG=true
```

---

## Production Configuration

### Backend (application-prod.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASSWORD}

  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        jdbc:
          batch_size: 20

server:
  port: 8080
  servlet:
    context-path: /api
  compression:
    enabled: true

jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION:86400000}

logging:
  level:
    root: WARN
    com.smartresume: INFO
```

### Frontend (.env.production)

```
VITE_API_BASE_URL=https://api.resumeanalyzer.com/api
VITE_APP_NAME=Smart Resume Analyzer
VITE_ENABLE_DEBUG=false
```

---

## Docker Environment Variables

### .env.docker

```
COMPOSE_PROJECT_NAME=smart-resume-analyzer
MYSQL_ROOT_PASSWORD=root_password
MYSQL_DATABASE=resume_analyzer
MYSQL_USER=resume_user
MYSQL_PASSWORD=user_password

SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/resume_analyzer
SPRING_DATASOURCE_USERNAME=resume_user
SPRING_DATASOURCE_PASSWORD=user_password

JWT_SECRET=docker_jwt_secret_key_for_testing_purposes_only
```

---

## Development vs Production

| Variable          | Development | Production       |
| ----------------- | ----------- | ---------------- |
| LOGGING_LEVEL     | DEBUG       | WARN             |
| JWT_EXPIRATION    | 1 hour      | 24 hours         |
| DB_HOST           | localhost   | env-specific     |
| CORS_ORIGINS      | \*          | specific domains |
| VITE_ENABLE_DEBUG | true        | false            |

---

## Security Best Practices

1. **Never commit .env files** - Use template files
2. **Use strong JWT secrets** - At least 32 characters
3. **Rotate secrets regularly** - Especially in production
4. **Use environment variables** - Don't hardcode sensitive data
5. **Encrypt database passwords** - Use configuration encryption
6. **Use HTTPS** - In production only
7. **Validate all inputs** - On both frontend and backend

---

## Setting Environment Variables

### Linux/Mac

```bash
export DB_HOST=localhost
export DB_USER=admin
export JWT_SECRET="your_secret_key_here"
```

### Windows (PowerShell)

```powershell
$env:DB_HOST="localhost"
$env:DB_USER="admin"
$env:JWT_SECRET="your_secret_key_here"
```

### Docker Compose

```bash
docker-compose --env-file .env.docker up
```

---

For more information, see the main README.md or SETUP.md
