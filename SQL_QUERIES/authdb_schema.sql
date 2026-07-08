CREATE DATABASE auth_db;

USE auth_db;

-- roles
CREATE TABLE IF NOT EXISTS roles (
    role_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- users_auth
CREATE TABLE IF NOT EXISTS users_auth (
    user_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    role ENUM('Admin','Instructor','Student') NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(150),
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,
    password_reset_token VARCHAR(255),
    password_reset_expires DATETIME NULL,
    failed_attempts INT DEFAULT 0,
    locked_until TIMESTAMP NULL
);