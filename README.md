# JobPortal Pro - Enterprise Job Portal Application

A full-stack enterprise Job Portal web application built with **Java 21, Spring Boot 3.4, Spring Security 6, Hibernate / JPA, MySQL, HTML5, CSS3, and JavaScript**.

---

## 🌟 Key Features

### 1. Role-Based Access Control (RBAC)
- **Job Seeker**:
  - Search, explore, and filter active job postings by keyword, category, location, job type, and workplace type.
  - View comprehensive job descriptions, salary bands, requirements, and benefits.
  - Apply for jobs with cover letters and resume uploads (`.pdf`, `.doc`, `.docx` up to 10MB).
  - Track application status in real-time (`Applied`, `Under Review`, `Shortlisted`, `Interviewing`, `Offered`, `Rejected`).
  - View recruiter evaluation feedback notes and withdraw applications.
  - Manage candidate profile (headline, technical skills, education, experience years).

- **Recruiter**:
  - Talent Suite analytics: total jobs posted, active listings, total applicants, and shortlisted pipeline.
  - Post new jobs with full specifications (title, company, workplace mode, employment type, salary range, deadline).
  - Manage jobs: edit details, toggle active/closed status, and delete postings.
  - **Applicant Tracking System (ATS)**: Filter candidates by job and status, view cover notes, candidate contact & skills.
  - **Download Applicant Resumes**: Direct secure download of uploaded candidate resume files.
  - **Update Candidate Status**: Transition candidates across hiring stages with custom feedback notes.
  - Manage Company Profile (name, website, hiring headline).

### 2. Security & Architecture
- **Spring Security 6** with `BCryptPasswordEncoder` for password hashing.
- RESTful authentication endpoints with session management (`/api/auth/**`).
- Role-enforced method security (`@PreAuthorize("hasAnyRole(...)")`) protecting all operations.
- Clean separation of concerns: Models, DTOs, Repositories, Services, REST Controllers, and Exception Handlers.
- Safe file upload handling with UUID naming and path traversal protection.

---

## 🗄️ Database Setup (MySQL & Standalone Mode)

The application supports **both** your local **MySQL 8.0** server and an **embedded MySQL-compatible mode**.

### Option A: Local MySQL 8.0 Server
1. Create the database in MySQL:
   ```sql
   CREATE DATABASE jobportal_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Check `src/main/resources/application.properties` or activate the `mysql` profile:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/jobportal_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```
   *(Or run with `--spring.profiles.active=mysql`)*
3. Ready-to-import SQL scripts are included in `src/main/resources/`:
   - [schema-mysql.sql](file:///c:/Users/Santhosh/Downloads/job_portal/src/main/resources/schema-mysql.sql)
   - [data-mysql.sql](file:///c:/Users/Santhosh/Downloads/job_portal/src/main/resources/data-mysql.sql)

### Option B: Immediate Zero-Config Run (Default)
The application defaults to an embedded MySQL-compatible persistent database (`./data/jobportal`), automatically applying Hibernate schema updates and seeding demo data on first start.

---

## 🚀 Quick Start & How to Run

### 1. Launch with One-Click Script
Double-click:
```
start-jobportal.bat
```
Or run from terminal:
```bash
"C:\Program Files\Java\jdk-21.0.11\bin\java.exe" -jar target\job-portal-application-1.0.0.jar
```

### 2. Rebuild with Maven
```bash
& "C:\Users\Santhosh\.m2\wrapper\dists\apache-maven-3.10.1\0533dd77e4cdfed563aa13aebe806065f2920a12f2ab9be1d5ecae2042eae982\bin\mvn.cmd" clean package
```

### 3. Open in Browser
Visit: **[http://localhost:8080](http://localhost:8080)**

---

## 🔑 Demo Login Accounts

| Role | Email | Password | Full Name | Company / Title |
|---|---|---|---|---|
| **Recruiter** | `recruiter@techcorp.com` | `password123` | Sarah Jenkins | TechCorp Innovations |
| **Recruiter** | `recruiter@cloudscale.io` | `password123` | Marcus Vance | CloudScale Systems |
| **Job Seeker** | `alex.coder@gmail.com` | `password123` | Alex Rivera | Full Stack Java Developer |
| **Job Seeker** | `priya.dev@gmail.com` | `password123` | Priya Sharma | Senior Cloud Architect |

*Tip: The Sign In page features one-click buttons to instantly log in as either Sarah (Recruiter) or Alex (Job Seeker).*

---

## 📡 REST API Reference Summary

### Authentication (`/api/auth`)
- `POST /api/auth/register` - Create candidate or recruiter account
- `POST /api/auth/login` - Authenticate with email & password
- `GET /api/auth/me` - Fetch currently authenticated profile
- `PUT /api/auth/profile` - Update profile information
- `POST /api/auth/logout` - Invalidate session

### Job Postings (`/api/jobs`)
- `GET /api/jobs` - Search jobs (`keyword`, `category`, `location`, `jobType`, `workplaceType`)
- `GET /api/jobs/{id}` - Get complete job posting details
- `GET /api/jobs/categories` - List all active job categories
- `GET /api/jobs/my-jobs` - Recruiter's posted jobs *(Recruiter only)*
- `POST /api/jobs` - Create a new job *(Recruiter only)*
- `PUT /api/jobs/{id}` - Update job posting *(Recruiter only)*
- `DELETE /api/jobs/{id}` - Delete job posting *(Recruiter only)*
- `PUT /api/jobs/{id}/toggle-status` - Toggle Active/Closed *(Recruiter only)*

### Applications & ATS (`/api/applications`)
- `POST /api/applications/apply` - Submit application with resume file *(multipart/form-data, Job Seeker only)*
- `GET /api/applications/my-applications` - Get candidate's applications *(Job Seeker only)*
- `DELETE /api/applications/{id}/withdraw` - Withdraw application *(Job Seeker only)*
- `GET /api/applications/recruiter/all` - Filter candidates across jobs *(Recruiter only)*
- `PUT /api/applications/{id}/status` - Update stage & notes *(Recruiter only)*
- `GET /api/applications/{id}/resume` - Download candidate resume file *(Authorized users)*

### Metrics (`/api/dashboard`)
- `GET /api/dashboard/stats` - Role-tailored metrics & stage breakdown
