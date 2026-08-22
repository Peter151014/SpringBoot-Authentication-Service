# Authentication Service with Redis Rate Limiting

An enhanced Spring Boot authentication backend implementing JWT authentication, email OTP verification, Redis-based temporary data storage, OTP rate limiting, OTP cooldown, OTP verification limits, and login attempt protection.

## 🚀 Features

### Authentication

* User registration
* Email OTP verification
* User login
* JWT access token
* JWT refresh token
* Logout
* JWT blacklist
* Password encryption using Spring Security

### Redis

Redis is used for:

* Email OTP storage
* OTP expiration
* Refresh token storage
* JWT blacklist
* OTP request limiting
* OTP verification attempt limiting
* Login attempt tracking
* OTP cooldown

### Rate Limiting

This version adds Redis-based rate limiting to protect authentication endpoints.

Implemented protections include:

* OTP sending limit
* OTP resend cooldown
* OTP verification attempt limit
* Failed login attempt limit

## 🛠️ Technologies

* Java 17
* Spring Boot 4.0.7
* Spring Web
* Spring Security
* Spring Data JPA
* Spring Data Redis
* Spring Mail
* MySQL
* Redis
* JWT
* Maven
* Lombok

## 📁 Project Structure

```text
PasswordReset2/
│
├── pom.xml
│
└── src/
    └── main/
        ├── java/
        │   └── com/example/passwordreset2/
        │       ├── config/
        │       ├── controller/
        │       ├── dto/
        │       ├── exception/
        │       ├── model/
        │       ├── repository/
        │       └── service/
        │
        └── resources/
            └── application.properties
```

## 🔐 Registration & OTP Flow

```text
Client
   │
   ▼
POST /user/register
   │
   ▼
Validate User
   │
   ▼
Hash Password
   │
   ▼
Save User → MySQL
   │
   ▼
Generate OTP
   │
   ▼
Store OTP → Redis
   │
   ▼
Send OTP → Email
```

## 📧 OTP Verification

```text
Client
   │
   ▼
POST /user/verify
   │
   ▼
Read OTP → Redis
   │
   ▼
Validate OTP
   │
   ▼
Enable User
   │
   ▼
Delete OTP
```

## 🔑 Login Flow

```text
Client
   │
   ▼
POST /user/login
   │
   ▼
Check Login Attempts → Redis
   │
   ▼
Spring Security Authentication
   │
   ▼
Generate JWT Access Token
   │
   ▼
Generate Refresh Token
   │
   ▼
Store Refresh Token → Redis
```

## ⚡ Redis Rate Limiting

Redis is used to protect the authentication APIs from excessive requests.

### OTP Send Limit

The application tracks OTP requests and prevents excessive OTP generation.

```text
Request OTP
     │
     ▼
Check Redis Counter
     │
     ├── Limit reached → Reject
     │
     └── Limit available → Send OTP
```

### OTP Cooldown

Users must wait before requesting another OTP.

```text
Request OTP
    │
    ▼
60 Second Cooldown
    │
    ▼
Request Allowed
```

### OTP Verification Limit

Incorrect OTP attempts are tracked.

```text
OTP Verification
       │
       ▼
Check Attempts
       │
       ├── Limit reached → Reject
       │
       └── Attempts available → Verify OTP
```

### Login Attempt Protection

Failed login attempts are tracked using Redis.

Conceptually:

```text
LOGIN_ATTEMPTS:<email>
        │
        ├── attempt 1
        ├── attempt 2
        ├── attempt 3
        ├── attempt 4
        └── attempt 5
```

The application can reject further login attempts after the configured limit.

## 📊 Redis Sorted Set

Redis Sorted Sets can be used to track login attempts based on timestamps.

Concept:

```text
LOGIN_ATTEMPTS:<email>

score              value
--------------------------------
timestamp          login-attempt
timestamp          login-attempt
timestamp          login-attempt
```

Old entries can be removed according to the configured time window.

This allows the application to implement a sliding-window style rate limiter.

## 🗄️ Database

MySQL is used for permanent user data.

The database stores information such as:

* User ID
* Username
* Email
* Encrypted password
* Account status

JPA/Hibernate handles database operations.

## ⚙️ Configuration

**Never commit real credentials to GitHub.**

Use environment variables for:

* MySQL username
* MySQL password
* Gmail credentials
* JWT secret
* Database URL

Example:

```properties
spring.datasource.url=${MYSQL_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}

spring.mail.host=${MAIL_HOST}
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}

spring.data.redis.host=localhost
spring.data.redis.port=${REDIS_PORT}
```

Example:

```env
MYSQL_URL=jdbc:mysql://localhost:3306/password_reset
DB_USERNAME=root
DB_PASSWORD=your_database_password

JWT_SECRET=your_secure_jwt_secret

MAIL_HOST=smtp.gmail.com
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_gmail_app_password

REDIS_PORT=6379
```

Recommended `.gitignore`:

```gitignore
.env
target/
.idea/
*.iml
```

## 🧰 Requirements

Install:

* Java 17
* Maven
* MySQL
* Redis
* Gmail account with App Password

## ▶️ Running the Application

From the repository root:

```bash
cd PasswordReset2
mvn spring-boot:run
```

Make sure MySQL and Redis are running before starting the application.

Redis:

```text
localhost:6379
```

## 📡 API Endpoints

| Method | Endpoint         | Purpose          |
| ------ | ---------------- | ---------------- |
| POST   | `/user/register` | Register user    |
| POST   | `/user/verify`   | Verify email OTP |
| POST   | `/user/login`    | Login            |
| POST   | `/user/logout`   | Logout           |

## 🔒 Security Design

This project demonstrates:

* BCrypt password hashing
* JWT authentication
* Refresh tokens
* JWT blacklist
* Email OTP verification
* Redis TTL
* OTP rate limiting
* OTP cooldown
* OTP verification limits
* Login attempt limiting
* Redis Sorted Sets
* Input validation
* Global exception handling

## 🆚 What Makes PasswordReset2 Different?

`PasswordReset2` is an enhanced version of the original project.

```text
PasswordReset
      │
      ▼
Basic Authentication
      │
      ├── JWT
      ├── Email OTP
      ├── Password Reset
      └── Redis
```

The enhanced version adds:

```text
PasswordReset2
      │
      ▼
Authentication
      │
      ├── JWT
      ├── Email OTP
      ├── Redis
      │     ├── OTP Rate Limit
      │     ├── OTP Cooldown
      │     ├── OTP Attempt Limit
      │     └── Login Attempt Limit
      │
      └── Redis Sorted Set
             └── Login Attempt Tracking
```

## 🎯 Learning Objectives

The main goal of this project is to understand how Redis can be integrated with Spring Boot authentication systems.

The architecture is:

```text
Spring Boot
     │
     ├── REST API
     │
     ├── Spring Security
     │       └── JWT
     │
     ├── MySQL
     │       └── Permanent User Data
     │
     ├── Redis
     │       ├── OTP
     │       ├── Refresh Token
     │       ├── JWT Blacklist
     │       └── Rate Limiting
     │
     └── SMTP
             └── Email OTP
```

## 🚧 Future Improvements

* Password reset implementation
* Refresh token rotation
* Swagger/OpenAPI
* Docker Compose
* Integration tests
* Better rate-limit exception responses
* Centralized Redis key management
* Distributed rate limiting
* Production-ready configuration management

## 👨‍💻 Author

**Akhil Kodali**

Backend project focused on Spring Boot, Spring Security, JWT, Redis, MySQL, OTP verification, and rate limiting.
