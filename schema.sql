-- Freelancer Project Management System — database schema
-- Import into MySQL:  mysql -u root -p < schema.sql
-- Column names match exactly what the DAO classes in src/dao expect.

CREATE DATABASE IF NOT EXISTS freelancer_pms;
USE freelancer_pms;

-- Login accounts for the desktop app.
-- NOTE: passwords are stored in plain text in this college project.
-- For any real deployment, hash them (e.g. BCrypt) instead.
CREATE TABLE IF NOT EXISTS users (
    user_id   INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS clients (
    client_id      INT AUTO_INCREMENT PRIMARY KEY,
    company_name   VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100),
    email          VARCHAR(150),
    phone          VARCHAR(20),
    address        VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS freelancers (
    freelancer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150),
    phone         VARCHAR(20),
    skill         VARCHAR(100),
    hourly_rate   DECIMAL(10,2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS projects (
    project_id   INT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(150) NOT NULL,
    client_id    INT NOT NULL,
    description  TEXT,
    budget       DECIMAL(12,2) NOT NULL DEFAULT 0,
    start_date   DATE,
    deadline     DATE,
    status       VARCHAR(30) NOT NULL DEFAULT 'Pending',
    CONSTRAINT fk_projects_client
        FOREIGN KEY (client_id) REFERENCES clients (client_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tasks (
    task_id     INT AUTO_INCREMENT PRIMARY KEY,
    project_id  INT NOT NULL,
    task_name   VARCHAR(150) NOT NULL,
    description TEXT,
    priority    VARCHAR(20) NOT NULL DEFAULT 'Medium',
    status      VARCHAR(30) NOT NULL DEFAULT 'Pending',
    due_date    DATE,
    CONSTRAINT fk_tasks_project
        FOREIGN KEY (project_id) REFERENCES projects (project_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS project_assignments (
    assignment_id INT AUTO_INCREMENT PRIMARY KEY,
    project_id    INT NOT NULL,
    freelancer_id INT NOT NULL,
    assigned_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_assignments_project
        FOREIGN KEY (project_id) REFERENCES projects (project_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_assignments_freelancer
        FOREIGN KEY (freelancer_id) REFERENCES freelancers (freelancer_id)
        ON DELETE CASCADE,
    UNIQUE KEY uq_project_freelancer (project_id, freelancer_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id     INT AUTO_INCREMENT PRIMARY KEY,
    project_id     INT NOT NULL,
    total_budget   DECIMAL(12,2) NOT NULL DEFAULT 0,
    amount_paid    DECIMAL(12,2) NOT NULL DEFAULT 0,
    payment_date   DATE,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'Unpaid',
    CONSTRAINT fk_payments_project
        FOREIGN KEY (project_id) REFERENCES projects (project_id)
        ON DELETE CASCADE
);

-- Sample admin login. CHANGE THIS PASSWORD before using the app,
-- or replace the row with your own credentials:
--   UPDATE users SET password = 'your-new-password' WHERE username = 'admin';
INSERT INTO users (username, password) VALUES ('admin', 'admin123')
ON DUPLICATE KEY UPDATE username = username;
