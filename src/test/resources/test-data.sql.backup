-- Test Data Initialization
-- This script inserts test data for integration tests

-- Clear existing data
DELETE FROM user_roles;
DELETE FROM property_owner_transaction_details;
DELETE FROM tenant_raise_complaint_details;
DELETE FROM service_request;
DELETE FROM rent;
DELETE FROM post;
DELETE FROM property_details;
DELETE FROM tenant_details;
DELETE FROM user;

-- Insert test users
INSERT INTO user (id, name, email, mobile_number, password, role, is_new_user) VALUES
(1, 'Admin User', 'admin@test.com', '1234567890', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN', false),
(2, 'Manager User', 'manager@test.com', '1234567891', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'MANAGER', false),
(3, 'Property Owner', 'owner@test.com', '1234567892', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'PROPERTY_OWNER', false),
(4, 'Tenant User', 'tenant@test.com', '1234567893', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'TENANT', false),
(5, 'Another Tenant', 'tenant2@test.com', '1234567894', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'TENANT', false),
(6, 'Test Owner 2', 'owner2@test.com', '1234567895', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'PROPERTY_OWNER', false);

-- Insert user roles
INSERT INTO user_roles (user_id, role) VALUES
(1, 'ADMIN'),
(2, 'MANAGER'),
(3, 'PROPERTY_OWNER'),
(4, 'TENANT'),
(5, 'TENANT'),
(6, 'PROPERTY_OWNER');

-- Insert tenant details
INSERT INTO tenant_details (id, user_id, room_number, room_rent_amount, total_pending_amount, move_in_date, lease_end_date, security_deposit) VALUES
(1, 4, 'A101', 15000.00, 5000.00, '2024-01-01', '2024-12-31', 30000.00),
(2, 5, 'A102', 16000.00, 0.00, '2024-02-01', '2025-01-31', 32000.00);

-- Insert property details
INSERT INTO property_details (id, property_name, property_address, property_type, total_rooms, available_rooms, rent_per_room, owner_id) VALUES
(1, 'Sunrise Apartments', '123 Main Street, City Center', 'APARTMENT', 20, 5, 15000.00, 3),
(2, 'Green Valley PG', '456 Park Avenue, Green Valley', 'PG', 30, 10, 12000.00, 6);

-- Insert posts
INSERT INTO post (id, property_name, property_description, property_address, property_price, user_id) VALUES
(1, 'Cozy Studio Apartment', 'Fully furnished studio apartment with modern amenities', '789 Oak Street, Downtown', 18000.00, 3),
(2, 'Shared Room in PG', 'Clean and comfortable shared accommodation', '321 Pine Road, Suburb', 8000.00, 6),
(3, 'Luxury 2BHK', 'Spacious 2BHK apartment with parking', '654 Elm Avenue, Uptown', 25000.00, 3);

-- Insert rent records
INSERT INTO rent (id, tenant_id, rent_amount, amount, due_date, is_paid, notes, payment_date) VALUES
(1, 1, 15000.00, 15000.00, '2024-01-05', true, 'January rent paid on time', '2024-01-03'),
(2, 1, 15000.00, 15000.00, '2024-02-05', false, 'February rent pending', NULL),
(3, 2, 16000.00, 16000.00, '2024-02-05', true, 'February rent paid', '2024-02-01'),
(4, 2, 16000.00, 16000.00, '2024-03-05', false, 'March rent pending', NULL);

-- Insert service requests
INSERT INTO service_request (id, tenant_id, request_type, description, status, priority, created_date) VALUES
(1, 1, 'PLUMBING', 'Kitchen sink is leaking', 'PENDING', 'HIGH', '2024-01-15 10:30:00'),
(2, 1, 'ELECTRICAL', 'Bedroom light not working', 'IN_PROGRESS', 'MEDIUM', '2024-01-20 14:15:00'),
(3, 2, 'CLEANING', 'Common area needs deep cleaning', 'COMPLETED', 'LOW', '2024-01-10 09:00:00'),
(4, 2, 'MAINTENANCE', 'AC not cooling properly', 'PENDING', 'HIGH', '2024-02-01 16:45:00');

-- Insert tenant complaints
INSERT INTO tenant_raise_complaint_details (id, tenant_id, complaint_type, description, status, priority, created_date) VALUES
(1, 1, 'NOISE', 'Loud music from neighboring room', 'PENDING', 'MEDIUM', '2024-01-18 22:30:00'),
(2, 1, 'FACILITY', 'Gym equipment is broken', 'RESOLVED', 'LOW', '2024-01-12 08:00:00'),
(3, 2, 'SECURITY', 'Main gate lock is not working', 'IN_PROGRESS', 'HIGH', '2024-02-05 19:15:00');

-- Insert property owner transactions
INSERT INTO property_owner_transaction_details (id, property_owner_id, tenant_id, amount, transaction_type, transaction_date, description, status) VALUES
(1, 3, 1, 15000.00, 'RENT_PAYMENT', '2024-01-03 10:00:00', 'January rent payment received', 'COMPLETED'),
(2, 3, 1, 30000.00, 'SECURITY_DEPOSIT', '2024-01-01 12:00:00', 'Security deposit received', 'COMPLETED'),
(3, 6, 2, 16000.00, 'RENT_PAYMENT', '2024-02-01 11:30:00', 'February rent payment received', 'COMPLETED'),
(4, 6, 2, 32000.00, 'SECURITY_DEPOSIT', '2024-02-01 12:00:00', 'Security deposit received', 'COMPLETED');

-- Reset auto increment sequences
ALTER TABLE user AUTO_INCREMENT = 7;
ALTER TABLE tenant_details AUTO_INCREMENT = 3;
ALTER TABLE property_details AUTO_INCREMENT = 3;
ALTER TABLE post AUTO_INCREMENT = 4;
ALTER TABLE rent AUTO_INCREMENT = 5;
ALTER TABLE service_request AUTO_INCREMENT = 5;
ALTER TABLE tenant_raise_complaint_details AUTO_INCREMENT = 4;
ALTER TABLE property_owner_transaction_details AUTO_INCREMENT = 5;