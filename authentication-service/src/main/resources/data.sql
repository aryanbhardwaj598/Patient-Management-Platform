-- Insert default roles
INSERT INTO roles (name, description) VALUES 
('PATIENT', 'Standard patient user'),
('DOCTOR', 'Medical practitioner'),
('ADMIN', 'System administrator'),
('SUPER_ADMIN', 'Super administrator'),
('HOSPITAL_ADMIN', 'Hospital administrator'),
('NURSE', 'Nursing staff'),
('RECEPTIONIST', 'Reception staff');

-- Insert default permissions
INSERT INTO permissions (name, description, resource, action) VALUES
-- Patient permissions
('VIEW_OWN_PROFILE', 'View own profile', 'profile', 'read'),
('UPDATE_OWN_PROFILE', 'Update own profile', 'profile', 'update'),
('BOOK_APPOINTMENT', 'Book appointments', 'appointment', 'create'),
('VIEW_OWN_APPOINTMENTS', 'View own appointments', 'appointment', 'read'),
('CANCEL_OWN_APPOINTMENT', 'Cancel own appointments', 'appointment', 'delete'),
('VIEW_OWN_MEDICAL_HISTORY', 'View own medical history', 'medical_history', 'read'),

-- Doctor permissions
('VIEW_PATIENT_PROFILE', 'View patient profiles', 'patient', 'read'),
('UPDATE_PATIENT_RECORDS', 'Update patient records', 'patient', 'update'),
('MANAGE_APPOINTMENTS', 'Manage appointments', 'appointment', 'update'),
('VIEW_MEDICAL_HISTORY', 'View medical history', 'medical_history', 'read'),
('PRESCRIBE_MEDICATION', 'Prescribe medication', 'prescription', 'create'),
('VIEW_DOCTOR_SCHEDULE', 'View doctor schedule', 'schedule', 'read'),
('UPDATE_DOCTOR_SCHEDULE', 'Update doctor schedule', 'schedule', 'update'),

-- Admin permissions
('MANAGE_USERS', 'Manage users', 'user', 'all'),
('MANAGE_DOCTORS', 'Manage doctors', 'doctor', 'all'),
('MANAGE_PATIENTS', 'Manage patients', 'patient', 'all'),
('SYSTEM_CONFIGURATION', 'System configuration', 'system', 'update'),
('VIEW_REPORTS', 'View reports', 'report', 'read'),
('MANAGE_BILLING', 'Manage billing', 'billing', 'all'),
('MANAGE_HOSPITAL_SETTINGS', 'Manage hospital settings', 'hospital', 'update'),
('MANAGE_ROLES', 'Manage roles', 'role', 'all'),
('MANAGE_PERMISSIONS', 'Manage permissions', 'permission', 'all'),

-- Super Admin permissions
('MANAGE_ADMINS', 'Manage administrators', 'admin', 'all'),
('SYSTEM_MAINTENANCE', 'System maintenance', 'system', 'all'),
('AUDIT_LOGS', 'View audit logs', 'audit', 'read'),
('BACKUP_RESTORE', 'Backup and restore', 'backup', 'all');

-- Assign permissions to roles
-- Patient role permissions
INSERT INTO role_permissions (role_id, permission_id) 
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'PATIENT' AND p.name IN (
    'VIEW_OWN_PROFILE', 'UPDATE_OWN_PROFILE', 'BOOK_APPOINTMENT', 
    'VIEW_OWN_APPOINTMENTS', 'CANCEL_OWN_APPOINTMENT', 'VIEW_OWN_MEDICAL_HISTORY'
);

-- Doctor role permissions
INSERT INTO role_permissions (role_id, permission_id) 
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'DOCTOR' AND p.name IN (
    'VIEW_OWN_PROFILE', 'UPDATE_OWN_PROFILE', 'VIEW_PATIENT_PROFILE', 
    'UPDATE_PATIENT_RECORDS', 'MANAGE_APPOINTMENTS', 'VIEW_MEDICAL_HISTORY',
    'PRESCRIBE_MEDICATION', 'VIEW_DOCTOR_SCHEDULE', 'UPDATE_DOCTOR_SCHEDULE'
);

-- Admin role permissions
INSERT INTO role_permissions (role_id, permission_id) 
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'ADMIN' AND p.name IN (
    'VIEW_OWN_PROFILE', 'UPDATE_OWN_PROFILE', 'MANAGE_USERS', 'MANAGE_DOCTORS', 
    'MANAGE_PATIENTS', 'SYSTEM_CONFIGURATION', 'VIEW_REPORTS', 'MANAGE_BILLING',
    'MANAGE_HOSPITAL_SETTINGS', 'MANAGE_ROLES', 'MANAGE_PERMISSIONS'
);

-- Super Admin role permissions (all permissions)
INSERT INTO role_permissions (role_id, permission_id) 
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'SUPER_ADMIN';
