-- V3__project_owner.sql
-- Track per-user project ownership so newly registered users start with 0 projects
-- and retain all projects they create across logins.

ALTER TABLE projects ADD COLUMN created_by VARCHAR(100);

UPDATE projects SET created_by = 'admin' WHERE created_by IS NULL;
