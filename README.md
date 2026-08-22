# Password Reset & Authentication Service

A Spring Boot backend application implementing user registration, email OTP verification, JWT authentication, password reset, Redis-based temporary data storage, and secure password management.

## 🚀 Features

* User registration
* Email OTP verification
* User login
* JWT access token
* JWT refresh token
* Logout
* JWT blacklist
* Password encryption using BCrypt
* Forgot password
* Password reset using OTP
* OTP expiration using Redis TTL
* Refresh token storage using Redis
* Input validation
* Global exception handling

## 🛠️ Technologies

* Java 17
* Spring Boot 3.5.6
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
PasswordReset/
│
├── pom.xml
│
└── src/
    └── main/
        ├── java/
        │   └── com/example/passwordreset/
        │       ├── config/
        │       ├── controller/
        │       ├── dto/
        │       ├── exception/
        │       ├── model/
        │       ├── Repository/
        │       └── service/
        │
        └── resources/
            └── application.properties
```

## 🔐 Authentication Flow

### Registration

```text
Client
   │
   ▼
Register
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

### Email Verification

```text
Client
   │
   ▼
Verify OTP
   │
   ▼
Read OTP from Redis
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

### Login

```text
Client
   │
   ▼
Login
   │
   ▼
Spring Security
   │
   ▼
Generate Access Token
   │
   ▼
Generate Refresh Token
   │
   ▼
Store Refresh Token → Redis
```

## 🔑 Password Reset Flow

```text
Client
   │
   ▼
Forgot Password
   │
   ▼
Generate OTP
   │
   ▼
Store OTP → Redis
   │
   ▼
Send OTP → Email
   │
   ▼
Verify OTP
   │
   ▼
Validate New Password
   │
   ▼
Hash New Password
   │
   ▼
Update Password → MySQL
```

## ⚡ Redis Usage

Redis is used for temporary authentication data.

Examples:

```text
EMAIL_OTP_<email>       → OTP
PASSWORD_RESET_<email>  → Password reset OTP
REFRESH_TOKEN_<email>   → Refresh token
BLACKLIST_<token>       → Blacklisted JWT
```

OTP data uses TTL so that expired OTPs are automatically removed.

## 🗄️ Database

MySQL stores permanent user information.

Typical data includes:

* User ID
* Username
* Email
* Encrypted password
* Account status

Spring Data JPA and Hibernate are used for database operations.

## ⚙️ Configuration

**Do not commit passwords, JWT secrets, or Gmail credentials to GitHub.**

Use environment variables.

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

Example environment variables:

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

Add the following to `.gitignore`:

```gitignore
.env
target/
.idea/
*.iml
```

## 🧰 Requirements

Install the following:

* Java 17
* Maven
* MySQL
* Redis
* Gmail account with App Password

## ▶️ Running the Application

### 1. Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd Password-Reset-Authentication/PasswordReset
```

### 2. Start MySQL

Create the database:

```sql
CREATE DATABASE password_reset;
```

### 3. Start Redis

Make sure Redis is running:

```text
localhost:6379
```

### 4. Configure environment variables

Configure the required database, JWT, mail, and Redis variables.

### 5. Run the application

```bash
mvn spring-boot:run
```

## 📡 Main API Operations

| Operation        | Purpose                   |
| ---------------- | ------------------------- |
| Register         | Create a new user         |
| Verify OTP       | Verify email              |
| Login            | Authenticate user         |
| Logout           | Invalidate authentication |
| Forgot Password  | Start password reset      |
| Verify Reset OTP | Verify password reset OTP |
| Reset Password   | Set a new password        |

## 🔒 Security

This project demonstrates:

* BCrypt password hashing
* JWT authentication
* Refresh tokens
* JWT blacklist
* Email verification
* OTP expiration
* Redis TTL
* Password reset
* Input validation
* Exception handling

## 🎯 Learning Objectives

The purpose of this project is to understand how authentication systems can be built using:

```text
Spring Boot
    │
    ├── REST API
    │
    ├── Spring Security
    │       └── JWT
    │
    ├── MySQL
    │       └── Permanent Data
    │
    ├── Redis
    │       ├── OTP
    │       ├── Refresh Token
    │       └── JWT Blacklist
    │
    └── SMTP
            └── Email OTP
```

## 🚧 Future Improvements

* Refresh token rotation
* Swagger/OpenAPI documentation
* Docker Compose
* Integration testing
* Improved logging
* Production-ready secret management
* Redis-based rate limiting

## 👨‍💻 Author

**Akhil Kodali**

Spring Boot backend project focused on authentication, JWT, Redis, MySQL, and secure password management.
