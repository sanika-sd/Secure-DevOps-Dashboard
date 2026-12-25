-- SecureDevOps Dashboard Database Schema Migration V1

CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE projects (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    git_repository_url VARCHAR(255),
    default_branch VARCHAR(50) DEFAULT 'main',
    technology VARCHAR(50),
    sonar_project_key VARCHAR(100),
    jenkins_job_name VARCHAR(100),
    application_url VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE security_scans (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) REFERENCES projects(id) ON DELETE CASCADE,
    scan_type VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    finished_at TIMESTAMP,
    total_findings INT DEFAULT 0,
    critical_count INT DEFAULT 0,
    high_count INT DEFAULT 0,
    medium_count INT DEFAULT 0,
    low_count INT DEFAULT 0,
    details TEXT
);

CREATE TABLE security_findings (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    scan_id VARCHAR(36) REFERENCES security_scans(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    file_path VARCHAR(255),
    line_number INT,
    cwe_id VARCHAR(50),
    owasp_category VARCHAR(100),
    detection_source VARCHAR(50) NOT NULL,
    resolution_notes TEXT,
    first_detected TIMESTAMP NOT NULL,
    last_updated TIMESTAMP NOT NULL
);

CREATE TABLE pipeline_builds (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    build_number INT NOT NULL,
    jenkins_job_name VARCHAR(100),
    status VARCHAR(30) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    finish_time TIMESTAMP,
    duration_seconds BIGINT DEFAULT 0,
    triggered_by VARCHAR(100) DEFAULT 'SYSTEM',
    logs TEXT
);

CREATE TABLE pipeline_stages (
    id VARCHAR(36) PRIMARY KEY,
    build_id VARCHAR(36) NOT NULL REFERENCES pipeline_builds(id) ON DELETE CASCADE,
    stage_name VARCHAR(100) NOT NULL,
    stage_order INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    duration_seconds BIGINT DEFAULT 0,
    error_details TEXT
);

CREATE TABLE deployments (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) REFERENCES projects(id) ON DELETE SET NULL,
    container_id VARCHAR(100) NOT NULL,
    container_name VARCHAR(100) NOT NULL,
    image VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL,
    environment VARCHAR(50) DEFAULT 'PRODUCTION',
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE audit_logs (
    id VARCHAR(36) PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP NOT NULL,
    project_id VARCHAR(36)
);

CREATE TABLE report_records (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) REFERENCES projects(id) ON DELETE CASCADE,
    report_type VARCHAR(100) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    generated_at TIMESTAMP NOT NULL,
    generated_by VARCHAR(100) NOT NULL,
    file_size BIGINT DEFAULT 0
);

-- Seed Initial Admin and Developer Users
-- Passwords: BCrypt hashed 'admin123' and 'dev123'
INSERT INTO users (id, username, password, full_name, email, role, enabled, created_at) VALUES
('u-admin-01', 'admin', '$2a$10$8.UnVuG9HHg7HD.p7A0M/.6vT9g2.GvO0y2wE2K5h5KqT60/B49r.', 'System Administrator', 'admin@securedevops.local', 'ROLE_ADMIN', true, CURRENT_TIMESTAMP),
('u-dev-01', 'developer', '$2a$10$8.UnVuG9HHg7HD.p7A0M/.6vT9g2.GvO0y2wE2K5h5KqT60/B49r.', 'Lead Developer', 'developer@securedevops.local', 'ROLE_DEVELOPER', true, CURRENT_TIMESTAMP);

-- Seed Initial Sample Projects
INSERT INTO projects (id, name, description, git_repository_url, default_branch, technology, sonar_project_key, jenkins_job_name, application_url, status, created_at, updated_at) VALUES
('p-1001', 'E-Commerce Payment Gateway', 'Core Java microservice processing credit card transactions and API tokens', 'https://github.com/securedevops/payment-service.git', 'main', 'Java', 'sonar-payment-gateway', 'job-payment-service', 'https://pay.internal.local', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('p-1002', 'Customer Authentication Portal', 'OAuth2/OIDC single sign-on user portal written in Spring Boot', 'https://github.com/securedevops/auth-portal.git', 'main', 'Java', 'sonar-auth-portal', 'job-auth-portal', 'https://auth.internal.local', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('p-1003', 'Inventory Management API', 'Node.js REST service managing real-time stock levels', 'https://github.com/securedevops/inventory-api.git', 'main', 'Node.js', 'sonar-inventory', 'job-inventory-api', 'https://inventory.internal.local', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Seed Initial Security Scans
INSERT INTO security_scans (id, project_id, scan_type, status, started_at, finished_at, total_findings, critical_count, high_count, medium_count, low_count, details) VALUES
('s-5001', 'p-1001', 'SonarQube SAST', 'COMPLETED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 4, 1, 2, 1, 0, 'SonarQube full static code analysis completed successfully'),
('s-5002', 'p-1001', 'GitLeaks Secrets', 'COMPLETED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 1, 0, 0, 0, 'GitLeaks commit log secret scanner detected hardcoded API key'),
('s-5003', 'p-1002', 'OWASP ZAP DAST', 'COMPLETED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 3, 0, 1, 2, 0, 'Automated DAST spider and vulnerability scan completed against auth endpoint');

-- Seed Initial Security Findings
INSERT INTO security_findings (id, project_id, scan_id, title, description, severity, status, file_path, line_number, cwe_id, owasp_category, detection_source, resolution_notes, first_detected, last_updated) VALUES
('f-8001', 'p-1001', 's-5001', 'SQL Injection vulnerability in UserSearchRepository', 'Unsanitized user input directly concatenated into SQL query string without prepared statements', 'CRITICAL', 'OPEN', 'src/main/java/com/payment/UserSearchRepository.java', 42, 'CWE-89', 'A03:2021-Injection', 'SonarQube', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('f-8002', 'p-1001', 's-5002', 'Hardcoded AWS Secret Access Key detected in repository', 'AWS secret credentials exposed in application configuration properties file', 'CRITICAL', 'OPEN', 'src/main/resources/application-prod.properties', 18, 'CWE-798', 'A07:2021-Identification and Authentication Failures', 'GitLeaks', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('f-8003', 'p-1001', 's-5001', 'Insecure Cross-Origin Resource Sharing (CORS) Policy', 'CORS headers configured with wildcard Access-Control-Allow-Origin: * on authenticated endpoints', 'HIGH', 'OPEN', 'src/main/java/com/payment/config/WebSecurityConfig.java', 87, 'CWE-942', 'A05:2021-Security Misconfiguration', 'SonarQube', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('f-8004', 'p-1001', 's-5001', 'Outdated Jackson Databind library with known Remote Code Execution (RCE)', 'Dependency org.fasterxml.jackson.core:jackson-databind 2.9.8 affected by CVE-2019-12384', 'HIGH', 'OPEN', 'pom.xml', 45, 'CWE-1104', 'A06:2021-Vulnerable and Outdated Components', 'Dependency Check', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('f-8005', 'p-1002', 's-5003', 'Missing HTTP Strict Transport Security (HSTS) Header', 'Server response header lacks Strict-Transport-Security, allowing potential downgrade attacks', 'MEDIUM', 'OPEN', 'https://auth.internal.local/login', 0, 'CWE-523', 'A05:2021-Security Misconfiguration', 'OWASP ZAP', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('f-8006', 'p-1002', 's-5003', 'Cross-Site Scripting (XSS) in Profile Comment Field', 'Unescaped user input rendered in Thymeleaf template profile view', 'HIGH', 'RESOLVED', 'src/main/resources/templates/profile.html', 33, 'CWE-79', 'A03:2021-Injection', 'SonarQube', 'Fixed by applying th:text escaping and input sanitization', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Seed Initial Pipeline Builds
INSERT INTO pipeline_builds (id, project_id, build_number, jenkins_job_name, status, start_time, finish_time, duration_seconds, triggered_by, logs) VALUES
('b-9001', 'p-1001', 142, 'job-payment-service', 'SUCCESS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 185, 'admin', 'Pipeline execution completed successfully. All 8 stages finished with zero critical failures.'),
('b-9002', 'p-1002', 89, 'job-auth-portal', 'FAILED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 94, 'webhook', 'Pipeline failed during SonarQube Quality Gate threshold check. High severity findings exceeded threshold.');

-- Seed Pipeline Stages for Build b-9001
INSERT INTO pipeline_stages (id, build_id, stage_name, stage_order, status, duration_seconds, error_details) VALUES
('ps-101', 'b-9001', '1. Checkout', 1, 'SUCCESS', 12, NULL),
('ps-102', 'b-9001', '2. Build', 2, 'SUCCESS', 45, NULL),
('ps-103', 'b-9001', '3. Unit Tests', 3, 'SUCCESS', 30, NULL),
('ps-104', 'b-9001', '4. SonarQube Scan', 4, 'SUCCESS', 25, NULL),
('ps-105', 'b-9001', '5. Dependency Check', 5, 'SUCCESS', 20, NULL),
('ps-106', 'b-9001', '6. Docker Build', 6, 'SUCCESS', 28, NULL),
('ps-107', 'b-9001', '7. Deploy', 7, 'SUCCESS', 15, NULL),
('ps-108', 'b-9001', '8. ZAP Scan', 8, 'SUCCESS', 10, NULL);

-- Seed Pipeline Stages for Build b-9002
INSERT INTO pipeline_stages (id, build_id, stage_name, stage_order, status, duration_seconds, error_details) VALUES
('ps-201', 'b-9002', '1. Checkout', 1, 'SUCCESS', 10, NULL),
('ps-202', 'b-9002', '2. Build', 2, 'SUCCESS', 38, NULL),
('ps-203', 'b-9002', '3. Unit Tests', 3, 'SUCCESS', 22, NULL),
('ps-204', 'b-9002', '4. SonarQube Scan', 4, 'FAILED', 24, 'Quality gate failed: 1 High severity vulnerability detected'),
('ps-205', 'b-9002', '5. Dependency Check', 5, 'SKIPPED', 0, 'Skipped due to stage failure'),
('ps-206', 'b-9002', '6. Docker Build', 6, 'SKIPPED', 0, 'Skipped due to stage failure'),
('ps-207', 'b-9002', '7. Deploy', 7, 'SKIPPED', 0, 'Skipped due to stage failure'),
('ps-208', 'b-9002', '8. ZAP Scan', 8, 'SKIPPED', 0, 'Skipped due to stage failure');

-- Seed Initial Deployments
INSERT INTO deployments (id, project_id, container_id, container_name, image, status, environment, created_at) VALUES
('d-7001', 'p-1001', 'a1b2c3d4e5f6', 'payment-service-prod', 'securedevops/payment-service:v1.4.2', 'RUNNING', 'PRODUCTION', CURRENT_TIMESTAMP),
('d-7002', 'p-1002', 'f6e5d4c3b2a1', 'auth-portal-staging', 'securedevops/auth-portal:v2.1.0', 'RUNNING', 'STAGING', CURRENT_TIMESTAMP);

-- Seed Initial Audit Logs
INSERT INTO audit_logs (id, user_name, action, details, timestamp, project_id) VALUES
('a-3001', 'admin', 'PROJECT_CREATED', 'Created new project E-Commerce Payment Gateway', CURRENT_TIMESTAMP, 'p-1001'),
('a-3002', 'admin', 'SECURITY_SCAN_TRIGGERED', 'Executed manual SonarQube SAST scan for Payment Gateway', CURRENT_TIMESTAMP, 'p-1001'),
('a-3003', 'developer', 'FINDING_RESOLVED', 'Marked XSS finding in profile template as RESOLVED', CURRENT_TIMESTAMP, 'p-1002');
