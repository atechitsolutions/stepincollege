-- Step In College foundation schema (MySQL 8 / Flyway).
-- Directory content should be imported only from reviewed, authoritative sources.
CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  email VARCHAR(254) NOT NULL,
  phone VARCHAR(20) NULL,
  password_hash VARCHAR(100) NOT NULL,
  full_name VARCHAR(160) NOT NULL,
  status ENUM('PENDING','ACTIVE','SUSPENDED','DELETED') NOT NULL DEFAULT 'PENDING',
  email_verified_at TIMESTAMP NULL,
  last_login_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id), UNIQUE KEY uq_users_email (email), UNIQUE KEY uq_users_phone (phone),
  KEY ix_users_status_created (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE roles (
  id SMALLINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL,
  label VARCHAR(80) NOT NULL,
  PRIMARY KEY (id), UNIQUE KEY uq_roles_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO roles(code,label) VALUES ('STUDENT','Student'),('FACULTY','Faculty'),('COLLEGE_ADMIN','College administrator'),('COUNSELLOR','Counsellor'),('ADMIN','Platform administrator');

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL,
  role_id SMALLINT NOT NULL,
  granted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE student_profiles (
  user_id BIGINT NOT NULL,
  city VARCHAR(100) NULL,
  state VARCHAR(100) NULL,
  current_qualification VARCHAR(120) NULL,
  passing_year SMALLINT UNSIGNED NULL,
  preferred_fields VARCHAR(500) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE universities (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(240) NOT NULL,
  slug VARCHAR(260) NOT NULL,
  state VARCHAR(100) NOT NULL,
  website_url VARCHAR(500) NULL,
  source_url VARCHAR(500) NULL,
  verification_status ENUM('UNVERIFIED','REVIEWED','VERIFIED') NOT NULL DEFAULT 'UNVERIFIED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id), UNIQUE KEY uq_university_slug (slug), KEY ix_university_state (state,name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE colleges (
  id BIGINT NOT NULL AUTO_INCREMENT,
  university_id BIGINT NULL,
  name VARCHAR(240) NOT NULL,
  slug VARCHAR(280) NOT NULL,
  institution_type VARCHAR(80) NOT NULL,
  ownership ENUM('GOVERNMENT','PRIVATE','OTHER') NULL,
  city VARCHAR(100) NOT NULL,
  district VARCHAR(100) NULL,
  state VARCHAR(100) NOT NULL,
  address VARCHAR(500) NULL,
  description TEXT NULL,
  official_website VARCHAR(500) NULL,
  source_url VARCHAR(500) NULL,
  verification_status ENUM('UNVERIFIED','REVIEWED','VERIFIED') NOT NULL DEFAULT 'UNVERIFIED',
  admission_status ENUM('UNKNOWN','OPEN','CLOSED') NOT NULL DEFAULT 'UNKNOWN',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at TIMESTAMP NULL,
  PRIMARY KEY (id), UNIQUE KEY uq_college_slug (slug),
  KEY ix_college_location (state,city), KEY ix_college_type (institution_type,ownership),
  KEY ix_college_university (university_id),
  CONSTRAINT fk_college_university FOREIGN KEY (university_id) REFERENCES universities(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE course_categories (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(140) NOT NULL,
  slug VARCHAR(160) NOT NULL,
  PRIMARY KEY (id), UNIQUE KEY uq_course_category_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE courses (
  id BIGINT NOT NULL AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  name VARCHAR(180) NOT NULL,
  slug VARCHAR(200) NOT NULL,
  qualification_level VARCHAR(80) NULL,
  description TEXT NULL,
  source_url VARCHAR(500) NULL,
  verification_status ENUM('UNVERIFIED','REVIEWED','VERIFIED') NOT NULL DEFAULT 'UNVERIFIED',
  PRIMARY KEY (id), UNIQUE KEY uq_course_slug (slug), KEY ix_course_category (category_id,name),
  CONSTRAINT fk_course_category FOREIGN KEY (category_id) REFERENCES course_categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE college_courses (
  id BIGINT NOT NULL AUTO_INCREMENT,
  college_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  degree_name VARCHAR(160) NULL,
  duration_months SMALLINT UNSIGNED NULL,
  annual_fee_min DECIMAL(12,2) NULL,
  annual_fee_max DECIMAL(12,2) NULL,
  eligibility TEXT NULL,
  admission_year SMALLINT UNSIGNED NULL,
  source_url VARCHAR(500) NULL,
  verification_status ENUM('UNVERIFIED','REVIEWED','VERIFIED') NOT NULL DEFAULT 'UNVERIFIED',
  PRIMARY KEY (id), UNIQUE KEY uq_college_course_year (college_id,course_id,admission_year),
  KEY ix_college_courses_course (course_id),
  CONSTRAINT fk_cc_college FOREIGN KEY (college_id) REFERENCES colleges(id),
  CONSTRAINT fk_cc_course FOREIGN KEY (course_id) REFERENCES courses(id),
  CONSTRAINT chk_course_fees CHECK (annual_fee_min IS NULL OR annual_fee_max IS NULL OR annual_fee_max >= annual_fee_min)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE faculty_profiles (
  user_id BIGINT NOT NULL,
  college_id BIGINT NULL,
  department VARCHAR(160) NULL,
  designation VARCHAR(120) NULL,
  qualification VARCHAR(180) NULL,
  experience_years DECIMAL(4,1) NULL,
  biography TEXT NULL,
  consultation_rate DECIMAL(10,2) NULL,
  verification_status ENUM('PENDING','APPROVED','REJECTED','SUSPENDED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id), KEY ix_faculty_public (verification_status,department),
  CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_faculty_college FOREIGN KEY (college_id) REFERENCES colleges(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE enquiries (
  id BIGINT NOT NULL AUTO_INCREMENT,
  public_id CHAR(16) NOT NULL,
  college_id BIGINT NOT NULL,
  student_name VARCHAR(160) NOT NULL,
  email VARCHAR(254) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  state VARCHAR(100) NULL,
  city VARCHAR(100) NULL,
  course_id BIGINT NULL,
  qualification VARCHAR(120) NULL,
  passing_year SMALLINT UNSIGNED NULL,
  preferred_admission_year SMALLINT UNSIGNED NULL,
  message VARCHAR(2000) NULL,
  status ENUM('NEW','CONTACTED','FOLLOW_UP','INTERESTED','APPLICATION_STARTED','CONVERTED','CLOSED','REJECTED') NOT NULL DEFAULT 'NEW',
  assigned_to BIGINT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id), UNIQUE KEY uq_enquiry_public_id (public_id),
  KEY ix_enquiry_queue (status,created_at), KEY ix_enquiry_college (college_id,created_at),
  KEY ix_enquiry_contact_created (email,phone,created_at),
  CONSTRAINT fk_enquiry_college FOREIGN KEY (college_id) REFERENCES colleges(id),
  CONSTRAINT fk_enquiry_course FOREIGN KEY (course_id) REFERENCES courses(id),
  CONSTRAINT fk_enquiry_assignee FOREIGN KEY (assigned_to) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
