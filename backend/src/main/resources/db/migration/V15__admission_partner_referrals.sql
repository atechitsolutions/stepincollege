ALTER TABLE colleges ADD COLUMN commission_amount DECIMAL(14,2) NULL;

INSERT IGNORE INTO roles(code,label) VALUES ('DIRECT_PARTNER','Direct admission partner'),('SUBPARTNER','Admission subpartner');

CREATE TABLE admission_partner (
  id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL,
  phone VARCHAR(40) NULL,
  experience VARCHAR(80) NOT NULL,
  college_name VARCHAR(180) NULL,
  consulting_amount DECIMAL(14,2) NULL,
  partner_share_percent DECIMAL(5,2) NULL,
  direct_partner_share_percent DECIMAL(5,2) NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
  referral_code VARCHAR(32) NULL,
  subpartners_allowed BOOLEAN NOT NULL DEFAULT FALSE,
  user_id BIGINT NULL,
  parent_id BIGINT NULL,
  consent_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY(id), UNIQUE KEY uk_admission_partner_email(email), UNIQUE KEY uk_admission_partner_user(user_id), UNIQUE KEY uk_admission_partner_code(referral_code), KEY ix_admission_partner_parent_status(parent_id,status),
  CONSTRAINT fk_admission_partner_user FOREIGN KEY(user_id) REFERENCES users(id),
  CONSTRAINT fk_admission_partner_parent FOREIGN KEY(parent_id) REFERENCES admission_partner(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE admission_partner_colleges (
  partner_id BIGINT NOT NULL,
  college_order INT NOT NULL,
  college_name VARCHAR(300) NOT NULL,
  PRIMARY KEY(partner_id,college_order),
  CONSTRAINT fk_partner_colleges_partner FOREIGN KEY(partner_id) REFERENCES admission_partner(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE referral_lead (
  id BIGINT NOT NULL AUTO_INCREMENT,
  partner_id BIGINT NOT NULL,
  college_id BIGINT NULL,
  student_name VARCHAR(120) NOT NULL,
  student_email VARCHAR(180) NOT NULL,
  student_phone VARCHAR(40) NULL,
  institution_interest VARCHAR(180) NULL,
  course_interest VARCHAR(160) NULL,
  consent_given BOOLEAN NOT NULL,
  consent_at DATETIME NOT NULL,
  attribution_key VARCHAR(36) NOT NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'REFERRED',
  admission_confirmed_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY(id), UNIQUE KEY uk_referral_lead_attribution_key(attribution_key), KEY ix_referral_lead_partner_date(partner_id,created_at), KEY ix_referral_lead_email(student_email),
  CONSTRAINT fk_referral_lead_partner FOREIGN KEY(partner_id) REFERENCES admission_partner(id), CONSTRAINT fk_referral_lead_college FOREIGN KEY(college_id) REFERENCES colleges(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE referral_commission (
  id BIGINT NOT NULL AUTO_INCREMENT,
  partner_id BIGINT NOT NULL,
  direct_partner_id BIGINT NULL,
  lead_id BIGINT NOT NULL,
  institutional_amount DECIMAL(14,2) NOT NULL,
  partner_share_percent DECIMAL(5,2) NOT NULL,
  partner_amount DECIMAL(14,2) NOT NULL,
  direct_partner_share_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
  direct_partner_amount DECIMAL(14,2) NOT NULL DEFAULT 0,
  platform_amount DECIMAL(14,2) NOT NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING_REMITTANCE',
  idempotency_key VARCHAR(80) NOT NULL,
  institution_reference VARCHAR(120) NULL,
  remittance_reference VARCHAR(120) NULL,
  reconciled_at DATETIME NULL,
  created_by VARCHAR(150) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(id), UNIQUE KEY uk_referral_commission_idempotency(idempotency_key), KEY ix_referral_commission_partner_status(partner_id,status),
  CONSTRAINT fk_referral_commission_partner FOREIGN KEY(partner_id) REFERENCES admission_partner(id), CONSTRAINT fk_referral_commission_direct FOREIGN KEY(direct_partner_id) REFERENCES admission_partner(id), CONSTRAINT fk_referral_commission_lead FOREIGN KEY(lead_id) REFERENCES referral_lead(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE referral_audit_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  entity_type VARCHAR(32) NOT NULL,
  entity_id BIGINT NOT NULL,
  action VARCHAR(64) NOT NULL,
  actor VARCHAR(180) NOT NULL,
  details TEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(id), KEY ix_referral_audit_entity_time(entity_type,entity_id,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
