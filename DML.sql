--DATES ARE RELATIVE TO TODAY SO SESSIONS/CLASSES ARE ALWAYS NEXT WEEK
--date_trunc('week', now())::date = monday this week, +7 = next monday

INSERT INTO admin_staff (first_name, last_name, email, phone) VALUES
('Laura',  'Chen',     'laura.chen@fitclub.ca',     '613-555-0101'),
('David',  'Okafor',   'david.okafor@fitclub.ca',   '613-555-0102'),
('Hannah', 'Tremblay', 'hannah.tremblay@fitclub.ca','613-555-0103');

INSERT INTO trainer (first_name, last_name, phone, email) VALUES
('Alex',   'Morgan', '613-555-0201', 'alex.morgan@fitclub.ca'),
('Priya',  'Sharma', '613-555-0202', 'priya.sharma@fitclub.ca'),
('Marcus', 'Bell',   '613-555-0203', 'marcus.bell@fitclub.ca'),
('Sofia',  'Rossi',  '613-555-0204', 'sofia.rossi@fitclub.ca');

INSERT INTO certification (trainer_id, certification_description) VALUES
(1, 'NASM Certified Personal Trainer'),
(1, 'Yoga Alliance RYT-200'),
(2, 'ACE Group Fitness Instructor'),
(2, 'CPR/AED'),
(3, 'Spinning Instructor Certification'),
(4, 'Pilates Mat Certification'),
(4, 'CSEP Certified Personal Trainer');

--recurring = repeats every week on that weekday
INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_recurring) VALUES
(1, date_trunc('week', now())::date - 7, date_trunc('week', now())::date - 7 + TIME '08:00', date_trunc('week', now())::date - 7 + TIME '12:00', TRUE),
(1, date_trunc('week', now())::date - 5, date_trunc('week', now())::date - 5 + TIME '08:00', date_trunc('week', now())::date - 5 + TIME '12:00', TRUE),
(1, date_trunc('week', now())::date - 3, date_trunc('week', now())::date - 3 + TIME '13:00', date_trunc('week', now())::date - 3 + TIME '17:00', TRUE),
(2, date_trunc('week', now())::date - 6, date_trunc('week', now())::date - 6 + TIME '09:00', date_trunc('week', now())::date - 6 + TIME '13:00', TRUE),
(2, date_trunc('week', now())::date - 4, date_trunc('week', now())::date - 4 + TIME '09:00', date_trunc('week', now())::date - 4 + TIME '13:00', TRUE),
(3, date_trunc('week', now())::date - 7, date_trunc('week', now())::date - 7 + TIME '09:00', date_trunc('week', now())::date - 7 + TIME '20:00', TRUE),
(3, date_trunc('week', now())::date - 2, date_trunc('week', now())::date - 2 + TIME '10:00', date_trunc('week', now())::date - 2 + TIME '14:00', TRUE),
(4, date_trunc('week', now())::date - 4, date_trunc('week', now())::date - 4 + TIME '16:00', date_trunc('week', now())::date - 4 + TIME '20:00', TRUE),
(4, date_trunc('week', now())::date + 9, date_trunc('week', now())::date + 9 + TIME '14:00', date_trunc('week', now())::date + 9 + TIME '18:00', FALSE);

INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_recurring)
VALUES (1, '2030-01-01', '2030-01-01 08:00', '2030-01-01 12:00', FALSE);

INSERT INTO room (room_name, room_type, capacity) VALUES
('Studio A',  'Studio',         20),
('Studio B',  'Studio',         15),
('PT Room 1', 'Training Room',   2),
('PT Room 2', 'Training Room',   2),
('Spin Room', 'Cycling Studio', 12);

INSERT INTO equipment (room_id, status, equipment_name, equipment_type) VALUES
(5, 'operational',  'Keiser M3i Bike #1',      'Spin Bike'),
(5, 'under_repair', 'Keiser M3i Bike #2',      'Spin Bike'),
(3, 'needs_repair', 'Life Fitness Treadmill',  'Cardio'),
(3, 'operational',  'Adjustable Bench',        'Strength'),
(4, 'operational',  'Cable Crossover Machine', 'Strength'),
(1, 'operational',  'Sound System',            'Audio');

INSERT INTO maintenance_log (equipment_id, admin_id, issue_description, reported_date, resolved_date, repair_status) VALUES
(2, 1, 'Resistance knob not changing resistance', CURRENT_DATE - 5,  NULL,              'in_progress'),
(3, 2, 'Belt slipping at speeds above 10 km/h',   CURRENT_DATE - 1,  NULL,              'reported'),
(1, 2, 'Pedal strap torn',                        CURRENT_DATE - 30, CURRENT_DATE - 27, 'resolved'),
(6, 3, 'Left speaker crackling',                  CURRENT_DATE - 20, CURRENT_DATE - 18, 'resolved');

INSERT INTO member (email, date_of_birth, gender, first_name, last_name, phone) VALUES
('john.doe@email.com',       '1995-04-12', 'Male',   'John',    'Doe',      '613-555-1001'),
('jane.doe@email.com',       '1990-09-23', 'Female', 'Jane',    'Doe',      '613-555-1002'),
('michael.nguyen@email.com', '1988-01-30', 'Male',   'Michael', 'Nguyen',   '613-555-1003'),
('sarah.w@email.com',        '2000-07-15', 'Female', 'Sarah',   'Williams', '613-555-1004'),
('daniel.garcia@email.com',  '1998-11-02', 'Other',  'Daniel',  'Garcia',   '613-555-1005');

--goal_id has no identity so ids are typed in
INSERT INTO fitness_goal (goal_id, member_id, goal_type, start_date, target_date, status, target_value) VALUES
(1, 1, 'Target Weight (kg)', CURRENT_DATE - 60,  CURRENT_DATE + 60,  'active',   80.0),
(2, 1, 'Body Fat %',         CURRENT_DATE - 200, CURRENT_DATE - 100, 'achieved', 18.0),
(3, 2, 'Resting Heart Rate', CURRENT_DATE - 30,  CURRENT_DATE + 90,  'active',   60.0),
(4, 3, 'Target Weight (kg)', CURRENT_DATE - 45,  CURRENT_DATE + 45,  'active',   75.0),
(5, 4, 'Body Fat %',         CURRENT_DATE - 20,  CURRENT_DATE + 100, 'active',   22.0),
(6, 5, 'Target Weight (kg)', CURRENT_DATE - 10,  CURRENT_DATE + 120, 'active',   70.0);

INSERT INTO health_entry (recorded_at, member_id, height, heart_rate, body_fat_pct, weight_kgs) VALUES
(CURRENT_DATE - 60 + TIME '07:30', 1, 180, 72, 21.5, 86.5),
(CURRENT_DATE - 30 + TIME '07:30', 1, 180, 70, 20.4, 84.2),
(CURRENT_DATE - 2  + TIME '07:45', 1, 180, 68, 19.8, 82.9),
(CURRENT_DATE - 30 + TIME '18:00', 2, 165, 68, 24.0, 62.0),
(CURRENT_DATE - 5  + TIME '18:10', 2, 165, 64, 23.6, 61.4),
(CURRENT_DATE - 45 + TIME '12:00', 3, 175, 75, 22.0, 80.1),
(CURRENT_DATE - 7  + TIME '12:15', 3, 175, 73, 21.1, 78.3),
(CURRENT_DATE - 20 + TIME '09:00', 4, 170, 70, 26.0, 65.0),
(CURRENT_DATE - 1  + TIME '09:05', 4, 170, 69, 25.2, 64.2),
(CURRENT_DATE - 10 + TIME '17:30', 5, 178, 78, 20.0, 74.0);

INSERT INTO group_class (trainer_id, room_id, admin_id, start_time, end_time, max_capacity, class_date, class_name, class_status) VALUES
(1, 1, 1, date_trunc('week', now())::date + 7  + TIME '09:00', date_trunc('week', now())::date + 7  + TIME '10:00', 15, date_trunc('week', now())::date + 7,  'Morning Yoga', 'scheduled'),
(2, 2, 1, date_trunc('week', now())::date + 8  + TIME '10:00', date_trunc('week', now())::date + 8  + TIME '11:00', 12, date_trunc('week', now())::date + 8,  'HIIT Blast',   'scheduled'),
(3, 5, 2, date_trunc('week', now())::date + 7  + TIME '18:00', date_trunc('week', now())::date + 7  + TIME '19:00', 12, date_trunc('week', now())::date + 7,  'Evening Spin', 'scheduled'),
(4, 1, 2, date_trunc('week', now())::date + 10 + TIME '17:00', date_trunc('week', now())::date + 10 + TIME '18:00',  3, date_trunc('week', now())::date + 10, 'Pilates Core', 'scheduled'),
(3, 5, 2, date_trunc('week', now())::date - 7  + TIME '18:00', date_trunc('week', now())::date - 7  + TIME '19:00', 12, date_trunc('week', now())::date - 7,  'Evening Spin', 'completed');

--class 4 (Pilates Core) is full after this
INSERT INTO registers_for (member_id, class_id, registration_date) VALUES
(1, 1, CURRENT_DATE - 3),
(2, 1, CURRENT_DATE - 3),
(3, 1, CURRENT_DATE - 2),
(2, 2, CURRENT_DATE - 4),
(5, 2, CURRENT_DATE - 1),
(3, 3, CURRENT_DATE - 2),
(4, 3, CURRENT_DATE - 2),
(1, 4, CURRENT_DATE - 6),
(4, 4, CURRENT_DATE - 5),
(5, 4, CURRENT_DATE - 1),
(1, 5, CURRENT_DATE - 14),
(3, 5, CURRENT_DATE - 13),
(4, 5, CURRENT_DATE - 12);

INSERT INTO pt_session (trainer_id, member_id, session_date, room_id, start_time, end_time, status) VALUES
(1, 1, date_trunc('week', now())::date + 9,  3, date_trunc('week', now())::date + 9  + TIME '08:00', date_trunc('week', now())::date + 9  + TIME '09:00', 'scheduled'),
(2, 2, date_trunc('week', now())::date + 10, 4, date_trunc('week', now())::date + 10 + TIME '09:00', date_trunc('week', now())::date + 10 + TIME '10:00', 'scheduled'),
(3, 3, date_trunc('week', now())::date + 12, 3, date_trunc('week', now())::date + 12 + TIME '10:00', date_trunc('week', now())::date + 12 + TIME '11:00', 'scheduled'),
(4, 4, date_trunc('week', now())::date + 9,  4, date_trunc('week', now())::date + 9  + TIME '15:00', date_trunc('week', now())::date + 9  + TIME '16:00', 'scheduled'),
(1, 1, date_trunc('week', now())::date - 3,  3, date_trunc('week', now())::date - 3  + TIME '13:00', date_trunc('week', now())::date - 3  + TIME '14:00', 'completed'),
(3, 5, date_trunc('week', now())::date + 7,  4, date_trunc('week', now())::date + 7  + TIME '09:00', date_trunc('week', now())::date + 7  + TIME '10:00', 'scheduled');

--BILL TOTAL COMES FROM bill_total VIEW
INSERT INTO bill (member_id, admin_id, issue_date, due_date, status) VALUES
(1, 1, CURRENT_DATE - 30, CURRENT_DATE - 15, 'paid'),
(2, 1, CURRENT_DATE - 20, CURRENT_DATE - 5,  'partially_paid'),
(3, 2, CURRENT_DATE - 10, CURRENT_DATE + 5,  'pending'),
(4, 3, CURRENT_DATE - 7,  CURRENT_DATE + 7,  'paid'),
(5, 3, CURRENT_DATE - 1,  CURRENT_DATE + 14, 'pending');

INSERT INTO bill_line_item (line_no, bill_id, description, service_type, amount) VALUES
(1, 1, 'Monthly membership',                   'membership',        59.99),
(2, 1, 'Personal training session with Alex',  'personal_training', 75.00),
(1, 2, 'Monthly membership',                   'membership',        59.99),
(2, 2, 'HIIT Blast drop-in',                   'group_class',       15.00),
(1, 3, 'Monthly membership',                   'membership',        59.99),
(2, 3, 'Evening Spin drop-in',                 'group_class',       15.00),
(3, 3, 'Personal training session with Marcus','personal_training', 75.00),
(1, 4, 'Monthly membership',                   'membership',        59.99),
(1, 5, 'Monthly membership',                   'membership',        59.99),
(2, 5, 'Pilates Core drop-in',                 'group_class',       15.00);

INSERT INTO payment (bill_id, amount, payment_method, payment_done, status) VALUES
(1, 134.99, 'credit_card', TRUE, 'completed'),
(2,  40.00, 'debit_card',  TRUE, 'completed'),
(4,  30.00, 'e_transfer',  TRUE, 'completed'),
(4,  29.99, 'cash',        TRUE, 'completed');

--check row counts
SELECT 'admin_staff' AS table_name, COUNT(*) FROM admin_staff
UNION ALL SELECT 'trainer', COUNT(*) FROM trainer
UNION ALL SELECT 'certification', COUNT(*) FROM certification
UNION ALL SELECT 'trainer_availability', COUNT(*) FROM trainer_availability
UNION ALL SELECT 'room', COUNT(*) FROM room
UNION ALL SELECT 'equipment', COUNT(*) FROM equipment
UNION ALL SELECT 'maintenance_log', COUNT(*) FROM maintenance_log
UNION ALL SELECT 'member', COUNT(*) FROM member
UNION ALL SELECT 'fitness_goal', COUNT(*) FROM fitness_goal
UNION ALL SELECT 'health_entry', COUNT(*) FROM health_entry
UNION ALL SELECT 'group_class', COUNT(*) FROM group_class
UNION ALL SELECT 'registers_for', COUNT(*) FROM registers_for
UNION ALL SELECT 'pt_session', COUNT(*) FROM pt_session
UNION ALL SELECT 'bill', COUNT(*) FROM bill
UNION ALL SELECT 'bill_line_item', COUNT(*) FROM bill_line_item
UNION ALL SELECT 'payment', COUNT(*) FROM payment;






--RUNNING MANAGEMENT SYSTEM TESTS--



--test register trainer--

SELECT * FROM trainer;
DELETE FROM trainer WHERE email = 'test.trainer@fitclub.ca';
SELECT * FROM trainer

--test register admin-
SELECT * FROM admin_staff;
DELETE FROM admin_staff WHERE email IN ('example.admin@fitclub.ca', 'test.admin@fitclub.ca');
SELECT * FROM admin_staff;

--test register member--
SELECT * FROM member;
DELETE FROM member WHERE email IN ('example.member@email.com', 'test.member@email.com');
SELECT * FROM member;

--test edit member--
SELECT * FROM member;
UPDATE member
SET first_name = 'Daniel', last_name = 'Garcia', email = 'daniel.garcia@email.com',
    phone = '613-555-1005', date_of_birth = '1998-11-02', gender = 'Other'
WHERE member_id = 5;
SELECT * FROM member;

--test health entry--
SELECT * FROM health_entry;
DELETE FROM health_entry WHERE heart_rate IN (98, 99);
SELECT * FROM health_entry;


--test add fitness goal--
SELECT * FROM fitness_goal;
DELETE FROM fitness_goal WHERE goal_id IN (100, 101, 102);
SELECT * FROM fitness_goal;

--test group cless registration
SELECT * FROM registers_for;
DELETE FROM registers_for WHERE registration_date = CURRENT_DATE;

--test pt session registration:--
SELECT * FROM pt_session;
DELETE FROM pt_session WHERE session_id IN (100, 101, 102, 103);

