-- Test Database Schema Initialization
-- This script creates the database schema for testing

-- Drop tables if they exist (for clean test runs)
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS tenant_raise_complaint_details;
DROP TABLE IF EXISTS property_owner_transaction_details;
DROP TABLE IF EXISTS service_request;
DROP TABLE IF EXISTS rent;
DROP TABLE IF EXISTS post;
DROP TABLE IF EXISTS property_details;
DROP TABLE IF EXISTS tenant_details;
DROP TABLE IF EXISTS bank_details;
DROP TABLE IF EXISTS list_property;
DROP TABLE IF EXISTS "USER";

-- Create User table
CREATE TABLE IF NOT EXISTS "USER" (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    mobile_number VARCHAR(10) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50),
    nickname VARCHAR(50),
    date_of_birth VARCHAR(20),
    gender VARCHAR(10),
    date_of_onboarding VARCHAR(20),
    firebase_uid VARCHAR(255),
    profile_image VARCHAR(255),
    is_new_user BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create User Roles table (for role collection)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES "USER"(id) ON DELETE CASCADE
);

-- Create Bank Details table
CREATE TABLE IF NOT EXISTS bank_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bank_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(255) NOT NULL UNIQUE,
    ifsc_code VARCHAR(255) NOT NULL,
    owner_user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_user_id) REFERENCES "USER"(id) ON DELETE CASCADE
);

-- Create Tenant Details table
CREATE TABLE IF NOT EXISTS tenant_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    room_number VARCHAR(10),
    room_rent_amount DECIMAL(10,2),
    total_pending_amount DECIMAL(10,2) DEFAULT 0.00,
    move_in_date DATE,
    lease_end_date DATE,
    security_deposit DECIMAL(10,2),
    tenant_image VARCHAR(255),
    tenant_kyc_doc_image VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES "USER"(id) ON DELETE CASCADE
);

-- Create Property Details table
CREATE TABLE IF NOT EXISTS property_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_name VARCHAR(255) NOT NULL,
    property_address VARCHAR(255),
    property_type VARCHAR(50),
    total_rooms INT,
    available_rooms INT,
    rent_per_room DECIMAL(10,2),
    owner_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES "USER"(id) ON DELETE SET NULL
);

-- Create Post table
CREATE TABLE IF NOT EXISTS post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_name VARCHAR(255),
    property_description VARCHAR(255),
    property_address VARCHAR(255),
    property_price DECIMAL(10,2),
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES "USER"(id) ON DELETE CASCADE
);

-- Create Rent table
CREATE TABLE IF NOT EXISTS rent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT,
    rent_amount DECIMAL(10,2),
    amount DECIMAL(10,2),
    due_date DATE,
    is_paid BOOLEAN DEFAULT false,
    notes VARCHAR(255),
    payment_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenant_details(id) ON DELETE CASCADE
);

-- Create Service Request table
CREATE TABLE IF NOT EXISTS service_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT,
    request_type VARCHAR(100),
    description VARCHAR(255),
    status VARCHAR(50) DEFAULT 'Pending',
    priority VARCHAR(20) DEFAULT 'Medium',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_date TIMESTAMP NULL,
    property_owner_id BIGINT,
    FOREIGN KEY (tenant_id) REFERENCES tenant_details(id) ON DELETE CASCADE,
    FOREIGN KEY (property_owner_id) REFERENCES "USER"(id) ON DELETE SET NULL
);

-- Create Tenant Complaint table
CREATE TABLE IF NOT EXISTS tenant_raise_complaint_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT,
    complaint_type VARCHAR(100),
    description VARCHAR(255),
    status VARCHAR(50) DEFAULT 'Pending',
    priority VARCHAR(20) DEFAULT 'Medium',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_date TIMESTAMP NULL,
    FOREIGN KEY (tenant_id) REFERENCES tenant_details(id) ON DELETE CASCADE
);

-- Create Property Owner Transaction table
CREATE TABLE IF NOT EXISTS property_owner_transaction_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_owner_id BIGINT,
    tenant_id BIGINT,
    amount DECIMAL(10,2),
    transaction_type VARCHAR(50),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    FOREIGN KEY (property_owner_id) REFERENCES "USER"(id) ON DELETE CASCADE,
    FOREIGN KEY (tenant_id) REFERENCES tenant_details(id) ON DELETE CASCADE
);

-- Create List Property table (missing table referenced in tests)
CREATE TABLE IF NOT EXISTS list_property (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_name VARCHAR(255) NOT NULL,
    property_description VARCHAR(255),
    property_address VARCHAR(255),
    property_price DECIMAL(10,2),
    property_type VARCHAR(50),
    total_rooms INT,
    available_rooms INT,
    property_image VARCHAR(255),
    owner_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES "USER"(id) ON DELETE SET NULL
);

-- Create indexes for better performance
CREATE INDEX idx_user_email ON "USER"(email);
CREATE INDEX idx_user_mobile ON "USER"(mobile_number);
CREATE INDEX idx_tenant_user_id ON tenant_details(user_id);
CREATE INDEX idx_rent_tenant_id ON rent(tenant_id);
CREATE INDEX idx_service_request_tenant_id ON service_request(tenant_id);
CREATE INDEX idx_complaint_tenant_id ON tenant_raise_complaint_details(tenant_id);
CREATE INDEX idx_transaction_owner_id ON property_owner_transaction_details(property_owner_id);
CREATE INDEX idx_transaction_tenant_id ON property_owner_transaction_details(tenant_id);