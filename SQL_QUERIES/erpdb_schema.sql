CREATE DATABASE erp_db;

USE erp_db;

-- departments (must exist before courses and instructors)
CREATE TABLE IF NOT EXISTS departments (
    department_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    code VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- terms (used by sections)
CREATE TABLE IF NOT EXISTS terms (
    term_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    semester ENUM('Spring','Summer','Fall','Winter'),
    year INT NOT NULL,
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- courses (references departments)
CREATE TABLE IF NOT EXISTS courses (
    course_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    credits INT NOT NULL DEFAULT 0,
    department_id INT,
    description TEXT,
    level VARCHAR(50),
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

-- instructors (references departments)
CREATE TABLE IF NOT EXISTS instructors (
    user_id INT NOT NULL PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(150),
    department_id INT,
    hire_date DATE,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

-- students
CREATE TABLE IF NOT EXISTS students (
    user_id INT NOT NULL PRIMARY KEY,
    roll_no VARCHAR(50) UNIQUE,
    program VARCHAR(150),
    year INT,
    name VARCHAR(255),
    email VARCHAR(150),
    date_of_birth DATE,
    enroll_date DATE,
    status ENUM('ACTIVE','INACTIVE','ALUMNI') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP
);

-- sections (references courses, instructors, terms)
CREATE TABLE IF NOT EXISTS sections (
    section_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    instructor_id INT,
    day_time VARCHAR(100),
    room VARCHAR(100),
    capacity INT NOT NULL DEFAULT 0,
    status ENUM('OPEN','CLOSED','CANCELLED') DEFAULT 'OPEN',
    enrolled_count INT NOT NULL DEFAULT 0,
    semester VARCHAR(20),
    year INT,
    term_id INT,
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    add_deadline DATE,
    drop_deadline DATE,
    FOREIGN KEY (course_id) REFERENCES courses(course_id),
    FOREIGN KEY (instructor_id) REFERENCES instructors(user_id),
    FOREIGN KEY (term_id) REFERENCES terms(term_id)
);

-- enrollments (references students and sections) -- must be after students & sections
CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    section_id INT NOT NULL,
    status ENUM('ENROLLED','DROPPED') DEFAULT 'ENROLLED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES students(user_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

-- attendance (references enrollments)
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    attend_date DATE NOT NULL,
    present TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
);

-- grade_components (references enrollments)
CREATE TABLE IF NOT EXISTS grade_components (
    component_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    component_name VARCHAR(100) NOT NULL,
    weight DOUBLE DEFAULT 0,
    score DOUBLE DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
);

-- grades (references enrollments)
CREATE TABLE IF NOT EXISTS grades (
    grade_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL UNIQUE,
    component VARCHAR(100),
    score DOUBLE,
    final_grade VARCHAR(10),
    quiz_score DOUBLE DEFAULT 0,
    midterm_score DOUBLE DEFAULT 0,
    endsem_score DOUBLE DEFAULT 0,
    final_score DOUBLE,
    computed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
);

-- grade_weights (section_id is PK referencing sections)
CREATE TABLE IF NOT EXISTS grade_weights (
    section_id INT NOT NULL PRIMARY KEY,
    quiz_weight DOUBLE DEFAULT 0.2,
    mid_weight DOUBLE DEFAULT 0.3,
    endsem_weight DOUBLE DEFAULT 0.5,
    updated_by INT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

-- settings
CREATE TABLE IF NOT EXISTS settings (
    setting_key VARCHAR(100) NOT NULL PRIMARY KEY,
    setting_value VARCHAR(255),
    updated_by INT,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP
);

-- admin_logs
CREATE TABLE IF NOT EXISTS admin_logs (
    log_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    admin_username VARCHAR(50) NOT NULL,
    action_type ENUM('ADD_USER','DELETE_USER','UPDATE_USER','TOGGLE_STATUS','EXPORT','SETTING_CHANGE','LOGIN','LOGOUT','OTHER') DEFAULT 'OTHER',
    action_description TEXT NOT NULL,
    action_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- standard_status
CREATE TABLE IF NOT EXISTS standard_status (
    status_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);