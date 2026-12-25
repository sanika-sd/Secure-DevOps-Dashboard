-- V2__system_settings.sql
-- Create table for persistent system and integration settings

CREATE TABLE system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value TEXT,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    updated_at TIMESTAMP NOT NULL
);

-- Seed initial default integration settings
INSERT INTO system_settings (setting_key, setting_value, category, description, updated_at) VALUES
('sonarqube.url', 'http://localhost:9000', 'INTEGRATIONS', 'SonarQube SAST server API base endpoint', CURRENT_TIMESTAMP),
('sonarqube.token', 'sqp_demo_token', 'INTEGRATIONS', 'SonarQube user access token for REST API authentication', CURRENT_TIMESTAMP),
('sonarqube.mode', 'AUTO', 'INTEGRATIONS', 'Operation mode: AUTO (fallback to mock if offline), MOCK, or LIVE', CURRENT_TIMESTAMP),

('jenkins.url', 'http://localhost:8080/jenkins', 'INTEGRATIONS', 'Jenkins CI/CD master server base endpoint', CURRENT_TIMESTAMP),
('jenkins.username', 'admin', 'INTEGRATIONS', 'Jenkins administrator username', CURRENT_TIMESTAMP),
('jenkins.token', 'demo_token', 'INTEGRATIONS', 'Jenkins API token for build triggering and status polling', CURRENT_TIMESTAMP),
('jenkins.mode', 'AUTO', 'INTEGRATIONS', 'Operation mode: AUTO, MOCK, or LIVE', CURRENT_TIMESTAMP),

('zap.url', 'http://localhost:8090', 'INTEGRATIONS', 'OWASP ZAP DAST proxy / daemon REST API base endpoint', CURRENT_TIMESTAMP),
('zap.apiKey', 'zap_demo_key', 'INTEGRATIONS', 'OWASP ZAP API authentication key', CURRENT_TIMESTAMP),
('zap.mode', 'AUTO', 'INTEGRATIONS', 'Operation mode: AUTO, MOCK, or LIVE', CURRENT_TIMESTAMP),

('docker.host', 'tcp://localhost:2375', 'INTEGRATIONS', 'Docker daemon socket or TCP management endpoint', CURRENT_TIMESTAMP),
('docker.mode', 'AUTO', 'INTEGRATIONS', 'Operation mode: AUTO, MOCK, or LIVE', CURRENT_TIMESTAMP),

('gitleaks.url', 'http://localhost:8081', 'INTEGRATIONS', 'GitLeaks secrets scanner service endpoint', CURRENT_TIMESTAMP),
('gitleaks.mode', 'AUTO', 'INTEGRATIONS', 'Operation mode: AUTO, MOCK, or LIVE', CURRENT_TIMESTAMP),

('dependency-check.url', 'http://localhost:8082', 'INTEGRATIONS', 'OWASP Dependency-Check analyzer engine endpoint', CURRENT_TIMESTAMP),
('dependency-check.mode', 'AUTO', 'INTEGRATIONS', 'Operation mode: AUTO, MOCK, or LIVE', CURRENT_TIMESTAMP),

('system.refresh_interval', '15', 'SYSTEM', 'Dashboard and project telemetry auto-refresh interval in seconds', CURRENT_TIMESTAMP),
('system.default_branch', 'main', 'SYSTEM', 'Default Git branch pre-filled when registering new projects', CURRENT_TIMESTAMP),
('system.auto_telemetry', 'true', 'SYSTEM', 'Auto-provision real-time telemetry on new project creation', CURRENT_TIMESTAMP);
