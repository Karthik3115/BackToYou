-- Development Seed SQL (Reference only - DataSeeder also seeds sample records on empty DB when app.seed.enabled=true)
-- Passwords for all sample accounts below: Password@123 (BCrypt hash)
USE smart_lost_found;

INSERT IGNORE INTO users (id, full_name, email, password, phone, department, role, active) VALUES
(1, 'System Administrator', 'admin@smartlostfound.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L0w0b4bN2hV5r6m9H9fT6t9kP4G6', '+1-555-0100', 'Administration', 'ADMIN', TRUE),
(2, 'Campus Moderator', 'moderator@smartlostfound.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L0w0b4bN2hV5r6m9H9fT6t9kP4G6', '+1-555-0101', 'Campus Security', 'MODERATOR', TRUE),
(3, 'Aarav Sharma', 'student@smartlostfound.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L0w0b4bN2hV5r6m9H9fT6t9kP4G6', '+1-555-0102', 'Computer Science', 'USER', TRUE),
(4, 'Maya Patel', 'maya@smartlostfound.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L0w0b4bN2hV5r6m9H9fT6t9kP4G6', '+1-555-0103', 'Mechanical Engineering', 'USER', TRUE);
