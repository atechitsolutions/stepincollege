CREATE TABLE bugs_catcher_enquiry (
  id BIGINT NOT NULL AUTO_INCREMENT,
  college_name VARCHAR(240) NOT NULL,
  contact_person_name VARCHAR(160) NOT NULL,
  official_email VARCHAR(254) NOT NULL,
  phone_number VARCHAR(32) NOT NULL,
  message VARCHAR(3000) NULL,
  consent_given BOOLEAN NOT NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'NEW',
  ip_address VARCHAR(45) NULL,
  user_agent VARCHAR(500) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(id),
  KEY ix_bugs_catcher_created(created_at),
  KEY ix_bugs_catcher_email_created(official_email,created_at),
  KEY ix_bugs_catcher_status_created(status,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
