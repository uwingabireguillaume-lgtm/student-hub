-- Optional demo data. Run after the application has created the table.
USE unilak_student_hub;

INSERT INTO students (full_name, email, registration_number, faculty, department, year_of_study) VALUES
('Alice Uwase',    'alice.uwase@example.com',    'UNILAK-2023-001', 'Applied Sciences', 'Software Engineering', 4),
('Eric Niyonzima', 'eric.niyonzima@example.com', 'UNILAK-2023-002', 'Applied Sciences', 'Information Technology', 3),
('Grace Mukamana', 'grace.mukamana@example.com', 'UNILAK-2024-003', 'Business',         'Accounting', 2);
