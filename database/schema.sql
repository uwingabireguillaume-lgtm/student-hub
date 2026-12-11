-- Optional: the application creates this table automatically (spring.jpa.hibernate.ddl-auto=update).
-- Use this script only if you prefer to create the database by hand.

CREATE DATABASE IF NOT EXISTS unilak_student_hub
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE unilak_student_hub;

CREATE TABLE IF NOT EXISTS students (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    full_name           VARCHAR(150) NOT NULL,
    email               VARCHAR(150) NOT NULL,
    registration_number VARCHAR(50)  NOT NULL,
    faculty             VARCHAR(100),
    department          VARCHAR(100),
    year_of_study       INT,
    created_at          DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_students_email UNIQUE (email),
    CONSTRAINT uk_students_registration_number UNIQUE (registration_number)
);
