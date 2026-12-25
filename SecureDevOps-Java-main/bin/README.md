# SecureDevOps Dashboard — Full-Stack Java Web Application

A complete, production-grade **SecureDevOps Dashboard** web application built using **Java 21**, **Spring Boot 3.2.x**, **Maven**, **Spring Data JPA**, **Flyway**, **Spring Security**, **Thymeleaf**, **Bootstrap 5**, **Chart.js**, and **OpenPDF**.

---

## 🌟 Key Features

1. **Centralized DevSecOps Dashboard**:
   - Live metrics for registered projects, total vulnerabilities, critical/high/medium/low severity findings, resolved findings, and active Docker containers.
   - Interactive **Chart.js** Doughnut (Vulnerability Severity Distribution) & Bar Chart (OWASP Top 10 Distribution).
   - 15-second non-disruptive AJAX live auto-refresh via REST API endpoints (`fetch()`).

2. **Project Management (+ Create Project)**:
   - Full CRUD support (`GET /projects`, `GET /projects/new`, `POST /projects`, `GET /projects/{id}`, `GET /projects/{id}/edit`, `POST /projects/{id}/edit`).
   - Bean Validation (`jakarta.validation`), auto-assigned UUIDs, and audit logging.
   - Optional fields for tool integrations (SonarQube Project Key, Jenkins Job Name, Application URL).

3. **Individual Project Live Dashboard**:
   - Project overview, severity breakdown, security scan history, Jenkins build history, 8-stage pipeline results, Docker container status, and audit trail.
   - Manual scan trigger buttons for SonarQube, OWASP ZAP, GitLeaks, Dependency Check, and Jenkins pipelines.

4. **Security Findings & SAST Inventory**:
   - Search, filter by severity/status/project, and pagination.
   - Resolution modal with audit log recording and remediation notes.

5. **8-Stage CI/CD Pipeline Management**:
   - Stages: `1. Checkout`, `2. Build`, `3. Unit Tests`, `4. SonarQube Scan`, `5. Dependency Check`, `6. Docker Build`, `7. Deploy`, `8. ZAP Scan`.
   - On-demand pipeline triggering with execution duration and console log inspection.

6. **Security Tools Integration**:
   - Services for **SonarQube**, **OWASP ZAP**, **OWASP Dependency-Check**, **GitLeaks**, and **Docker**.
   - Safe mock fallback modes when real external daemons are offline.

7. **PDF Security Reports (OpenPDF)**:
   - Downloadable PDF reports:
     - Full Security Audit Report
     - OWASP Compliance Report
     - CWE Top 25 Report
     - CI/CD Pipeline Summary Report

8. **Authentication & Authorization**:
   - Spring Security with BCrypt password hashing, CSRF protection, and role-based access (`ROLE_ADMIN`, `ROLE_DEVELOPER`).
   - Default users: `admin` / `admin123`, `developer` / `admin123`.

---

## 🛠️ Technology Stack

- **Backend**: Java 21, Spring Boot 3.2.5, Spring Data JPA, Spring Security, Spring WebFlux (WebClient)
- **Frontend**: Thymeleaf, Bootstrap 5.3, Bootstrap Icons, Chart.js, Vanilla JavaScript (`fetch()`)
- **Database**: PostgreSQL / embedded H2 (development & testing fallback)
- **Database Migration**: Flyway (`db/migration/V1__init_schema.sql`)
- **PDF Generation**: OpenPDF (`com.github.librepdf:openpdf`)
- **Docker Client**: Docker Java API (`com.github.docker-java`)
- **Testing**: JUnit 5, Mockito, Spring Boot Test

---

## 🚀 Windows Local Setup Instructions

### Prerequisites
- **Java JDK 21+** installed (verify with `java -version`)
- **Apache Maven** installed or available via VS Code / System PATH

### Running the Application

1. Open PowerShell and set your `JAVA_HOME` if not set:
   ```powershell
   $env:JAVA_HOME="C:\Program Files\Java\jdk-23"
   ```

2. Navigate to the `SecureDevOps-Java` directory:
   ```powershell
   cd C:\Users\Tanuja\Downloads\SecureDevOps-Dashboard-main\SecureDevOps-Dashboard-main\SecureDevOps-Java
   ```

3. Run Maven clean test & package build:
   ```powershell
   & "C:\Users\Tanuja\.vscode-insiders\extensions\oracle.oracle-java-26.0.2\nbcode\java\maven\bin\mvn.cmd" clean package
   ```

4. Launch the Spring Boot application:
   ```powershell
   & "C:\Users\Tanuja\.vscode-insiders\extensions\oracle.oracle-java-26.0.2\nbcode\java\maven\bin\mvn.cmd" spring-boot:run
   ```

5. Access the application in your browser:
   - **URL**: `http://localhost:8080`
   - **Admin Login**: Username `admin` | Password `admin123`
   - **Developer Login**: Username `developer` | Password `admin123`
   - **H2 Database Console**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:securedevopsdb`, User: `sa`, Password: blank)
