# DogApp Backend

DogApp Backend is a Spring Boot API service for the DogApp project. The current implementation focuses on email/password registration, PostgreSQL persistence, and BCrypt password hashing.

## Tech Stack

- Java 21
- Spring Boot 4.1
- Spring Web MVC
- Spring Security
- MyBatis-Plus
- PostgreSQL
- Lombok
- Maven Wrapper

## Requirements

- JDK 21
- PostgreSQL
- IntelliJ IDEA or another Java IDE

You do not need to install Maven globally if the Maven Wrapper works in your environment.

## Environment Variables

The application reads database configuration from environment variables:

```env
DB_URL=jdbc:postgresql://localhost:5432/pepi_dogo?currentSchema=dogapp_db
DB_USERNAME=postgres
DB_PASSWORD=your_password
```

In IntelliJ IDEA, open the run configuration and add them in **Environment variables**:

```text
DB_URL=jdbc:postgresql://localhost:5432/pepi_dogo?currentSchema=dogapp_db;DB_USERNAME=postgres;DB_PASSWORD=your_password
```

The `currentSchema=dogapp_db` part makes PostgreSQL use the `dogapp_db` schema by default.

## Configuration

The main configuration file is:

```text
src/main/resources/application.yml
```

Current datasource configuration:

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
```

Do not commit local passwords or private `.env` files to Git.

## Database

The project expects a PostgreSQL database named `pepi_dogo` with a schema named `dogapp_db`.

Current `users` table:

```sql
CREATE TABLE dogapp_db.users (
  id BIGSERIAL PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  password_hash VARCHAR(255),
  name VARCHAR(100),
  avatar_url TEXT,
  google_sub VARCHAR(255) UNIQUE,
  auth_provider VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
  role VARCHAR(30) NOT NULL DEFAULT 'USER',
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  last_login_at TIMESTAMPTZ,

  CONSTRAINT users_auth_provider_check
    CHECK (auth_provider IN ('LOCAL', 'GOOGLE')),

  CONSTRAINT users_role_check
    CHECK (role IN ('USER', 'ADMIN'))
);
```
## Redis
``` docker+redis
docker run -d
  --name dogapp-redis
  -p 6380:6379 
  -v dogapp-redis-data:/data
  redis:7-alpine
  redis-server --appendonly yes --requirepass "1234"
  
```

## Run Locally

From the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

Or run `DogAppBackendApplication` directly from IntelliJ IDEA.

## Build

```powershell
.\mvnw.cmd clean compile
```

## API

### Register

```http
POST /registrer
Content-Type: application/json
```

Request body:

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

Success response:

```json
{
  "code": 1,
  "msg": "success",
  "data": null
}
```

Passwords are stored as BCrypt hashes in the `password_hash` column.

## Project Structure

```text
src/main/java/com/tunkbook/dogapp
+-- config        # Spring configuration
+-- constant      # Shared constants
+-- controller    # REST controllers
+-- dto           # Request/response DTOs
+-- exception     # Custom exceptions
+-- mapper        # MyBatis-Plus mappers
+-- pojo          # Entity and result classes
+-- service       # Business logic
```

## Notes

- The current registration endpoint path is `/registrer`.
- Passwords should never be stored in plain text.
- Use BCrypt through Spring Security's `PasswordEncoder`.
- Keep database credentials outside Git.
