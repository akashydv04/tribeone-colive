-- Test Data for TribeOne Colive API
-- This file is loaded automatically by Spring Boot for tests

-- Insert test users
INSERT INTO users (id, email, mobile_number, password, first_name, last_name, role, created_at, updated_at) VALUES
(1, 'admin@test.com', '1234567890', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', 'ADMIN', NOW(), NOW()),
(2, 'manager@test.com', '1234567891', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Manager', 'User', 'MANAGER', NOW(), NOW()),
(3, 'owner@test.com', '1234567892', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Property', 'Owner', 'PROPERTY_OWNER', NOW(), NOW()),
(4, 'tenant@test.com', '1234567893', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Tenant', 'User', 'TENANT', NOW(), NOW()),
(5, 'user@test.com', '1234567894', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Regular', 'User', 'USER', NOW(), NOW());

-- Insert test properties
INSERT INTO property_details_dto (id, property_name, property_address, property_type, total_rooms, available_rooms, rent_per_room, property_owner, created_at, updated_at) VALUES
(1, 'Test Property 1', '123 Test Street, Test City', 'APARTMENT', 10, 5, 15000.00, 'owner@test.com', NOW(), NOW()),
(2, 'Test Property 2', '456 Test Avenue, Test City', 'HOUSE', 8, 3, 20000.00, 'owner@test.com', NOW(), NOW());

-- Insert test tenant details
INSERT INTO tenant_details (id, user_id, email, mobile_number, first_name, last_name, room_number, room_rent_amount, total_pending_amount, is_rent_paid, property_id, created_at, updated_at) VALUES
(1, 4, 'tenant@test.com', '1234567893', 'Tenant', 'User', 'R101', 15000.00, 0.00, true, 1, NOW(), NOW()),
(2, 5, 'user@test.com', '1234567894', 'Regular', 'User', 'R102', 15000.00, 5000.00, false, 1, NOW(), NOW());

-- Insert test bank details
INSERT INTO bank_details_db (id, bank_name, account_number, ifsc_code, owner_user_id, created_at, updated_at) VALUES
(1, 'Test Bank', '1234567890123456', 'TEST0001234', 3, NOW(), NOW()),
(2, 'Another Bank', '9876543210987654', 'TEST0005678', 4, NOW(), NOW());

-- Insert test service requests
INSERT INTO service_request (id, tenant_id, request_type, description, status, created_date, updated_date, property_owner_id) VALUES
(1, 1, 'Plumbing', 'Leaky faucet in bathroom', 'Pending', NOW(), NOW(), 3),
(2, 1, 'Electrical', 'Light not working in bedroom', 'Completed', NOW(), NOW(), 3),
(3, 2, 'Maintenance', 'Door handle broken', 'Pending', NOW(), NOW(), 3);

-- Insert test rent records
INSERT INTO rent (id, tenant_id, amount, due_date, paid_date, status, payment_method, transaction_id, created_at, updated_at) VALUES
(1, 1, 15000.00, '2024-01-01', '2024-01-01', 'PAID', 'ONLINE', 'TXN001', NOW(), NOW()),
(2, 1, 15000.00, '2024-02-01', NULL, 'PENDING', NULL, NULL, NOW(), NOW()),
(3, 2, 15000.00, '2024-01-01', NULL, 'OVERDUE', NULL, NULL, NOW(), NOW());

-- Insert test tenant complaints
INSERT INTO tenant_raise_complaint_details (id, tenant_id, complaint_type, description, status, priority, created_date, updated_date, resolved_date) VALUES
(1, 1, 'Noise', 'Loud music from neighboring room', 'Pending', 'Medium', NOW(), NOW(), NULL),
(2, 2, 'Maintenance', 'AC not working properly', 'Resolved', 'High', NOW(), NOW(), NOW());

-- Insert test posts (if applicable)
INSERT INTO post (id, title, description, property_type, location, rent_amount, contact_email, contact_phone, user_id, created_at, updated_at, is_active) VALUES
(1, 'Spacious Room Available', 'Beautiful room in prime location', 'APARTMENT', 'Test City Center', 18000.00, 'owner@test.com', '1234567892', 3, NOW(), NOW(), true),
(2, 'Affordable Housing', 'Budget-friendly accommodation', 'HOUSE', 'Test Suburb', 12000.00, 'owner@test.com', '1234567892', 3, NOW(), NOW(), true);

-- Insert test property owner transactions
INSERT INTO property_owner_transaction_details (id, property_owner_id, tenant_id, amount, transaction_type, transaction_date, description, status) VALUES
(1, 3, 1, 15000.00, 'RENT_RECEIVED', NOW(), 'Monthly rent for January 2024', 'COMPLETED'),
(2, 3, 2, 5000.00, 'PENALTY', NOW(), 'Late payment penalty', 'PENDING');