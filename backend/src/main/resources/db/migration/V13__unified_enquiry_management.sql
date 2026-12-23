ALTER TABLE enquiries
  MODIFY college_id BIGINT NULL,
  MODIFY phone VARCHAR(20) NULL,
  MODIFY status ENUM('NEW','CONTACTED','IN_PROGRESS','ADMITTED','CLOSED','SPAM','FOLLOW_UP','INTERESTED','APPLICATION_STARTED','CONVERTED','REJECTED') NOT NULL DEFAULT 'NEW',
  ADD COLUMN source ENUM('COLLEGE_MATCH','ADMISSION_HELP','CONTACT','COUNSELLING','OTHER') NOT NULL DEFAULT 'OTHER',
  ADD COLUMN student_id BIGINT NULL,
  ADD COLUMN student_email VARCHAR(254) NULL,
  ADD COLUMN class10_percentage DECIMAL(5,2) NULL,
  ADD COLUMN class12_percentage DECIMAL(5,2) NULL,
  ADD COLUMN stream VARCHAR(80) NULL,
  ADD COLUMN entrance_exam VARCHAR(120) NULL,
  ADD COLUMN entrance_score DECIMAL(12,3) NULL,
  ADD COLUMN preferred_course VARCHAR(180) NULL,
  ADD COLUMN preferred_location VARCHAR(120) NULL,
  ADD COLUMN college_name VARCHAR(240) NULL,
  ADD COLUMN university_name VARCHAR(240) NULL,
  ADD COLUMN college_location VARCHAR(300) NULL,
  ADD COLUMN selected_course VARCHAR(180) NULL,
  ADD COLUMN admin_notes TEXT NULL,
  ADD COLUMN page_url VARCHAR(1000) NULL,
  ADD COLUMN ip_address VARCHAR(64) NULL,
  ADD COLUMN user_agent VARCHAR(500) NULL,
  ADD COLUMN email_sent BOOLEAN NOT NULL DEFAULT FALSE,
  ADD COLUMN email_error TEXT NULL,
  ADD COLUMN deleted_at TIMESTAMP NULL,
  ADD CONSTRAINT fk_enquiry_student FOREIGN KEY (student_id) REFERENCES users(id),
  ADD KEY ix_enquiry_status (status),
  ADD KEY ix_enquiry_created (created_at),
  ADD KEY ix_enquiry_student_email (student_email),
  ADD KEY ix_enquiry_college_id (college_id);

UPDATE enquiries SET student_email=email, source='ADMISSION_HELP', college_name=(SELECT name FROM colleges WHERE colleges.id=enquiries.college_id);

CREATE TABLE enquiry_status_history (
  id BIGINT NOT NULL AUTO_INCREMENT,
  enquiry_id BIGINT NOT NULL,
  old_status VARCHAR(32) NULL,
  new_status VARCHAR(32) NOT NULL,
  changed_by BIGINT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY ix_enquiry_history (enquiry_id,changed_at),
  CONSTRAINT fk_enquiry_history_enquiry FOREIGN KEY (enquiry_id) REFERENCES enquiries(id),
  CONSTRAINT fk_enquiry_history_user FOREIGN KEY (changed_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO enquiries (public_id,college_id,student_name,email,student_email,phone,message,status,source,created_at,updated_at)
SELECT CONCAT('SIC-',UPPER(SUBSTRING(REPLACE(UUID(),'-',''),1,12))),NULL,g.name,g.email,g.email,g.phone,CONCAT(g.interest,IF(g.pathway IS NULL,'',CONCAT(' · ',g.pathway))),CASE WHEN g.status='CONTACTED' THEN 'CONTACTED' WHEN g.status='CLOSED' THEN 'CLOSED' ELSE 'NEW' END,'COUNSELLING',g.created_at,g.created_at
FROM guidance_requests g;
