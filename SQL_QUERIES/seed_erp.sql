USE erp_db;

-- insert departments first (your provided values)
INSERT INTO departments (department_id, name, code, created_at) VALUES
(12, 'Artificial Intelligence', 'CSAI', '2025-11-25 19:52:18'),
(13, 'Biosciences', 'CSB', '2025-11-25 19:52:18'),
(14, 'Design', 'CSD', '2025-11-25 19:52:18'),
(16, 'Computer Science and Economics', 'CSEcon', '2025-11-25 19:52:18'),
(17, 'Social Sciences', 'CSSS', '2025-11-25 19:52:18'),
(18, 'Electronics & Communication Engineering', 'ECE', '2025-11-25 19:52:18'),
(19, 'Electronics & VLSI Engineering', 'EVE', '2025-11-25 19:52:18'),
(20, 'Computer Science and Engineering', 'CSE', '2025-11-25 19:53:49')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- insert terms (used by sections)
INSERT INTO terms (term_id, name, semester, year, start_date, end_date, created_at) VALUES
(1, 'Fall 2025', 'Fall', 2025, '2025-07-01', '2025-12-31', '2025-10-24 10:06:21'),
(2, 'Monsoon 2025', 'Fall', 2025, '2025-07-01', '2025-12-15', '2025-10-25 12:02:05'),
(3, 'Winter 2025', 'Winter', 2025, '2025-01-05', '2025-04-30', '2025-10-25 12:02:05'),
(4, 'Summer 2025', 'Summer', 2025, '2025-05-10', '2025-06-30', '2025-10-25 12:02:05')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- insert courses (now that departments exist)
INSERT INTO courses (course_id, code, title, credits, department_id, description, level, active, created_at, updated_at) VALUES
(1, 'CSE101', 'Introduction to Programming', 4, NULL, 'Intro to Java programming', 'UG', 1, '2025-10-24 10:06:28', NULL),
(2, 'CSE201', 'Data Structures', 4, NULL, 'Data structures & algorithms', 'UG', 1, '2025-10-24 10:06:28', NULL),
(3, 'MTH240', 'Real Analysis', 4, NULL, NULL, NULL, 1, '2025-11-21 05:47:23', NULL),
(4, 'MTH203', 'Math-3', 4, NULL, NULL, NULL, 1, '2025-11-25 13:16:16', NULL),
(5, 'HCI', 'IHCI 102', 4, 14, NULL, NULL, 1, '2025-11-25 20:04:34', NULL)
ON DUPLICATE KEY UPDATE code=VALUES(code);

-- insert instructors (may reference department_id which exists)
INSERT INTO instructors (user_id, name, email, department_id, hire_date, status, created_at, updated_at) VALUES
(12, 'Pankaj Jalote', 'pankaj@gmail.com', NULL, NULL, 'ACTIVE', '2025-11-25 19:42:01', NULL),
(13, 'Pragma Kar', 'pragma@gmail.com', NULL, NULL, 'ACTIVE', '2025-11-25 19:42:39', NULL),
(14, 'Sanjit Kaul', 'sanjit@gmail.com', NULL, NULL, 'ACTIVE', '2025-11-25 19:43:17', NULL),
(15, 'Nabanita Ray', 'nabanita@gmail.com', NULL, NULL, 'ACTIVE', '2025-11-25 19:43:47', NULL)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- insert students (must exist before enrollments)
INSERT INTO students (user_id, roll_no, program, year, name, email, date_of_birth, enroll_date, status, created_at, updated_at) VALUES
(16, 'AUTO-16', 'B.Tech CSE', 1, 'Rohan Singh', NULL, NULL, NULL, 'ACTIVE', '2025-11-25 19:44:17', NULL),
(17, 'AUTO-17', 'B.Tech CSE', 1, 'Sambhav Jain', NULL, NULL, NULL, 'ACTIVE', '2025-11-25 19:44:38', NULL),
(18, 'AUTO-18', 'B.Tech CSE', 1, 'Krish', NULL, NULL, NULL, 'ACTIVE', '2025-11-25 19:44:55', NULL),
(19, 'AUTO-19', 'B.Tech CSE', 1, 'Shabd Yadav', 'shabdyadav@gmail.com', NULL, NULL, 'ACTIVE', '2025-11-25 19:45:12', '2025-11-25 22:09:42')
ON DUPLICATE KEY UPDATE roll_no=VALUES(roll_no);

-- insert sections (courses & instructors & terms now exist)
INSERT INTO sections
(section_id, course_id, instructor_id, day_time, room, capacity, status, enrolled_count,
 semester, year, term_id, start_date, end_date, created_at, updated_at,
 add_deadline, drop_deadline)
VALUES
(1, 1, 12, 'Mon-Wed 10:00-11:30', 'C102', 40, 'OPEN', 4, 'Fall', 2025, 1, '2025-07-01', '2025-12-31',
 '2025-10-24 10:06:50', '2025-11-27 17:50:21', '2025-11-26', '2025-11-30'),
(2, 2, 14, 'Tue-Thu 14:00-15:30', 'Room 102', 35, 'OPEN', 4, 'Fall', 2025, 1, '2025-07-01', '2025-12-31',
 '2025-10-24 10:06:50', '2025-11-25 21:50:26', '2025-11-25', '2025-11-29'),
(4, 3, 15, 'Tue 9:30- 11:00', 'C01', 40, 'OPEN', 0, '2', 2025, 4, NULL, NULL,
 '2025-11-21 14:48:15', '2025-11-25 20:03:45', '2025-10-02', '2025-11-21'),
(5, 4, 15, 'Tue, Fri 9:30-11:00', 'C01', 60, 'OPEN', 0, '2', 2, NULL, NULL, NULL,
 '2025-11-25 20:03:23', '2025-11-25 20:03:38', NULL, NULL),
(6, 5, 13, 'Wed, Fri 11:00- 12:30', 'C101', 330, 'OPEN', 0, '1', 1, NULL, NULL, NULL,
 '2025-11-25 20:05:20', '2025-11-25 21:42:24', '2025-11-26', '2025-11-30')
ON DUPLICATE KEY UPDATE course_id=VALUES(course_id);

-- insert enrollments (now that students & sections exist)
INSERT INTO enrollments (enrollment_id, user_id, section_id, status, created_at, updated_at) VALUES
(10, 16, 1, 'ENROLLED', '2025-11-25 21:41:03', NULL),
(11, 19, 2, 'ENROLLED', '2025-11-25 21:50:26', NULL)
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);

-- insert attendance (now that enrollments exist)
INSERT INTO attendance (attendance_id, enrollment_id, attend_date, present) VALUES
(1, 10, '2025-11-26', 1),
(2, 11, '2025-11-26', 1)
ON DUPLICATE KEY UPDATE attendance_id=VALUES(attendance_id);

-- insert grade_weights (sections already exist)
INSERT INTO grade_weights (section_id, quiz_weight, mid_weight, endsem_weight, updated_by, updated_at) VALUES
(1, 0.2, 0.4, 0.4, 12, '2025-11-25 20:19:47'),
(2, 0.2, 0.3, 0.5, NULL, '2025-11-15 12:39:57'),
(4, 0.2, 0.4, 0.4, 2, '2025-11-25 15:55:45')
ON DUPLICATE KEY UPDATE quiz_weight=VALUES(quiz_weight);

-- insert grades (enrollments exist)
INSERT INTO grades
(grade_id, enrollment_id, component, score, final_grade, quiz_score, midterm_score, endsem_score, final_score, computed_at, created_at, updated_at)
VALUES
(26, 11, NULL, NULL, 'A', 90, 85, 87, 87, NULL, '2025-11-27 17:46:29', '2025-11-27 20:21:47')
ON DUPLICATE KEY UPDATE final_grade=VALUES(final_grade);

-- insert grade_components example (optional)
INSERT INTO grade_components (component_id, enrollment_id, component_name, weight, score, created_at) VALUES
(1, 11, 'Quiz 1', 0.1, 90, '2025-11-26 12:00:00')
ON DUPLICATE KEY UPDATE component_name=VALUES(component_name);

-- settings
INSERT INTO settings (setting_key, setting_value, updated_by, updated_at) VALUES
('maintenance_mode', 'ON', NULL, '2025-11-27 21:04:31')
ON DUPLICATE KEY UPDATE setting_value=VALUES(setting_value);

-- standard_status
INSERT INTO standard_status (status_id, name, description) VALUES
(1, 'ACTIVE', 'Active record'),
(2, 'INACTIVE', 'Inactive'),
(3, 'ALUMNI', 'Alumni')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- admin_logs example (optional)
INSERT INTO admin_logs (admin_username, action_type, action_description, action_time) VALUES
('Rakesh','SETTING_CHANGE','Turned on maintenance mode','2025-11-27 21:04:31');

