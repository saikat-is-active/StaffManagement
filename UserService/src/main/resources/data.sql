
INSERT INTO user_table
(username, first_name, last_name, employee_id, email, phone, dob, address, department, designation, status, role, created_at, updated_at)
VALUES
    ('rahul.sharma', 'Rahul', 'Sharma', NULL, 'rahul.sharma@example.com', '9876543210', '1999-04-12', 'Kolkata, West Bengal, India', NULL, NULL, 'UNDER_REVIEW', 'USER', CURRENT_DATE, CURRENT_DATE),

    ('priya.das', 'Priya', 'Das', NULL, 'priya.das@example.com', '9876543211', '2000-08-21', 'Bhubaneswar, Odisha, India', NULL, NULL, 'UNDER_REVIEW', 'USER', CURRENT_DATE, CURRENT_DATE),

    ('arjun.patel', 'Arjun', 'Patel', NULL, 'arjun.patel@example.com', '9876543212', '1997-02-15', 'Ahmedabad, Gujarat, India', NULL, NULL, 'UNDER_REVIEW', 'USER', CURRENT_DATE, CURRENT_DATE),

    ('sneha.mukherjee', 'Sneha', 'Mukherjee', NULL, 'sneha.mukherjee@example.com', '9876543213', '2001-06-30', 'Durgapur, West Bengal, India', NULL, NULL, 'UNDER_REVIEW', 'USER', CURRENT_DATE, CURRENT_DATE),

    ('vikram.reddy', 'Vikram', 'Reddy', NULL, 'vikram.reddy@example.com', '9876543214', '1998-12-09', 'Hyderabad, Telangana, India', NULL, NULL, 'UNDER_REVIEW', 'USER', CURRENT_DATE, CURRENT_DATE),

-- ADMIN USER
    ('saikat.bera', 'Saikat', 'Bera', 'ADMIN001', 'saikat@gmail.com', '9876543215', '2000-01-15', 'West Bengal, India', NULL, NULL, 'ACTIVE', 'ADMIN', CURRENT_DATE, CURRENT_DATE);
