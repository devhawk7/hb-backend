# JobBoard Backend - Complete Project Documentation

## Project Overview

**Project Name:** JobBoard Backend  
**Version:** 1.0.0  
**Description:** Production-ready backend for a Job & Internship Board platform targeting students in Uzbekistan  
**Technology Stack:** Spring Boot 4.0.1, Java 17, PostgreSQL, JWT Authentication, Spring Security  
**Build Tool:** Maven  
**API Documentation:** OpenAPI 3 / Swagger UI

---

## 1. Project Architecture

### Layered Architecture Pattern

The application follows a **clean layered architecture** with clear separation of concerns:

```
┌─────────────────────────────┐
│   REST Controllers          │  (HTTP API Endpoints)
├─────────────────────────────┤
│   Services/Business Logic   │  (Core Business Rules)
├─────────────────────────────┤
│   Repositories              │  (Data Access Layer)
├─────────────────────────────┤
│   Entities/Domain Models    │  (Database Entities)
├─────────────────────────────┤
│   Security & Config         │  (Cross-cutting Concerns)
└─────────────────────────────┘
```

### Package Structure

```
src/main/java/com/jobboard/
├── controller/           # REST Controllers
├── service/              # Business Logic Interfaces
├── service/impl/         # Service Implementations
├── repository/           # Data Access Layer (Spring Data JPA)
├── entity/               # JPA Entity Classes
├── security/             # JWT & Spring Security Config
├── config/               # Application Configuration
├── dto/
│   ├── request/         # Request DTOs
│   └── response/        # Response DTOs
├── mapper/               # Object Mappers (Entity ↔ DTO)
├── exception/            # Custom Exceptions & Global Handler
└── JobBoardApplication.java  # Main Spring Boot Application
```

---

## 2. Dependencies & Frameworks

### Core Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| Spring Boot | 4.0.1 | Application Framework |
| Spring Web | Latest | REST API Support |
| Spring Security | Latest | Authentication & Authorization |
| Spring Data JPA | Latest | Database ORM |
| Jakarta Persistence | 6.0+ | JPA Annotations (jakarta.persistence.*) |
| PostgreSQL Driver | Latest | Database Connection |
| Flyway | Latest | Database Migrations |
| JJWT | 0.11.5 | JWT Token Generation/Validation |
| Lombok | Latest | Reduce Boilerplate Code |
| SpringDoc OpenAPI | 3.0.0 | Swagger/OpenAPI Documentation |
| Spring Validation | Latest | Bean Validation (JSR-380) |
| Spring Actuator | Latest | Production Monitoring & Health Checks |
| Spring DevTools | Latest | Hot Reload in Development |

---

## 3. Database Schema & Entities

### 3.1 Core Entities

#### **User Entity**
```java
@Entity
@Table(name = "users")
```
- **Purpose:** Core user account representing students, companies, or admins
- **Key Fields:**
  - `id` (PK): Long, Auto-generated
  - `email` (UK): String, Unique email address
  - `password`: String, BCrypt-encoded
  - `firstName`: String
  - `lastName`: String
  - `roles`: Set<Role>, ManyToMany relationship
  - `studentProfile`: OneToOne relationship (optional)
  - `companyProfile`: OneToOne relationship (optional)

**Relationships:**
- ManyToMany → Role (via `users_roles` join table)
- OneToOne → StudentProfile (cascade delete enabled)
- OneToOne → CompanyProfile (cascade delete enabled)

---

#### **Role Entity**
```java
@Entity
@Table(name = "roles")
```
- **Purpose:** Role definitions for RBAC (Role-Based Access Control)
- **Key Fields:**
  - `id` (PK): Long, Auto-generated
  - `name` (UK): String, Role name (e.g., "ROLE_STUDENT", "ROLE_COMPANY", "ROLE_ADMIN")

**Supported Roles:**
1. `ROLE_STUDENT` - Can view jobs, apply to jobs, manage applications
2. `ROLE_COMPANY` - Can create/edit/delete jobs, view applicants
3. `ROLE_ADMIN` - Can delete users, delete jobs, manage platform

---

#### **Job Entity**
```java
@Entity
@Table(name = "jobs")
```
- **Purpose:** Job/Internship listings posted by companies
- **Key Fields:**
  - `id` (PK): Long, Auto-generated
  - `company` (FK): User, ManyToOne relationship (company that posted the job)
  - `title`: String, Job title
  - `location`: String, Job location
  - `employmentType`: String, Full-time, Part-time, Internship, etc.
  - `description`: String (3000 chars), Detailed job description
  - `category`: String, Job category
  - `createdAt`: LocalDateTime, Timestamp
  - `published`: Boolean, Publication status

**Relationships:**
- ManyToOne → User (company)
- OneToMany → Application (job applications)

---

#### **Application Entity**
```java
@Entity
@Table(name = "applications")
```
- **Purpose:** Student applications to job postings
- **Key Fields:**
  - `id` (PK): Long, Auto-generated
  - `job` (FK): Job, ManyToOne relationship
  - `student` (FK): User, ManyToOne relationship
  - `appliedAt`: LocalDateTime, Application timestamp
  - `status`: String, Application status (PENDING, ACCEPTED, REJECTED, WITHDRAWN)
  - `coverletter`: String (2000 chars), Optional cover letter

**Relationships:**
- ManyToOne → Job
- ManyToOne → User (student)

---

#### **StudentProfile Entity**
```java
@Entity
@Table(name = "student_profiles")
```
- **Purpose:** Extended profile information for student users
- **Key Fields:**
  - `id` (PK): Long, Auto-generated
  - `user` (FK/UK): User, OneToOne relationship
  - `university`: String, University name
  - `degree`: String, Degree program
  - `major`: String, Field of study
  - `gpa`: BigDecimal, Grade Point Average
  - `resume`: String (5000 chars), Resume/CV text
  - `skills`: String (2000 chars), Comma-separated skills
  - `bio`: String (1000 chars), Personal bio

**Relationships:**
- OneToOne → User

---

#### **CompanyProfile Entity**
```java
@Entity
@Table(name = "company_profiles")
```
- **Purpose:** Extended profile information for company users
- **Key Fields:**
  - `id` (PK): Long, Auto-generated
  - `user` (FK/UK): User, OneToOne relationship
  - `companyName`: String, Official company name
  - `industry`: String, Industry sector
  - `website`: String, Company website URL
  - `description`: String (2000 chars), Company description
  - `location`: String, Headquarters location
  - `employees`: String, Number of employees
  - `founded`: Integer, Year founded

**Relationships:**
- OneToOne → User

---

### 3.2 Database Relationships Diagram

```
┌─────────────┐
│    ROLES    │
├─────────────┤
│ id (PK)     │
│ name (UK)   │
└──────┬──────┘
       │ ManyToMany
       │ (via users_roles)
       │
┌──────▼──────────────────────┐
│         USERS               │
├─────────────────────────────┤
│ id (PK)                     │
│ email (UK)                  │
│ password                    │
│ firstName, lastName         │
└─┬────────────────┬────────┬─┘
  │ OneToOne       │        │
  │                │        │ OneToMany
  ▼                │        ▼
┌──────────────┐   │    ┌──────────┐
│STUDENT_      │   │    │  JOBS    │
│PROFILES      │   │    ├──────────┤
└──────────────┘   │    │ id (PK)  │
                   │    │ company_ │
                   │    │ id (FK)  │
                   │    │ title    │
        ┌──────────┘    │ published│
        │               └────┬─────┘
        ▼                    │ OneToMany
┌──────────────────┐         ▼
│COMPANY_PROFILES  │    ┌──────────────┐
├──────────────────┤    │APPLICATIONS  │
│ id (PK)          │    ├──────────────┤
│ user_id (FK/UK)  │    │ id (PK)      │
│ companyName      │    │ job_id (FK)  │
│ website          │    │ student_...  │
│ description      │    │ (FK)         │
└──────────────────┘    │ appliedAt    │
                        │ status       │
                        └──────────────┘
```

---

## 4. Controllers & Endpoints

### 4.1 Authentication Controller (`/auth`)

**Purpose:** User registration and login

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/auth/register` | ❌ | Register new user (student/company/admin) |
| POST | `/auth/login` | ❌ | Authenticate & get JWT token |

**Request/Response Examples:**

```json
POST /auth/register
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "roles": ["ROLE_STUDENT"]
}
Response: { "success": true, "message": "Registration successful" }
```

```json
POST /auth/login
{
  "email": "john@example.com",
  "password": "SecurePass123"
}
Response: { "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." }
```

---

### 4.2 Job Controller (`/jobs`)

**Purpose:** Job posting management and job search

| Method | Endpoint | Auth | Role Required | Purpose |
|--------|----------|------|---------------|---------|
| GET | `/jobs` | ❌ | - | Get all published jobs |
| GET | `/jobs/{id}` | ❌ | - | Get job by ID |
| POST | `/jobs` | ✅ | ROLE_COMPANY | Create new job posting |
| PUT | `/jobs/{id}` | ✅ | ROLE_COMPANY | Update job posting |
| DELETE | `/jobs/{id}` | ✅ | ROLE_COMPANY | Delete job posting |
| POST | `/jobs/{id}/apply` | ✅ | ROLE_STUDENT | Apply to job |
| GET | `/jobs/company/{id}/applicants` | ✅ | ROLE_COMPANY | Get job applicants |

**Request/Response Examples:**

```json
POST /jobs
Authorization: Bearer <token>
{
  "title": "Senior Java Developer",
  "location": "Tashkent",
  "employmentType": "Full-time",
  "description": "We are looking for...",
  "category": "IT"
}
Response: 
{
  "id": 1,
  "title": "Senior Java Developer",
  "location": "Tashkent",
  "employmentType": "Full-time",
  "description": "We are looking for...",
  "category": "IT",
  "createdAt": "2025-05-29T10:30:00",
  "published": true
}
```

```json
POST /jobs/1/apply
Authorization: Bearer <student_token>
{
  "coverLetter": "I am very interested in this position..."
}
Response: { "success": true, "message": "Application submitted successfully" }
```

---

### 4.3 Student Controller (`/student`)

**Purpose:** Student profile management

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/student/profile` | ✅ | Get own student profile |
| PUT | `/student/profile` | ✅ | Update student profile |
| GET | `/student/applications` | ✅ | Get own applications |

**Request/Response Examples:**

```json
PUT /student/profile
Authorization: Bearer <token>
{
  "university": "National University of Uzbekistan",
  "degree": "Bachelor",
  "major": "Computer Science",
  "gpa": 3.8,
  "resume": "I am...",
  "skills": "Java, Spring Boot, PostgreSQL",
  "bio": "Passionate developer"
}
Response: { "success": true, "message": "Profile updated successfully" }
```

---

### 4.4 Company Controller (`/company`)

**Purpose:** Company profile management

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/company/profile` | ✅ | Get own company profile |
| PUT | `/company/profile` | ✅ | Update company profile |

**Request/Response Examples:**

```json
PUT /company/profile
Authorization: Bearer <token>
{
  "companyName": "Tech Corp Uzbekistan",
  "industry": "Software Development",
  "website": "https://techcorp.uz",
  "description": "Leading tech company in Central Asia",
  "location": "Tashkent",
  "employees": "500+",
  "founded": 2015
}
Response: { "success": true, "message": "Profile updated successfully" }
```

---

### 4.5 Admin Controller (`/admin`)

**Purpose:** Platform administration

| Method | Endpoint | Auth | Role Required | Purpose |
|--------|----------|------|---------------|---------|
| GET | `/admin/users` | ✅ | ROLE_ADMIN | Get all users |
| DELETE | `/admin/users/{id}` | ✅ | ROLE_ADMIN | Delete user |
| DELETE | `/admin/jobs/{id}` | ✅ | ROLE_ADMIN | Delete job |

---

## 5. Services & Business Logic

### 5.1 Service Classes

#### **AuthService / AuthServiceImpl**
**Responsibilities:**
- User registration with role assignment
- JWT token generation & authentication
- Password encoding using BCrypt
- Email validation & duplicate check

**Key Methods:**
- `authenticate(LoginRequest)` → AuthResponse
- `register(RegisterRequest)` → void

---

#### **JobService / JobServiceImpl**
**Responsibilities:**
- Create, update, delete job postings (ROLE_COMPANY only)
- Retrieve all jobs or specific job details
- Handle job applications from students
- Track job applicants for companies

**Key Methods:**
- `getAllJobs()` → List<JobResponse>
- `getJobById(id)` → JobResponse
- `createJob(request, companyEmail)` → JobResponse
- `updateJob(id, request, companyEmail)` → JobResponse
- `deleteJob(id, companyEmail)` → void
- `applyToJob(jobId, request, studentEmail)` → void
- `getApplicants(jobId, companyEmail)` → List<ApplicantResponse>

---

#### **StudentService / StudentServiceImpl**
**Responsibilities:**
- Manage student profile (view, update)
- Retrieve student applications
- Fetch student resume & skills

**Key Methods:**
- `getProfile(email)` → StudentProfileResponse
- `updateProfile(email, request)` → StudentProfileResponse
- `getApplications(email)` → List<ApplicationResponse>

---

#### **CompanyService / CompanyServiceImpl**
**Responsibilities:**
- Manage company profile (view, update)
- Retrieve company jobs
- Track applications received

**Key Methods:**
- `getProfile(email)` → CompanyProfileResponse
- `updateProfile(email, request)` → CompanyProfileResponse

---

#### **AdminService / AdminServiceImpl**
**Responsibilities:**
- User management (delete users)
- Job management (delete jobs)
- Platform moderation

**Key Methods:**
- `getUsers()` → List<UserResponse>
- `deleteUser(id)` → void
- `deleteJob(id)` → void

---

## 6. Data Transfer Objects (DTOs)

### 6.1 Request DTOs

**LoginRequest**
```java
{
  "email": String,
  "password": String
}
```

**RegisterRequest**
```java
{
  "firstName": String,
  "lastName": String,
  "email": String,
  "password": String,
  "roles": Set<String>
}
```

**JobRequest**
```java
{
  "title": String,
  "location": String,
  "employmentType": String,
  "description": String,
  "category": String
}
```

**ApplyJobRequest**
```java
{
  "coverLetter": String
}
```

**StudentProfileRequest**
```java
{
  "university": String,
  "degree": String,
  "major": String,
  "gpa": BigDecimal,
  "resume": String,
  "skills": String,
  "bio": String
}
```

**CompanyProfileRequest**
```java
{
  "companyName": String,
  "industry": String,
  "website": String,
  "description": String,
  "location": String,
  "employees": String,
  "founded": Integer
}
```

---

### 6.2 Response DTOs

**AuthResponse**
```java
{
  "token": String  // JWT Token
}
```

**ApiResponse**
```java
{
  "success": Boolean,
  "message": String
}
```

**JobResponse**
```java
{
  "id": Long,
  "companyName": String,
  "title": String,
  "location": String,
  "employmentType": String,
  "description": String,
  "category": String,
  "createdAt": LocalDateTime,
  "published": Boolean
}
```

**StudentProfileResponse**
```java
{
  "firstName": String,
  "lastName": String,
  "email": String,
  "university": String,
  "degree": String,
  "major": String,
  "gpa": BigDecimal,
  "resume": String,
  "skills": String,
  "bio": String
}
```

**CompanyProfileResponse**
```java
{
  "firstName": String,
  "lastName": String,
  "email": String,
  "companyName": String,
  "industry": String,
  "website": String,
  "description": String,
  "location": String,
  "employees": String,
  "founded": Integer
}
```

**ApplicantResponse**
```java
{
  "id": Long,
  "studentName": String,
  "studentEmail": String,
  "university": String,
  "major": String,
  "skills": String,
  "appliedAt": LocalDateTime,
  "status": String
}
```

---

## 7. Mappers

### Entity-to-DTO Conversion

**UserMapper**
- Maps User → UserResponse (with roles)

**JobMapper**
- Maps Job + Company → JobResponse (includes company name)

**ApplicationMapper**
- Maps Application + Student Profile → ApplicantResponse

**StudentMapper**
- Maps User + StudentProfile → StudentProfileResponse

**CompanyMapper**
- Maps User + CompanyProfile → CompanyProfileResponse

---

## 8. Security Implementation

### 8.1 JWT Authentication Flow

```
1. User registers/logins → credentials sent
2. AuthService validates credentials
3. JwtUtils generates JWT token (HS256 algorithm)
4. Token returned to client
5. Client includes token in Authorization header (Bearer <token>)
6. JwtAuthenticationFilter intercepts request
7. Token validated & decoded
8. UserPrincipal extracted and authenticated
9. Request allowed or denied based on roles
```

### 8.2 Security Components

**SecurityConfig** - Main security configuration
- CSRF disabled (stateless API)
- Session: STATELESS (JWT-based)
- Public endpoints: `/auth/**`, `/jobs`, `/v3/api-docs/**`, `/swagger-ui/**`
- All other endpoints: require authentication
- JWT filter registered before UsernamePasswordAuthenticationFilter

**JwtUtils** - JWT token operations
- `generateToken(UserPrincipal)` → JWT string
- `getUserEmailFromToken(token)` → email
- `validateToken(token)` → boolean
- Expiration: 24 hours (configurable in application.yml)
- Secret key: configured via `jwt.secret` property

**JwtAuthenticationFilter** - Request interceptor
- Extracts token from Authorization header
- Validates token
- Sets authentication in SecurityContext
- Handles token expiration/validation errors

**CustomUserDetailsService** - Load user by email
- Implements UserDetailsService
- Loads User + Roles from database
- Creates UserPrincipal with granted authorities

**UserPrincipal** - Spring Security User
- Extends UserDetails
- Contains: email, password, authorities (roles)
- Used throughout authenticated requests

**AuthEntryPointJwt** - Handle authentication errors
- Returns 401 Unauthorized with custom error response
- Triggered when unauthenticated request hits protected endpoint

### 8.3 Role-Based Access Control (RBAC)

**Method-Level Security** via `@PreAuthorize` annotations:

```java
@PreAuthorize("hasAuthority('ROLE_COMPANY')")  // Only companies
public ResponseEntity<JobResponse> createJob(...) { }

@PreAuthorize("hasAuthority('ROLE_STUDENT')")  // Only students
public ResponseEntity<ApiResponse> applyToJob(...) { }

@PreAuthorize("hasAuthority('ROLE_ADMIN')")  // Only admins
public ResponseEntity<ApiResponse> deleteUser(...) { }
```

**Supported Authorities:**
- `ROLE_STUDENT`
- `ROLE_COMPANY`
- `ROLE_ADMIN`

---

## 9. Exception Handling

### 9.1 Custom Exceptions

**ResourceNotFoundException**
```java
throw new ResourceNotFoundException("Job not found with id: " + id);
```
- HTTP Status: 404 Not Found
- Triggered when resource doesn't exist

**BadRequestException**
```java
throw new BadRequestException("Email already in use");
```
- HTTP Status: 400 Bad Request
- Triggered for validation/business logic errors

### 9.2 GlobalExceptionHandler

Centralized exception handling using `@RestControllerAdvice`:

| Exception | Status | Response |
|-----------|--------|----------|
| `ResourceNotFoundException` | 404 | `{ "success": false, "message": "..." }` |
| `BadRequestException` | 400 | `{ "success": false, "message": "..." }` |
| `MethodArgumentNotValidException` | 400 | `{ "success": false, "message": "Validation failed..." }` |
| `AccessDeniedException` | 403 | `{ "success": false, "message": "Access denied" }` |
| `Exception` (Generic) | 500 | `{ "success": false, "message": "Internal server error" }` |

---

## 10. Configuration Classes

### 10.1 AppConfig
- Provides application-wide beans
- Password encoder: BCryptPasswordEncoder
- Authentication manager

### 10.2 SecurityConfig
- HTTP security configuration
- JWT filter setup
- CORS disabled (adjust if frontend on different domain)
- CSRF disabled (stateless API)

### 10.3 OpenApiConfig
- Swagger/OpenAPI metadata
- API title, version, description
- Bearer token security scheme
- License info

### 10.4 JacksonConfig
- Custom JSON serialization/deserialization
- DateTime formatting

---

## 11. Repositories (Data Access)

Spring Data JPA repositories with custom queries:

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCompany(User company);
    List<Job> findByPublished(boolean published);
}

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobAndStudent(Job job, User student);
    List<Application> findByJob(Job job);
    List<Application> findByStudent(User student);
}

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUser(User user);
}

@Repository
public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, Long> {
    Optional<CompanyProfile> findByUser(User user);
}
```

---

## 12. Application Configuration

### 12.1 application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/jobboard
    username: postgres
    password: <password>
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update  # Auto-create/update schema
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        jdbc:
          lob:
            non_contextual_creation: true

server:
  port: 8080

jwt:
  secret: replace-with-a-secure-secret-key  # ⚠️ Change in production
  expiration-ms: 86400000  # 24 hours

springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui
    operations-sorter: alpha

logging:
  level:
    org.springframework: INFO
    com.jobboard: DEBUG
```

### 12.2 Environment Variables (Recommended)

```bash
# .env file
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/jobboard
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password
JWT_SECRET=your-super-secret-key-min-32-chars
JWT_EXPIRATION_MS=86400000
```

---

## 13. How to Use the Application

### 13.1 Running the Application

**Prerequisites:**
- Java 17+
- Maven 3.8+
- PostgreSQL 12+

**Steps:**

1. **Clone/Download Project**
```bash
cd c:\Users\victu\hb-backend
```

2. **Setup Database**
```bash
createdb jobboard
```

3. **Update database credentials** in `application.yml`

4. **Build Project**
```bash
mvn clean package
```

5. **Run Application**
```bash
mvn spring-boot:run
```

**Output:** Application starts on `http://localhost:8080`

---

### 13.2 Access Swagger UI

Navigate to: `http://localhost:8080/swagger-ui`

**Features:**
- Interactive API documentation
- Try-it-out functionality
- Authorization via Bearer token

---

### 13.3 User Registration & Login

**1. Register as Student:**
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Ahmed",
    "lastName": "Khan",
    "email": "ahmed@student.com",
    "password": "Student123",
    "roles": ["ROLE_STUDENT"]
  }'
```

**2. Register as Company:**
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Tech",
    "lastName": "Corp",
    "email": "hr@techcorp.com",
    "password": "Company123",
    "roles": ["ROLE_COMPANY"]
  }'
```

**3. Register as Admin:**
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Admin",
    "lastName": "User",
    "email": "admin@jobboard.com",
    "password": "Admin@123",
    "roles": ["ROLE_ADMIN"]
  }'
```

**4. Login:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "ahmed@student.com",
    "password": "Student123"
  }'
```

**Response:** JWT token
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhaG1lZEBzdHVkZW50LmNvbSIsImlhdCI6MTY4ODU5NDAwMH0..."
}
```

---

### 13.4 Use API Endpoints

**Create Job (As Company):**
```bash
curl -X POST http://localhost:8080/jobs \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Software Engineer",
    "location": "Tashkent",
    "employmentType": "Full-time",
    "description": "Join our development team...",
    "category": "IT"
  }'
```

**Apply to Job (As Student):**
```bash
curl -X POST http://localhost:8080/jobs/1/apply \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "coverLetter": "I am interested in this position because..."
  }'
```

**Get All Jobs (Public):**
```bash
curl http://localhost:8080/jobs
```

**Get Job Applicants (As Company):**
```bash
curl -X GET http://localhost:8080/jobs/1/company/applicants \
  -H "Authorization: Bearer <company_token>"
```

**Get All Users (As Admin):**
```bash
curl -X GET http://localhost:8080/admin/users \
  -H "Authorization: Bearer <admin_token>"
```

---

## 14. Production Recommendations

### 14.1 Security

- ✅ Change JWT secret to strong random value (min 32 chars)
- ✅ Use HTTPS/TLS for all communications
- ✅ Enable CORS if frontend on different domain
- ✅ Add rate limiting for authentication endpoints
- ✅ Implement request logging & monitoring
- ✅ Use environment variables for secrets (never commit to git)

### 14.2 Database

- ✅ Enable PostgreSQL SSL connections
- ✅ Regular backup strategy
- ✅ Create database indexes on frequently queried fields
- ✅ Monitor connection pool (HikariCP)
- ✅ Use Flyway for versioned migrations

### 14.3 API & Monitoring

- ✅ Enable Spring Actuator `/actuator/health`, `/actuator/metrics`
- ✅ Implement distributed tracing (Sleuth + Zipkin)
- ✅ Add request/response logging
- ✅ Monitor JWT token expiration patterns
- ✅ Use API Gateway (Kong, AWS API Gateway) for rate limiting

### 14.4 Performance

- ✅ Enable caching for job listings (Redis)
- ✅ Pagination for large datasets
- ✅ Database query optimization (avoid N+1 queries)
- ✅ Use Flyway for efficient migrations
- ✅ Consider CDN for static content

### 14.5 Deployment

- ✅ Containerize with Docker
- ✅ Use Kubernetes for orchestration
- ✅ Deploy to cloud (AWS, Azure, GCP, DigitalOcean)
- ✅ Configure auto-scaling
- ✅ Use CI/CD pipeline (GitHub Actions, Jenkins)

---

## 15. File Structure Summary

```
hb-backend/
├── pom.xml                                    # Maven project definition
├── src/
│   ├── main/
│   │   ├── java/com/jobboard/
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── JobController.java
│   │   │   │   ├── StudentController.java
│   │   │   │   ├── CompanyController.java
│   │   │   │   └── AdminController.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── JobService.java
│   │   │   │   ├── StudentService.java
│   │   │   │   ├── CompanyService.java
│   │   │   │   └── AdminService.java
│   │   │   ├── service/impl/
│   │   │   │   ├── AuthServiceImpl.java
│   │   │   │   ├── JobServiceImpl.java
│   │   │   │   ├── StudentServiceImpl.java
│   │   │   │   ├── CompanyServiceImpl.java
│   │   │   │   └── AdminServiceImpl.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── RoleRepository.java
│   │   │   │   ├── JobRepository.java
│   │   │   │   ├── ApplicationRepository.java
│   │   │   │   ├── StudentProfileRepository.java
│   │   │   │   └── CompanyProfileRepository.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── Role.java
│   │   │   │   ├── Job.java
│   │   │   │   ├── Application.java
│   │   │   │   ├── StudentProfile.java
│   │   │   │   └── CompanyProfile.java
│   │   │   ├── security/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── JwtUtils.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── CustomUserDetailsService.java
│   │   │   │   ├── UserPrincipal.java
│   │   │   │   └── AuthEntryPointJwt.java
│   │   │   ├── config/
│   │   │   │   ├── AppConfig.java
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   └── JacksonConfig.java
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   ├── JobRequest.java
│   │   │   │   │   ├── ApplyJobRequest.java
│   │   │   │   │   ├── StudentProfileRequest.java
│   │   │   │   │   └── CompanyProfileRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── AuthResponse.java
│   │   │   │       ├── ApiResponse.java
│   │   │   │       ├── JobResponse.java
│   │   │   │       ├── StudentProfileResponse.java
│   │   │   │       ├── CompanyProfileResponse.java
│   │   │   │       ├── ApplicationResponse.java
│   │   │   │       └── ApplicantResponse.java
│   │   │   ├── mapper/
│   │   │   │   ├── UserMapper.java
│   │   │   │   ├── JobMapper.java
│   │   │   │   ├── ApplicationMapper.java
│   │   │   │   ├── StudentMapper.java
│   │   │   │   └── CompanyMapper.java
│   │   │   ├── exception/
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── BadRequestException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── JobBoardApplication.java         # Main Spring Boot class
│   │   └── resources/
│   │       ├── application.yml                  # Application configuration
│   │       └── db/
│   │           └── migration/                   # Flyway migrations (if any)
│   └── test/                                    # Test classes
└── target/                                      # Maven build output
```

---

## 16. Technology Stack Summary

| Layer | Technology | Version |
|-------|-----------|---------|
| **Framework** | Spring Boot | 4.0.1 |
| **Language** | Java | 17+ |
| **Build Tool** | Maven | 3.8+ |
| **Database** | PostgreSQL | 12+ |
| **ORM** | Hibernate (Spring Data JPA) | Latest |
| **Security** | Spring Security + JWT | Latest |
| **JWT Library** | JJWT | 0.11.5 |
| **API Documentation** | OpenAPI 3 / Springdoc | 3.0.0 |
| **Validation** | Jakarta Validation | 6.0+ |
| **Boilerplate Reduction** | Lombok | Latest |
| **Development** | Spring DevTools | Latest |
| **Monitoring** | Spring Actuator | Latest |

---

## 17. Summary

This is a **production-ready Spring Boot 4 backend application** for a Job & Internship Board platform. It features:

✅ **Complete CRUD operations** for jobs, students, companies, applications  
✅ **JWT-based authentication** with role-based access control  
✅ **Three user roles:** ROLE_STUDENT, ROLE_COMPANY, ROLE_ADMIN  
✅ **Clean layered architecture** with separation of concerns  
✅ **RESTful API** with OpenAPI 3 / Swagger documentation  
✅ **PostgreSQL database** with normalized schema  
✅ **Comprehensive exception handling** with global error handler  
✅ **Secure password encoding** using BCrypt  
✅ **DTOs for loose coupling** between layers  
✅ **Ready for production deployment** with best practices  

The application is fully functional and ready for integration with a frontend (React, Vue, Angular, etc.) or mobile application.

---

**Last Updated:** May 29, 2026  
**Project Status:** ✅ Production Ready
