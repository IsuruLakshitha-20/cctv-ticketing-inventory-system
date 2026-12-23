-- ============================================================
-- Lumina CCTV Service & Inventory Management System
-- Clean Production PostgreSQL Schema & Base Role Accounts
-- University of Moratuwa - Level 2 Software Project
-- ============================================================

DROP TABLE IF EXISTS system_settings CASCADE;
DROP TABLE IF EXISTS system_announcements CASCADE;
DROP TABLE IF EXISTS customer_assets CASCADE;
DROP TABLE IF EXISTS clients CASCADE;
DROP TABLE IF EXISTS technicians CASCADE;
DROP TABLE IF EXISTS technician_reports CASCADE;
DROP TABLE IF EXISTS product_requests CASCADE;
DROP TABLE IF EXISTS service_tickets CASCADE;
DROP TABLE IF EXISTS inventory_products CASCADE;
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE TABLE inventory_products (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    brand VARCHAR(255),
    model VARCHAR(255),
    category VARCHAR(255),
    current_stock INTEGER NOT NULL DEFAULT 0,
    threshold_limit INTEGER NOT NULL DEFAULT 5,
    unit_price DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE technicians (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255),
    employee_id VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(255),
    specialization VARCHAR(255),
    nic_number VARCHAR(255),
    status VARCHAR(100) DEFAULT 'AVAILABLE',
    active_jobs_count INTEGER DEFAULT 0,
    completed_jobs_count INTEGER DEFAULT 0,
    average_rating DOUBLE PRECISION DEFAULT 5.0
);

CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255),
    client_code VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    company_name VARCHAR(255),
    client_type VARCHAR(100) DEFAULT 'BUSINESS',
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(255),
    address VARCHAR(255),
    status VARCHAR(100) DEFAULT 'ACTIVE',
    registered_date DATE DEFAULT CURRENT_DATE,
    registered_assets_count INTEGER DEFAULT 0,
    active_tickets_count INTEGER DEFAULT 0
);

CREATE TABLE customer_assets (
    id BIGSERIAL PRIMARY KEY,
    client_id VARCHAR(255),
    name VARCHAR(255) NOT NULL,
    model VARCHAR(255),
    brand VARCHAR(255),
    serial_number VARCHAR(255) NOT NULL UNIQUE,
    category VARCHAR(255),
    installation_date VARCHAR(100),
    warranty_expiry_date VARCHAR(100),
    is_under_warranty BOOLEAN DEFAULT TRUE,
    location VARCHAR(255),
    status VARCHAR(100) DEFAULT 'ACTIVE'
);

CREATE TABLE service_tickets (
    id BIGSERIAL PRIMARY KEY,
    ticket_number VARCHAR(255) NOT NULL UNIQUE,
    subject VARCHAR(255) NOT NULL,
    description TEXT,
    priority VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    service_type VARCHAR(255),
    client_id VARCHAR(255),
    client_name VARCHAR(255),
    client_company VARCHAR(255),
    client_phone VARCHAR(255),
    client_address VARCHAR(255),
    product_id VARCHAR(255),
    product_name VARCHAR(255),
    product_model VARCHAR(255),
    assigned_technician_id VARCHAR(255),
    assigned_technician_name VARCHAR(255),
    assigned_technician_phone VARCHAR(255),
    scheduled_date VARCHAR(100),
    scheduled_time VARCHAR(100),
    resolution_notes TEXT,
    rating INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product_requests (
    id BIGSERIAL PRIMARY KEY,
    request_number VARCHAR(255) NOT NULL UNIQUE,
    requester_type VARCHAR(255) NOT NULL,
    requester_id VARCHAR(255),
    requester_name VARCHAR(255),
    requester_phone VARCHAR(255),
    related_ticket_number VARCHAR(255),
    status VARCHAR(255) NOT NULL,
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP,
    admin_notes TEXT,
    requested_items_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE technician_reports (
    id BIGSERIAL PRIMARY KEY,
    report_number VARCHAR(255) NOT NULL UNIQUE,
    ticket_id VARCHAR(255),
    ticket_number VARCHAR(255) NOT NULL,
    technician_id VARCHAR(255),
    technician_name VARCHAR(255),
    client_name VARCHAR(255),
    service_date DATE DEFAULT CURRENT_DATE,
    work_done TEXT,
    findings TEXT,
    parts_used_json TEXT,
    status VARCHAR(255) DEFAULT 'PENDING_REVIEW',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE system_announcements (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    date VARCHAR(100),
    type VARCHAR(50) DEFAULT 'INFO',
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE system_settings (
    id BIGINT PRIMARY KEY,
    jwt_expiry_hours INTEGER DEFAULT 24,
    backup_frequency VARCHAR(50) DEFAULT 'DAILY',
    email_alerts BOOLEAN DEFAULT TRUE,
    low_stock_threshold INTEGER DEFAULT 5,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Base Role Authentication Accounts Only (No Hardcoded Operational Data)
INSERT INTO users (id, username, email, password, full_name, enabled) VALUES
(1, 'superadmin', 'superadmin@lumina.com', '$2a$10$Bof7pC2//4Vfvyca.eMQNuuoWZBFkILmLXgCK6jzSkCwtUnkHSrdS', 'Super Administrator', TRUE),
(2, 'admin', 'admin@lumina.com', '$2a$10$n1ul30c94i5sGDZ9vnXCu.NJhnIZxh5PMuH7DQiFZjQ9zMcOzoe86', 'Operations Administrator', TRUE),
(3, 'technician', 'technician@lumina.com', '$2a$10$SSmwXvMfRboLui2n3jG9zOwzxBFIdseHCgOhmfNRtECc9SFGK8xU6', 'Field Technician', TRUE),
(4, 'client', 'client@lumina.com', '$2a$10$5v138Anlw4ZiLuJPbm/vFurbXdGiUDRaCJ9sfSqpCSqmauz5ZvHre', 'Customer Account', TRUE);

SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));

INSERT INTO user_roles (user_id, role) VALUES
(1, 'ROLE_SUPER_ADMIN'),
(2, 'ROLE_ADMIN'),
(3, 'ROLE_TECHNICIAN'),
(4, 'ROLE_CLIENT');

INSERT INTO system_settings (id, jwt_expiry_hours, backup_frequency, email_alerts, low_stock_threshold) VALUES
(1, 24, 'DAILY', TRUE, 5);
