ALTER TABLE faculty_profiles
  ADD COLUMN phone VARCHAR(20) NULL,
  ADD COLUMN institution_name VARCHAR(240) NULL,
  ADD COLUMN subject_specialization VARCHAR(180) NULL,
  ADD COLUMN qualification_university VARCHAR(240) NULL,
  ADD COLUMN languages VARCHAR(500) NULL,
  ADD COLUMN city VARCHAR(100) NULL,
  ADD COLUMN state VARCHAR(100) NULL,
  ADD COLUMN profile_photo_url VARCHAR(1000) NULL,
  ADD COLUMN consultation_rate_paise BIGINT NOT NULL DEFAULT 0,
  ADD COLUMN availability_status VARCHAR(16) NOT NULL DEFAULT 'OFFLINE',
  ADD COLUMN verification_notes VARCHAR(1000) NULL,
  ADD COLUMN submitted_at TIMESTAMP NULL,
  ADD COLUMN verified_at TIMESTAMP NULL;

ALTER TABLE faculty_profiles MODIFY verification_status ENUM('PENDING','UNDER_REVIEW','APPROVED','REJECTED','SUSPENDED') NOT NULL DEFAULT 'PENDING';

UPDATE faculty_profiles SET consultation_rate_paise = ROUND(consultation_rate * 100)
WHERE consultation_rate IS NOT NULL AND consultation_rate_paise = 0;

CREATE INDEX ix_faculty_directory ON faculty_profiles(verification_status, availability_status, subject_specialization);
