USE auth_db;

INSERT INTO roles (role_id, role_name, description, created_at) VALUES
(1, 'Admin', NULL, '2025-10-24 10:03:49'),
(2, 'Instructor', NULL, '2025-10-24 10:03:49'),
(3, 'Student', NULL, '2025-10-24 10:03:49')
ON DUPLICATE KEY UPDATE role_name=VALUES(role_name);

-- seed users_auth
INSERT INTO users_auth
(user_id, username, role, password_hash, email, status, last_login, created_at, updated_at,
 created_by, updated_by, password_reset_token, password_reset_expires,
 failed_attempts, locked_until)
VALUES
(11, 'Rakesh', 'Admin', '$2a$10$g8k/65gb4NYg7e06tX7iy.Pr7fkPijbUrzXMA/r07OyPz9/dbLHI2', 'rakesh@gmail.com', 'ACTIVE',
 '2025-11-28 09:51:17', '2025-11-25 19:39:07', '2025-11-28 09:51:16', NULL, NULL, NULL, NULL, 0, NULL),
(12, 'Pankaj Jalote', 'Instructor', '$2a$10$6vwm7U7xzPEFhlAmcHXnpuOIK1O7W4lnbyz3wdF258VcHlGkdp/vm', 'pankaj@gmail.com', 'ACTIVE',
 '2025-11-25 20:20:23', '2025-11-25 19:42:01', '2025-11-25 20:20:22', NULL, NULL, NULL, NULL, 0, NULL),
(13, 'Pragma Kar', 'Instructor', '$2a$10$G3Qw5vj1HAfbVqMFrGgIJu4N6CUlgTkZgEzEDVxdh4tXBbggXvC.G', 'pragma@gmail.com', 'ACTIVE',
 '2025-11-25 21:46:05', '2025-11-25 19:42:39', '2025-11-25 21:46:04', NULL, NULL, NULL, NULL, 0, NULL),
(14, 'Sanjit Kaul', 'Instructor', '$2a$10$LB1UjWdruJeQu6okqb9wzeeWT7uhkeNb9fm7.fd4p52QOilZvNyua', 'sanjit@gmail.com', 'ACTIVE',
 '2025-11-28 09:53:49', '2025-11-25 19:43:17', '2025-11-28 09:53:48', NULL, NULL, NULL, NULL, 0, NULL),
(15, 'Nabanita Ray', 'Instructor', '$2a$10$w0rwK0Ua7.eBtvaMUuH/lOz8/U275QgXnWs3NwQuQ4QY478OFaoWu', 'nabanita@gmail.com', 'ACTIVE',
 NULL, '2025-11-25 19:43:47', NULL, NULL, NULL, NULL, NULL, 0, NULL),
(16, 'Rohan Singh', 'Student', '$2a$10$cUx0NKIbr3TuJJiZNg0PEOEIf5NIh94WFchHPWbgGb0n4pHmBezUi', 'rohan@gmail.com', 'ACTIVE',
 '2025-11-25 21:40:46', '2025-11-25 19:44:17', '2025-11-25 21:40:46', NULL, NULL, NULL, NULL, 0, NULL),
(17, 'Sambhav Jain', 'Student', '$2a$10$ZqTN3yPOkDzWSYR4WeUoR.EXD6HCRpR5sef94NB780SkNiCoNioDe', 'sambhav@gmail.com', 'ACTIVE',
 NULL, '2025-11-25 19:44:38', '2025-11-27 17:40:06', NULL, NULL, NULL, NULL, 5, '2025-11-27 17:55:06'),
(18, 'Krish', 'Student', '$2a$10$yLLqFJs6nnZ392oxX3DOGOH/mLdGVtPAWbrvt6Z7O559xpJOejhze', 'krish@gmail.com', 'ACTIVE',
 NULL, '2025-11-25 19:44:55', NULL, NULL, NULL, NULL, NULL, 0, NULL),
(19, 'Shabd Yadav', 'Student', '$2a$10$Bz.TYK4OSy5RAF7xKejm5O56fhVgcaPHDd7lh1kzBcrXKYbtrW5oK', 'shabd@gmail.com', 'ACTIVE',
 '2025-11-28 09:54:14', '2025-11-25 19:45:12', '2025-11-28 09:54:13', NULL, NULL, NULL, NULL, 0, NULL)
ON DUPLICATE KEY UPDATE username=VALUES(username);